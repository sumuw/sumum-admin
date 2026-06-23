package com.sumum.framework.security;

import com.sumum.system.domain.SysUser;
import com.sumum.system.service.ISysMenuService;
import com.sumum.system.service.ISysRoleService;
import com.sumum.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户验证处理
 *
 * @author sumum
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysMenuService menuService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userService.selectUserByUserName(username);
        if (user == null) {
            log.info("登录用户：{} 不存在", username);
            throw new UsernameNotFoundException("登录用户：" + username + " 不存在");
        }
        if ("1".equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用", username);
            throw new UsernameNotFoundException("登录用户：" + username + " 已被停用");
        }

        // 获取权限列表
        Set<String> permissions = new HashSet<>();
        // 管理员拥有所有权限
        if (user.getUserId() == 1L) {
            permissions.add("*:*:*");
        } else {
            List<String> perms = menuService.selectPermsByUserId(user.getUserId());
            permissions.addAll(perms);
        }

        return new LoginUser(user, permissions);
    }
}
