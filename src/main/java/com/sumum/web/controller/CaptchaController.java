package com.sumum.web.controller;

import com.sumum.captcha.config.CaptchaConfig;
import com.sumum.captcha.service.ImageCaptchaService;
import com.sumum.captcha.service.SmsCaptchaService;
import com.sumum.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 验证码Controller
 *
 * @author sumum
 */
@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Autowired
    private CaptchaConfig captchaConfig;

    @Autowired
    private ImageCaptchaService imageCaptchaService;

    @Autowired
    private SmsCaptchaService smsCaptchaService;

    /**
     * 获取验证码配置
     */
    @GetMapping("/config")
    public R<Map<String, Object>> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("enabled", captchaConfig.isEnabled());
        config.put("imageEnabled", captchaConfig.getImage().isEnabled());
        config.put("smsEnabled", captchaConfig.getSms().isEnabled());
        config.put("imageType", captchaConfig.getImage().getType());
        return R.ok(config);
    }

    /**
     * 获取图形验证码
     */
    @GetMapping("/image")
    public R<ImageCaptchaService.CaptchaResult> getImageCaptcha() {
        if (!captchaConfig.isEnabled() || !captchaConfig.getImage().isEnabled()) {
            return R.ok(null, "验证码功能已关闭");
        }

        ImageCaptchaService.CaptchaResult result = imageCaptchaService.generate();
        return R.ok(result);
    }

    /**
     * 发送短信验证码
     */
    @PostMapping("/sms/send")
    public R<Void> sendSmsCaptcha(@RequestBody Map<String, String> params, HttpServletRequest request) {
        if (!captchaConfig.isEnabled() || !captchaConfig.getSms().isEnabled()) {
            return R.fail("短信验证码功能已关闭");
        }

        String phone = params.get("phone");
        if (phone == null || phone.isEmpty()) {
            return R.fail("手机号不能为空");
        }

        String ip = getClientIp(request);
        SmsCaptchaService.SendResult result = smsCaptchaService.send(phone, ip);

        if (result.isSuccess()) {
            return R.ok(result.getMessage());
        }
        return R.fail(result.getMessage());
    }

    /**
     * 验证短信验证码
     */
    @PostMapping("/sms/verify")
    public R<Void> verifySmsCaptcha(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");

        if (phone == null || code == null) {
            return R.fail("手机号和验证码不能为空");
        }

        boolean success = smsCaptchaService.verify(phone, code);
        return success ? R.ok("验证成功") : R.fail("验证码错误或已过期");
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
