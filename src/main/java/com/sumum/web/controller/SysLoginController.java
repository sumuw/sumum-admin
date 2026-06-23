package com.sumum.web.controller;

import com.sumum.captcha.config.CaptchaConfig;
import com.sumum.captcha.service.ImageCaptchaService;
import com.sumum.captcha.service.SmsCaptchaService;
import com.sumum.common.core.domain.R;
import com.sumum.framework.security.JwtUtils;
import com.sumum.framework.security.LoginUser;
import com.sumum.system.domain.SysMenu;
import com.sumum.system.domain.SysUser;
import com.sumum.system.service.ISysMenuService;
import com.sumum.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 登录验证
 *
 * @author sumum
 */
@RestController
@RequestMapping("/api")
public class SysLoginController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private CaptchaConfig captchaConfig;

    @Autowired
    private ImageCaptchaService imageCaptchaService;

    @Autowired
    private SmsCaptchaService smsCaptchaService;

    /**
     * 登录方法（支持图形验证码）
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        String username = loginRequest.getUserName();
        String password = loginRequest.getPassword();

        // 验证图形验证码（如果开启）
        if (captchaConfig.isEnabled() && captchaConfig.getImage().isEnabled()) {
            String captchaKey = loginRequest.getCaptchaKey();
            String captchaCode = loginRequest.getCaptchaCode();

            if (captchaKey == null || captchaCode == null) {
                return R.fail("请输入验证码");
            }

            if (!imageCaptchaService.verify(captchaKey, captchaCode)) {
                return R.fail("验证码错误");
            }
        }

        // 用户验证
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
        } catch (Exception e) {
            return R.fail("用户名或密码错误");
        }

        // 设置安全上下文
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 生成token
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        String token = jwtUtils.generateToken(loginUser.getUserId(), loginUser.getUsername());

        // 更新登录信息
        SysUser updateUser = new SysUser();
        updateUser.setUserId(loginUser.getUserId());
        updateUser.setLoginIp(getIpAddress());
        updateUser.setLoginDate(java.time.LocalDateTime.now());
        userService.updateUser(updateUser);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        return R.ok(result, "登录成功");
    }

    /**
     * 手机号登录（支持短信验证码）
     */
    @PostMapping("/loginByPhone")
    public R<Map<String, Object>> loginByPhone(@RequestBody PhoneLoginRequest loginRequest) {
        String phone = loginRequest.getPhone();
        String smsCode = loginRequest.getSmsCode();

        // 验证短信验证码（如果开启）
        if (captchaConfig.isEnabled() && captchaConfig.getSms().isEnabled()) {
            if (phone == null || smsCode == null) {
                return R.fail("请输入手机号和验证码");
            }

            if (!smsCaptchaService.verify(phone, smsCode)) {
                return R.fail("验证码错误或已过期");
            }
        } else {
            return R.fail("手机号登录功能未开启");
        }

        // 根据手机号查询用户
        SysUser user = userService.selectUserByPhone(phone);
        if (user == null) {
            return R.fail("该手机号未注册");
        }

        // 生成token
        String token = jwtUtils.generateToken(user.getUserId(), user.getUserName());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        return R.ok(result, "登录成功");
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/getInfo")
    public R<Map<String, Object>> getInfo() {
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        SysUser user = loginUser.getUser();

        // 角色集合
        List<String> roles = user.getRoles() != null ?
                user.getRoles().stream().map(r -> r.getRoleKey()).collect(Collectors.toList()) :
                java.util.Collections.singletonList("admin");

        // 权限集合
        java.util.Set<String> permissions = loginUser.getPermissions();

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", permissions);
        return R.ok(result);
    }

    /**
     * 获取路由信息
     */
    @GetMapping("/getRouters")
    public R<List<SysMenu>> getRouters() {
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<SysMenu> menus;
        // 管理员获取所有菜单
        if (loginUser.getUserId() == 1L) {
            menus = menuService.selectMenusAll();
        } else {
            menus = menuService.selectMenusByUserId(loginUser.getUserId());
        }
        return R.ok(menus);
    }

    /**
     * 获取请求的IP地址
     */
    private String getIpAddress() {
        HttpServletRequest request = org.springframework.web.context.request.ServletRequestAttributes.class.cast(
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()).getRequest();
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

    /**
     * 登录请求
     */
    @lombok.Data
    public static class LoginRequest {
        private String userName;
        private String password;
        private String captchaKey;
        private String captchaCode;
    }

    /**
     * 手机号登录请求
     */
    @lombok.Data
    public static class PhoneLoginRequest {
        private String phone;
        private String smsCode;
    }
}
