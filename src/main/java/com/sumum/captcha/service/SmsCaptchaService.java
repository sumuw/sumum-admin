package com.sumum.captcha.service;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.sumum.captcha.config.CaptchaConfig;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 短信验证码服务
 *
 * @author sumum
 */
@Slf4j
@Service
public class SmsCaptchaService {

    private static final String CAPTCHA_PREFIX = "captcha:sms:";
    private static final String COUNT_PREFIX = "captcha:sms:count:";
    private static final String RATE_LIMIT_PREFIX = "captcha:sms:rate:";

    @Autowired
    private CaptchaConfig captchaConfig;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param ip    请求IP（用于限流）
     * @return 发送结果
     */
    public SendResult send(String phone, String ip) {
        CaptchaConfig.Sms config = captchaConfig.getSms();

        if (!config.isEnabled()) {
            return SendResult.fail("短信验证码功能已关闭");
        }

        // 验证手机号格式
        if (!isValidPhone(phone)) {
            return SendResult.fail("手机号格式不正确");
        }

        // 检查发送间隔
        String rateKey = RATE_LIMIT_PREFIX + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
            return SendResult.fail("发送过于频繁，请" + config.getIntervalSeconds() + "秒后重试");
        }

        // 检查每日发送次数
        String countKey = COUNT_PREFIX + phone + ":" + getDateStr();
        String countStr = redisTemplate.opsForValue().get(countKey);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;
        if (count >= config.getDailyMaxCount()) {
            return SendResult.fail("今日发送次数已达上限");
        }

        // 生成验证码
        String code = RandomUtil.randomNumbers(config.getLength());

        // 发送短信
        boolean success = doSendSms(phone, code);

        if (success) {
            // 存储验证码
            redisTemplate.opsForValue().set(
                CAPTCHA_PREFIX + phone,
                code,
                config.getExpireSeconds(),
                TimeUnit.SECONDS
            );

            // 设置发送间隔
            redisTemplate.opsForValue().set(
                rateKey,
                "1",
                config.getIntervalSeconds(),
                TimeUnit.SECONDS
            );

            // 增加每日发送次数
            redisTemplate.opsForValue().increment(countKey);
            redisTemplate.expire(countKey, 24, TimeUnit.HOURS);

            log.info("短信验证码发送成功: phone={}", phone);
            return SendResult.success();
        } else {
            return SendResult.fail("短信发送失败");
        }
    }

    /**
     * 验证短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否验证成功
     */
    public boolean verify(String phone, String code) {
        if (StrUtil.isBlank(phone) || StrUtil.isBlank(code)) {
            return false;
        }

        String cacheCode = redisTemplate.opsForValue().get(CAPTCHA_PREFIX + phone);
        // 验证成功后删除
        redisTemplate.delete(CAPTCHA_PREFIX + phone);

        return code.equals(cacheCode);
    }

    /**
     * 执行发送短信
     */
    private boolean doSendSms(String phone, String code) {
        CaptchaConfig.Sms config = captchaConfig.getSms();
        String platform = config.getPlatform();

        if ("aliyun".equals(platform)) {
            return sendByAliyun(phone, code);
        } else {
            log.error("不支持的短信平台: {}", platform);
            return false;
        }
    }

    /**
     * 阿里云短信发送
     */
    private boolean sendByAliyun(String phone, String code) {
        CaptchaConfig.Aliyun config = captchaConfig.getSms().getAliyun();

        try {
            // 构建请求参数
            Map<String, String> params = new TreeMap<>();
            params.put("PhoneNumbers", phone);
            params.put("SignName", config.getSignName());
            params.put("TemplateCode", config.getTemplateCode());
            params.put("TemplateParam", JSONUtil.createObj().set("code", code).toString());

            // 公共参数
            Map<String, String> publicParams = new TreeMap<>();
            publicParams.put("AccessKeyId", config.getAccessKeyId());
            publicParams.put("Action", "SendSms");
            publicParams.put("Format", "JSON");
            publicParams.put("RegionId", "cn-hangzhou");
            publicParams.put("SignatureMethod", "HMAC-SHA1");
            publicParams.put("SignatureNonce", UUID.randomUUID().toString());
            publicParams.put("SignatureVersion", "1.0");
            publicParams.put("Timestamp", getUTCTime());
            publicParams.put("Version", "2017-05-25");

            // 合并参数
            Map<String, String> allParams = new TreeMap<>();
            allParams.putAll(publicParams);
            allParams.putAll(params);

            // 生成签名
            String signature = generateSignature(allParams, config.getAccessKeySecret());
            allParams.put("Signature", signature);

            // 构建请求URL
            StringBuilder url = new StringBuilder("https://").append(config.getEndpoint()).append("/?");
            for (Map.Entry<String, String> entry : allParams.entrySet()) {
                url.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                   .append("=")
                   .append(URLEncoder.encode(entry.getValue(), "UTF-8"))
                   .append("&");
            }
            url.deleteCharAt(url.length() - 1);

            // 发送请求
            HttpResponse response = HttpRequest.get(url.toString()).execute();
            String responseBody = response.body();

            log.info("阿里云短信响应: {}", responseBody);

            // 解析响应
            Map<String, Object> result = JSONUtil.toBean(responseBody, Map.class);
            return "OK".equals(result.get("Code"));
        } catch (Exception e) {
            log.error("阿里云短信发送失败", e);
            return false;
        }
    }

    /**
     * 生成签名
     */
    private String generateSignature(Map<String, String> params, String accessKeySecret) throws Exception {
        StringBuilder canonicalizedQueryString = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            canonicalizedQueryString.append("&")
                .append(percentEncode(entry.getKey()))
                .append("=")
                .append(percentEncode(entry.getValue()));
        }

        String stringToSign = "GET&" + percentEncode("/") + "&" + percentEncode(canonicalizedQueryString.substring(1));

        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec((accessKeySecret + "&").getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
        byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signData);
    }

    /**
     * URL编码
     */
    private String percentEncode(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8")
            .replace("+", "%20")
            .replace("*", "%2A")
            .replace("%7E", "~");
    }

    /**
     * 获取UTC时间
     */
    private String getUTCTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 获取当前日期字符串
     */
    private String getDateStr() {
        return new SimpleDateFormat("yyyyMMdd").format(new Date());
    }

    /**
     * 发送结果
     */
    @Data
    public static class SendResult {
        private boolean success;
        private String message;

        public static SendResult success() {
            SendResult result = new SendResult();
            result.setSuccess(true);
            result.setMessage("发送成功");
            return result;
        }

        public static SendResult fail(String message) {
            SendResult result = new SendResult();
            result.setSuccess(false);
            result.setMessage(message);
            return result;
        }
    }
}
