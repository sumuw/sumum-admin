package com.sumum.pay.channel.wechat;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.sumum.pay.core.AbstractPayChannel;
import com.sumum.pay.enums.PayChannelEnum;
import com.sumum.pay.enums.PayOrderStatus;
import com.sumum.pay.model.ChannelConfig;
import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayNotify;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 微信支付渠道基类
 *
 * @author sumum
 */
public abstract class AbstractWechatPayChannel extends AbstractPayChannel {
    private static final Logger log = LoggerFactory.getLogger(AbstractWechatPayChannel.class);

    protected static final String UNIFIED_ORDER_URL = "https://api.mch.weixin.qq.com/pay/unifiedorder";
    protected static final String ORDER_QUERY_URL = "https://api.mch.weixin.qq.com/pay/orderquery";
    protected static final String CLOSE_ORDER_URL = "https://api.mch.weixin.qq.com/pay/closeorder";

    /** 沙箱地址 */
    protected static final String SANDBOX_UNIFIED_ORDER_URL = "https://api.mch.weixin.qq.com/sandboxnew/pay/unifiedorder";
    protected static final String SANDBOX_ORDER_QUERY_URL = "https://api.mch.weixin.qq.com/sandboxnew/pay/orderquery";

    @Override
    public String getChannelType() {
        return "WECHAT";
    }

    @Override
    protected void doInit(ChannelConfig config) {
        log.info("初始化微信支付渠道: {}", config.getChannelCode());
    }

    @Override
    public PayResponse pay(PayRequest request) {
        try {
            // 构建请求参数
            TreeMap<String, String> params = new TreeMap<>();
            params.put("appid", config.getAppId());
            params.put("mch_id", config.getMchId());
            params.put("nonce_str", IdUtil.fastSimpleUUID());
            params.put("body", request.getSubject());
            if (request.getBody() != null) {
                params.put("detail", request.getBody());
            }
            params.put("out_trade_no", request.getOrderNo());
            params.put("total_fee", String.valueOf(request.getAmount()));
            params.put("spbill_create_ip", request.getPayerIp() != null ? request.getPayerIp() : "127.0.0.1");
            params.put("notify_url", request.getNotifyUrl() != null ? request.getNotifyUrl() : getNotifyUrl());
            params.put("trade_type", getTradeType());

            // 添加特定渠道参数
            addChannelParams(params, request);

            // 生成签名
            params.put("sign", generateSign(params));

            // 转换为XML
            String xmlData = mapToXml(params);
            log.info("微信支付请求参数: {}", xmlData);

            // 发送请求
            String url = isSandbox() ? SANDBOX_UNIFIED_ORDER_URL : UNIFIED_ORDER_URL;
            HttpResponse response = HttpRequest.post(url)
                    .body(xmlData)
                    .execute();

            String resultXml = response.body();
            log.info("微信支付响应: {}", resultXml);

            // 解析响应
            Map<String, String> resultMap = xmlToMap(resultXml);

            if ("SUCCESS".equals(resultMap.get("return_code")) && "SUCCESS".equals(resultMap.get("result_code"))) {
                // 构建支付参数
                String payData = buildPayData(resultMap);

                return PayResponse.builder()
                        .success(true)
                        .orderNo(request.getOrderNo())
                        .tradeNo(resultMap.get("prepay_id"))
                        .channelCode(config.getChannelCode())
                        .payData(payData)
                        .build();
            } else {
                return PayResponse.fail(
                    resultMap.get("err_code") != null ? resultMap.get("err_code") : "FAIL",
                    resultMap.get("err_code_des") != null ? resultMap.get("err_code_des") : resultMap.get("return_msg")
                );
            }
        } catch (Exception e) {
            log.error("微信支付异常", e);
            return PayResponse.fail("SYSTEM_ERROR", "微信支付异常：" + e.getMessage());
        }
    }

