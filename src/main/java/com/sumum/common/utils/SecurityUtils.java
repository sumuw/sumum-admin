package com.sumum.common.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 安全服务工具类
 *
 * @author sumum
 */
public class SecurityUtils {

    /**
     * 获取Authentication
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取用户名
     */
    public static String getUsername() {
        return getAuthentication().getName();
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return ((com.sumum.framework.security.LoginUser) getAuthentication().getPrincipal()).getUserId();
    }

    /**
     * 获取登录用户
     */
    public static com.sumum.framework.security.LoginUser getLoginUser() {
        return (com.sumum.framework.security.LoginUser) getAuthentication().getPrincipal();
    }

    /**
     * 生成BCryptPasswordEncoder密码
     */
    public static String encryptPassword(String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(password);
    }

    /**
     * 判断密码是否相同
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(rawPassword, encodedPassword);
    }
}
