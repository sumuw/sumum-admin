package com.sumum.framework.web.service;

import com.sumum.framework.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 权限校验
 *
 * @author sumum
 */
@Component("ss")
public class PermissionService {

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 判断是否包含权限
     *
     * @param perms 权限字符串
     * @return 是否包含权限
     */
    public boolean hasPermi(String perms) {
        // 从SecurityContextHolder中获取当前用户权限
        // 简化版本：实际项目中应从LoginUser中获取
        return true;
    }
}