    @Override
    public OrderQueryResponse queryOrder(String orderNo) {
        try {
            TreeMap<String, String> params = new TreeMap<>();
            params.put("appid", config.getAppId());
            params.put("mch_id", config.getMchId());
            params.put("out_trade_no", orderNo);
            params.put("nonce_str", IdUtil.fastSimpleUUID());
            params.put("sign", generateSign(params));

            String xmlData = mapToXml(params);
            String url = isSandbox() ? SANDBOX_ORDER_QUERY_URL : ORDER_QUERY_URL;
            HttpResponse response = HttpRequest.post(url).body(xmlData).execute();

            Map<String, String> resultMap = xmlToMap(response.body());

            OrderQueryResponse queryResponse = new OrderQueryResponse();
            if ("SUCCESS".equals(resultMap.get("return_code")) && "SUCCESS".equals(resultMap.get("result_code"))) {
                queryResponse.setSuccess(true);
                queryResponse.setOrderNo(orderNo);
                queryResponse.setTradeNo(resultMap.get("transaction_id"));
                queryResponse.setChannelCode(config.getChannelCode());

                String tradeState = resultMap.get("trade_state");
                if ("SUCCESS".equals(tradeState)) {
                    queryResponse.setStatus(PayOrderStatus.SUCCESS.getCode());
                    queryResponse.setStatusDesc("支付成功");
                    queryResponse.setSuccessTime(LocalDateTime.now());
                } else if ("NOTPAY".equals(tradeState)) {
                    queryResponse.setStatus(PayOrderStatus.WAIT_PAY.getCode());
                    queryResponse.setStatusDesc("未支付");
                } else if ("CLOSED".equals(tradeState)) {
                    queryResponse.setStatus(PayOrderStatus.CLOSED.getCode());
                    queryResponse.setStatusDesc("已关闭");
                } else {
                    queryResponse.setStatus(PayOrderStatus.PAYING.getCode());
                    queryResponse.setStatusDesc("支付中");
                }

                if (resultMap.get("total_fee") != null) {
                    queryResponse.setAmount(Long.parseLong(resultMap.get("total_fee")));
                }
                queryResponse.setPayerId(resultMap.get("openid"));
            } else {
                queryResponse.setSuccess(false);
                queryResponse.setErrorCode(resultMap.get("err_code"));
                queryResponse.setErrorMsg(resultMap.get("err_code_des"));
            }

            return queryResponse;
        } catch (Exception e) {
            log.error("查询微信订单异常", e);
            OrderQueryResponse response = new OrderQueryResponse();
            response.setSuccess(false);
            response.setErrorCode("SYSTEM_ERROR");
            response.setErrorMsg("查询异常：" + e.getMessage());
            return response;
        }
    }

    @Override
    public PayNotify verifyNotify(String rawData) {
        try {
            Map<String, String> params = xmlToMap(rawData);

            // 验证签名
            String sign = params.remove("sign");
            String calculatedSign = generateSign(params);
            if (!calculatedSign.equals(sign)) {
                log.error("微信回调签名验证失败");
                return null;
            }

            PayNotify notify = new PayNotify();
            notify.setOrderNo(params.get("out_trade_no"));
            notify.setTradeNo(params.get("transaction_id"));
            notify.setChannelCode(config.getChannelCode());
            notify.setAmount(Long.parseLong(params.get("total_fee")));
            notify.setPayerId(params.get("openid"));
            notify.setSuccessTime(params.get("time_end"));
            notify.setRawData(params);

            if ("SUCCESS".equals(params.get("result_code"))) {
                notify.setStatus(PayOrderStatus.SUCCESS.getCode());
            } else {
                notify.setStatus(PayOrderStatus.FAILED.getCode());
            }

            return notify;
        } catch (Exception e) {
            log.error("验证微信回调异常", e);
            return null;
        }
    }

    @Override
    public boolean closeOrder(String orderNo) {
        try {
            TreeMap<String, String> params = new TreeMap<>();
            params.put("appid", config.getAppId());
            params.put("mch_id", config.getMchId());
            params.put("out_trade_no", orderNo);
            params.put("nonce_str", IdUtil.fastSimpleUUID());
            params.put("sign", generateSign(params));

            String xmlData = mapToXml(params);
            HttpResponse response = HttpRequest.post(CLOSE_ORDER_URL).body(xmlData).execute();

            Map<String, String> resultMap = xmlToMap(response.body());
            return "SUCCESS".equals(resultMap.get("return_code")) && "SUCCESS".equals(resultMap.get("result_code"));
        } catch (Exception e) {
            log.error("关闭微信订单异常", e);
            return false;
        }
    }

    /**
     * 获取交易类型
     */
    protected abstract String getTradeType();

    /**
     * 添加渠道特定参数
     */
    protected abstract void addChannelParams(TreeMap<String, String> params, PayRequest request);

    /**
     * 构建支付数据（H5返回跳转URL，小程序返回支付参数）
     */
    protected abstract String buildPayData(Map<String, String> resultMap);

    /**
     * 生成签名
     */
    protected String generateSign(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }
        sb.append("key=").append(config.getApiKey());

        // MD5签名
        return cn.hutool.crypto.digest.DigestUtil.md5Hex(sb.toString()).toUpperCase();
    }

    /**
     * Map转XML
     */
    protected String mapToXml(Map<String, String> params) {
        StringBuilder xml = new StringBuilder();
        xml.append("<xml>");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            xml.append("<").append(entry.getKey()).append(">");
            xml.append(entry.getValue());
            xml.append("</").append(entry.getKey()).append(">");
        }
        xml.append("</xml>");
        return xml.toString();
    }

    /**
     * XML转Map
     */
    protected Map<String, String> xmlToMap(String xml) {
        Map<String, String> map = new HashMap<>();
        // 简单XML解析，生产环境建议使用专业的XML库
        xml = xml.replace("<xml>", "").replace("</xml>", "");
        String[] items = xml.split("><");
        for (String item : items) {
            String key = item.substring(0, item.indexOf(">"));
            String value = item.substring(item.indexOf(">") + 1);
            if (value.contains("</")) {
                value = value.substring(0, value.indexOf("</"));
            }
            map.put(key, value);
        }
        return map;
    }
}
