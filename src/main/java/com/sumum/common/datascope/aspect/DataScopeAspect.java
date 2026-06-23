package com.sumum.common.datascope.aspect;

import cn.hutool.core.util.StrUtil;
import com.sumum.common.datascope.annotation.DataScope;
import com.sumum.common.datascope.context.DataScopeContext;
import com.sumum.common.datascope.context.DataScopeHolder;
import com.sumum.common.datascope.service.DataScopeService;
import com.sumum.framework.security.LoginUser;
import com.sumum.system.domain.SysRole;
import com.sumum.system.domain.SysUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

/**
 * 数据权限切面
 * 拦截带有@DataScope注解的方法，构建数据权限上下文
 *
 * @author sumum
 */
@Aspect
public class DataScopeAspect {
    private static final Logger log = LoggerFactory.getLogger(DataScopeAspect.class);

    @Autowired(required = false)
    private DataScopeService dataScopeService;

    /**
     * 拦截带有@DataScope注解的方法
     */
    @Around("@annotation(dataScope)")
    public Object around(ProceedingJoinPoint point, DataScopeContext dataScope) throws Throwable {
        // 如果标记忽略，直接执行
        if (dataScope.ignore()) {
            return point.proceed();
        }

        try {
            // 构建数据权限上下文
            buildDataScopeContext(dataScope);
            return point.proceed();
        } finally {
            // 清除上下文
            DataScopeHolder.clear();
        }
    }

    /**
     * 构建数据权限上下文
     */
    private void buildDataScopeContext(DataScopeContext dataScope) {
        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof LoginUser)) {
            return;
        }

        LoginUser loginUser = (LoginUser) principal;
        SysUser user = loginUser.getUser();

        // 超级管理员跳过数据权限
        if (user.getUserId() == 1L) {
            dataScope.setAdmin(true);
            DataScopeHolder.set(dataScope);
            return;
        }

        // 设置用户信息
        dataScope.setDeptId(user.getDeptId());
        dataScope.setUserName(user.getUserName());

        // 获取用户角色
        List<SysRole> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            // 没有角色，默认仅本人权限
            dataScope.setDataScope("5");
            DataScopeHolder.set(dataScope);
            return;
        }

        // 遍历角色，获取最大权限范围
        // 权限范围：1 > 2 > 3 > 4 > 5
        String maxScope = "5";
        Long maxScopeRoleId = null;
        
        for (SysRole role : roles) {
            String scope = role.getDataScope();
            if (scope == null) {
                continue;
            }
            // 1=全部, 5=仅本人, 其他取最小值
            if ("1".equals(scope)) {
                maxScope = "1";
                maxScopeRoleId = role.getRoleId();
                break;
            }
            if (Integer.parseInt(scope) < Integer.parseInt(maxScope)) {
                maxScope = scope;
                maxScopeRoleId = role.getRoleId();
            }
        }

        dataScope.setDataScope(maxScope);

        // 如果是自定义权限，查询角色关联的部门
        if ("2".equals(maxScope) && maxScopeRoleId != null && dataScopeService != null) {
            List<Long> deptIds = dataScopeService.getRoleDeptIds(maxScopeRoleId);
            dataScope.setDeptIds(deptIds);
        }

        // 存入ThreadLocal
        DataScopeHolder.set(dataScope);
        log.debug("数据权限设置: userId={}, dataScope={}, deptId={}", 
            user.getUserId(), maxScope, user.getDeptId());
    }
}
