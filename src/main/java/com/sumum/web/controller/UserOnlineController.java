package com.sumum.web.controller;

import com.sumum.common.core.domain.R;
import com.sumum.framework.security.LoginUser;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线用户监控
 *
 * @author sumum
 */
@RestController
@RequestMapping("/monitor/online")
public class UserOnlineController {

    /** 模拟在线用户存储（实际项目中应使用Redis） */
    private static final ConcurrentHashMap<String, Map<String, Object>> ONLINE_USERS = new ConcurrentHashMap<>();

    /**
     * 获取在线用户列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @GetMapping("/list")
    public R<List<Map<String, Object>>> list() {
        List<Map<String, Object>> list = new ArrayList<>(ONLINE_USERS.values());
        return R.ok(list);
    }

    /**
     * 强退用户
     */
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    @GetMapping("/forceLogout/{tokenId}")
    public R<Void> forceLogout(String tokenId) {
        ONLINE_USERS.remove(tokenId);
        return R.ok();
    }

    /**
     * 添加在线用户（登录时调用）
     */
    public static void addOnlineUser(String token, LoginUser loginUser, HttpServletRequest request) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("tokenId", token);
        userMap.put("userName", loginUser.getUsername());
        userMap.put("ipaddr", getClientIp(request));
        userMap.put("loginTime", LocalDateTime.now());
        ONLINE_USERS.put(token, userMap);
    }

    /**
     * 移除在线用户（登出时调用）
     */
    public static void removeOnlineUser(String token) {
        ONLINE_USERS.remove(token);
    }

    private static String getClientIp(HttpServletRequest request) {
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
