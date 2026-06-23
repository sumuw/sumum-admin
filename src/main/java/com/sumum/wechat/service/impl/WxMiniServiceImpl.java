package com.sumum.wechat.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sumum.framework.security.JwtUtils;
import com.sumum.wechat.domain.WxQrcode;
import com.sumum.wechat.domain.WxSubscribeLog;
import com.sumum.wechat.domain.WxSubscribeTemplate;
import com.sumum.wechat.domain.WxUser;
import com.sumum.wechat.mapper.WxQrcodeMapper;
import com.sumum.wechat.mapper.WxSubscribeLogMapper;
import com.sumum.wechat.mapper.WxSubscribeTemplateMapper;
import com.sumum.wechat.mapper.WxUserMapper;
import com.sumum.wechat.model.QrcodeRequest;
import com.sumum.wechat.model.SubscribeMessageRequest;
import com.sumum.wechat.model.WxLoginRequest;
import com.sumum.wechat.model.WxLoginResponse;
import com.sumum.wechat.service.IWxMiniService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信小程序服务实现
 *
 * @author sumum
 */
@Slf4j
@Service
public class WxMiniServiceImpl implements IWxMiniService {

    private static final String CODE_TO_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    private static final String GET_PHONE_NUMBER_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber";
    private static final String SEND_SUBSCRIBE_MSG_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send";
    private static final String GET_QRCODE_URL = "https://api.weixin.qq.com/wxa/getwxacodeunlimit";

