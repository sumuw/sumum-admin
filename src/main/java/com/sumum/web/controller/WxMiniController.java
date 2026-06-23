package com.sumum.web.controller;

import cn.hutool.core.util.StrUtil;
import com.sumum.common.core.domain.R;
import com.sumum.framework.security.JwtUtils;
import com.sumum.wechat.domain.WxUser;
import com.sumum.wechat.model.QrcodeRequest;
import com.sumum.wechat.model.SubscribeMessageRequest;
import com.sumum.wechat.model.WxLoginRequest;
import com.sumum.wechat.model.WxLoginResponse;
import com.sumum.wechat.service.IWxMiniService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信小程序Controller
 *
 * @author sumum
 */
@RestController
@RequestMapping("/wx/mini")
public class WxMiniController {
    private static final Logger log = LoggerFactory.getLogger(WxMiniController.class);

    @Autowired
    private IWxMiniService wxMiniService;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 微信登录
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody WxLoginRequest request) {
        if (StrUtil.isBlank(request.getCode())) {
            return R.fail("code不能为空");
        }

        WxLoginResponse response = wxMiniService.login(request);
        if (!response.isSuccess()) {
            return R.fail(response.getErrorMsg());
        }

        // 生成JWT token
        String token = jwtUtils.generateToken(response.getWxUserId(), response.getOpenid());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", response.getUserId());
        result.put("wxUserId", response.getWxUserId());
        result.put("openid", response.getOpenid());
        result.put("isNewUser", response.isNewUser());

        return R.ok(result, "登录成功");
    }

    /**
     * 获取用户手机号
     */
    @PostMapping("/getPhoneNumber")
    public R<String> getPhoneNumber(@RequestBody Map<String, String> params) {
        String code = params.get("code");
        if (StrUtil.isBlank(code)) {
            return R.fail("code不能为空");
        }

        String phoneNumber = wxMiniService.getPhoneNumber(code);
        if (phoneNumber != null) {
            return R.ok(phoneNumber);
        }
        return R.fail("获取手机号失败");
    }

    /**
     * 发送订阅消息
     */
    @PostMapping("/subscribe/send")
    public R<Void> sendSubscribeMessage(@RequestBody SubscribeMessageRequest request) {
        if (StrUtil.isBlank(request.getOpenid()) || StrUtil.isBlank(request.getTemplateId())) {
            return R.fail("openid和templateId不能为空");
        }

        boolean success = wxMiniService.sendSubscribeMessage(request);
        return success ? R.ok() : R.fail("发送失败");
    }

    /**
     * 生成小程序码
     */
    @PostMapping("/qrcode/generate")
    public R<Map<String, String>> generateQrcode(@RequestBody QrcodeRequest request) {
        if (StrUtil.isBlank(request.getScene())) {
            return R.fail("scene不能为空");
        }

        String qrcodeUrl = wxMiniService.generateQrcode(request);
        if (qrcodeUrl != null) {
            Map<String, String> result = new HashMap<>();
            result.put("qrcodeUrl", qrcodeUrl);
            return R.ok(result);
        }
        return R.fail("生成小程序码失败");
    }

    /**
     * 获取微信用户信息
     */
    @GetMapping("/user/info")
    public R<WxUser> getUserInfo(@RequestParam String openid) {
        WxUser wxUser = wxMiniService.getWxUserByOpenid(openid);
        if (wxUser != null) {
            return R.ok(wxUser);
        }
        return R.fail("用户不存在");
    }
}
