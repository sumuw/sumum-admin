package com.sumum.common.datascope.context;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 数据权限上下文
 * 存储当前请求的数据权限信息
 *
 * @author sumum
 */
@Data
public class DataScopeContext implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 部门表别名 */
    private String deptAlias;

    /** 用户表别名 */
    private String userAlias;

    /** 数据权限范围（1全部 2自定义 3本部门 4本部门及下级 5仅本人） */
    private String dataScope;

    /** 当前用户部门ID */
    private Long deptId;

    /** 当前用户名 */
    private String userName;

    /** 自定义权限的部门ID列表 */
    private List<Long> deptIds;

    /** 是否超级管理员（超级管理员跳过数据权限） */
    private boolean admin;

    /**
     * 构建数据权限SQL条件
     */
    public String buildSqlFilter() {
        // 超级管理员不过滤
        if (isAdmin()) {
            return "";
        }

        // 全部权限不过滤
        if ("1".equals(dataScope)) {
            return "";
        }

        StringBuilder sql = new StringBuilder();

        switch (dataScope) {
            case "2": // 自定义权限
                if (deptIds != null && !deptIds.isEmpty()) {
                    if (deptAlias != null && !deptAlias.isEmpty()) {
                        sql.append(String.format(" AND %s.dept_id IN (%s)", 
                            deptAlias, joinIds(deptIds)));
                    }
                }
                break;
            case "3": // 本部门权限
                if (deptAlias != null && !deptAlias.isEmpty() && deptId != null) {
                    sql.append(String.format(" AND %s.dept_id = %d", deptAlias, deptId));
                }
                break;
            case "4": // 本部门及下级
                if (deptAlias != null && !deptAlias.isEmpty() && deptId != null) {
                    sql.append(String.format(
                        " AND %s.dept_id IN (SELECT dept_id FROM sys_dept WHERE del_flag = '0' AND (dept_id = %d OR ancestors LIKE '%%%d%%'))",
                        deptAlias, deptId, deptId));
                }
                break;
            case "5": // 仅本人
                if (userAlias != null && !userAlias.isEmpty() && userName != null) {
                    sql.append(String.format(" AND %s.create_by = '%s'", userAlias, userName));
                }
                break;
            default:
                break;
        }

        return sql.toString();
    }

    /**
     * 拼接ID列表
     */
    private String joinIds(List<Long> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(ids.get(i));
        }
        return sb.toString();
    }
}