    @Value("${wx.mini.appId:****    private String appId;

    @Value("${wx.mini.appSecret:****    private String appSecret;

    @Autowired
    private WxUserMapper wxUserMapper;

    @Autowired
    private WxSubscribeTemplateMapper subscribeTemplateMapper;

    @Autowired
    private WxSubscribeLogMapper subscribeLogMapper;

    @Autowired
    private WxQrcodeMapper qrcodeMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /** access_token缓存 */
    private String accessToken;
    private long accessTokenExpireTime = 0;

    @Override
    public WxLoginResponse login(WxLoginRequest request) {
        try {
            // 1. 用code换取session_key和openid
            String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    CODE_TO_SESSION_URL, appId, appSecret, request.getCode());

            HttpResponse response = HttpRequest.get(url).execute();
            JSONObject result = JSONUtil.parseObj(response.body());

            log.info("微信登录响应: {}", result);

            if (result.containsKey("errcode") && result.getInt("errcode") != 0) {
                return WxLoginResponse.builder()
                        .success(false)
                        .errorMsg(result.getStr("errmsg"))
                        .build();
            }

            String openid = result.getStr("openid");
            String sessionKey = result.getStr("session_key");
            String unionId = result.getStr("unionid");

            // 2. 查询或创建用户
            WxUser wxUser = wxUserMapper.selectOne(
                    new LambdaQueryWrapper<WxUser>().eq(WxUser::getOpenid, openid)
            );

            boolean isNewUser = false;
            if (wxUser == null) {
                // 新用户
                isNewUser = true;
                wxUser = new WxUser();
                wxUser.setOpenid(openid);
                wxUser.setUnionId(unionId);
                wxUser.setSessionKey(sessionKey);
                wxUser.setNickname(request.getNickname());
                wxUser.setAvatarUrl(request.getAvatarUrl());
                wxUser.setGender(request.getGender());
                wxUser.setCountry(request.getCountry());
                wxUser.setProvince(request.getProvince());
                wxUser.setCity(request.getCity());
                wxUser.setLanguage(request.getLanguage());
                wxUser.setStatus(1);
                wxUser.setCreateTime(LocalDateTime.now());
                wxUserMapper.insert(wxUser);
            } else {
                // 更新session_key
                wxUser.setSessionKey(sessionKey);
                if (request.getNickname() != null && !request.getNickname().isEmpty()) {
                    wxUser.setNickname(request.getNickname());
                    wxUser.setAvatarUrl(request.getAvatarUrl());
                }
                wxUser.setLastLoginTime(LocalDateTime.now());
                wxUserMapper.updateById(wxUser);
            }

            // 3. 生成自定义登录态token
            String token = jwtUtils.generateToken(wxUser.getId(), openid);

            return WxLoginResponse.builder()
                    .success(true)
                    .token(token)
                    .wxUserId(wxUser.getId())
                    .openid(openid)
                    .newUser(isNewUser)
                    .build();

        } catch (Exception e) {
            log.error("微信登录异常", e);
            return WxLoginResponse.builder()
                    .success(false)
                    .errorMsg("登录失败：" + e.getMessage())
                    .build();
        }
    }

    @Override
    public String getPhoneNumber(String code) {
        try {
            // 获取access_token
            String accessToken = getAccessToken();

            // 调用获取手机号接口
            String url = GET_PHONE_NUMBER_URL + "?access_token=" + accessToken;
            JSONObject body = new JSONObject();
            body.set("code", code);

            HttpResponse response = HttpRequest.post(url)
                    .body(body.toString())
                    .execute();

            JSONObject result = JSONUtil.parseObj(response.body());
            log.info("获取手机号响应: {}", result);

            if (result.getInt("errcode") == 0) {
                JSONObject phoneInfo = result.getJSONObject("phone_info");
                return phoneInfo.getStr("phoneNumber");
            } else {
                log.error("获取手机号失败: {}", result.getStr("errmsg"));
                return null;
            }
        } catch (Exception e) {
            log.error("获取手机号异常", e);
            return null;
        }
    }

    @Override
    public boolean sendSubscribeMessage(SubscribeMessageRequest request) {
        try {
            // 获取access_token
            String accessToken = getAccessToken();

            // 构建请求
            String url = SEND_SUBSCRIBE_MSG_URL + "?access_token=" + accessToken;
            JSONObject body = new JSONObject();
            body.set("touser", request.getOpenid());
            body.set("template_id", request.getTemplateId());
            if (request.getPage() != null) {
                body.set("page", request.getPage());
            }

            // 构建data
            JSONObject data = new JSONObject();
            if (request.getData() != null) {
                for (Map.Entry<String, Object> entry : request.getData().entrySet()) {
                    JSONObject item = new JSONObject();
                    item.set("value", entry.getValue());
                    data.set(entry.getKey(), item);
                }
            }
            body.set("data", data);

            // 发送请求
            HttpResponse response = HttpRequest.post(url)
                    .body(body.toString())
                    .execute();

            JSONObject result = JSONUtil.parseObj(response.body());
            log.info("发送订阅消息响应: {}", result);

            // 记录日志
            WxSubscribeLog log = new WxSubscribeLog();
            log.setOpenid(request.getOpenid());
            log.setTemplateId(request.getTemplateId());
            log.setSendData(body.toString());
            log.setSendTime(LocalDateTime.now());

            if (result.getInt("errcode") == 0) {
                log.setSendStatus(1);
                subscribeLogMapper.insert(log);
                return true;
            } else {
                log.setSendStatus(2);
                log.setErrorCode(result.getInt("errcode"));
                log.setErrorMsg(result.getStr("errmsg"));
                subscribeLogMapper.insert(log);
                return false;
            }
        } catch (Exception e) {
            log.error("发送订阅消息异常", e);
            return false;
        }
    }

    @Override
    public String generateQrcode(QrcodeRequest request) {
        try {
            // 先查缓存
            WxQrcode cached = qrcodeMapper.selectOne(
                    new LambdaQueryWrapper<WxQrcode>().eq(WxQrcode::getScene, request.getScene())
            );
            if (cached != null && cached.getQrcodeUrl() != null) {
                return cached.getQrcodeUrl();
            }

            // 获取access_token
            String accessToken = getAccessToken();

            // 构建请求
            String url = GET_QRCODE_URL + "?access_token=" + accessToken;
            JSONObject body = new JSONObject();
            body.set("scene", request.getScene());
            if (request.getPage() != null) {
                body.set("page", request.getPage());
            }
            if (request.getWidth() != null) {
                body.set("width", request.getWidth());
            }
            body.set("is_hyaline", request.getIsHyaline() != null ? request.getIsHyaline() : false);
            body.set("auto_line_color", request.getAutoColor() != null ? request.getAutoColor() : true);

            // 发送请求
            HttpResponse response = HttpRequest.post(url)
                    .body(body.toString())
                    .execute();

            // 判断响应类型（图片或JSON错误）
            String contentType = response.header("Content-Type");
            if (contentType != null && contentType.contains("image")) {
                // 成功，返回图片数据
                byte[] imageData = response.bodyBytes();
                String base64Image = Base64.getEncoder().encodeToString(imageData);
                String qrcodeUrl = "data:image/png;base64," + base64Image;

                // 保存到数据库
                WxQrcode qrcode = new WxQrcode();
                qrcode.setScene(request.getScene());
                qrcode.setPage(request.getPage());
                qrcode.setQrcodeUrl(qrcodeUrl);
                qrcode.setQrcodeData(imageData);
                qrcode.setCreateTime(LocalDateTime.now());
                qrcodeMapper.insert(qrcode);

                return qrcodeUrl;
            } else {
                // 失败，解析错误信息
                JSONObject result = JSONUtil.parseObj(response.body());
                log.error("生成小程序码失败: {}", result.getStr("errmsg"));
                return null;
            }
        } catch (Exception e) {
            log.error("生成小程序码异常", e);
            return null;
        }
    }

    @Override
    public WxUser getWxUserByOpenid(String openid) {
        return wxUserMapper.selectOne(
                new LambdaQueryWrapper<WxUser>().eq(WxUser::getOpenid, openid)
        );
    }

    @Override
    public Map<String, Object> decryptUserInfo(String encryptedData, String iv, String sessionKey) {
        try {
            // 生产环境建议使用微信官方SDK进行解密
            // 这里返回提示，实际应使用WxMaCryptUtils.decrypt(sessionKey, encryptedData, iv)
            log.info("解密用户信息 - encryptedData: {}, iv: {}, sessionKey: {}", encryptedData, iv, sessionKey);
            Map<String, Object> result = new HashMap<>();
            result.put("message", "请使用WxMaCryptUtils.decrypt进行解密");
            return result;
        } catch (Exception e) {
            log.error("解密用户信息异常", e);
            return null;
        }
    }

    /**
     * 获取access_token
     */
    private synchronized String getAccessToken() {
        // 检查缓存是否有效
        if (accessToken != null && System.currentTimeMillis() < accessTokenExpireTime) {
            return accessToken;
        }

        // 请求新的access_token
        String url = String.format("%s?grant_type=client_credential&appid=%s&secret=%s",
                ACCESS_TOKEN_URL, appId, appSecret);

        HttpResponse response = HttpRequest.get(url).execute();
        JSONObject result = JSONUtil.parseObj(response.body());

        log.info("获取access_token响应: {}", result);

        if (result.containsKey("access_token")) {
            accessToken = result.getStr("access_token");
            int expiresIn = result.getInt("expires_in");
            accessTokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000; // 提前5分钟刷新
            return accessToken;
        } else {
            log.error("获取access_token失败: {}", result.getStr("errmsg"));
            return null;
        }
    }
}
