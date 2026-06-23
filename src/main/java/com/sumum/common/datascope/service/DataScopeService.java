package com.sumum.common.datascope.service;

import java.util.List;

/**
 * 数据权限服务接口
 * 提供数据权限相关的查询方法
 *
 * @author sumum
 */
public interface DataScopeService {

    /**
     * 获取角色关联的部门ID列表（用于自定义数据权限）
     *
     * @param roleId 角色ID
     * @return 部门ID列表
     */
    List<Long> getRoleDeptIds(Long roleId);

    /**
     * 获取部门及其所有下级部门ID列表
     *
     * @param deptId 部门ID
     * @return 部门ID列表（包含自身）
     */
    List<Long> getDeptAndChildIds(Long deptId);
}
