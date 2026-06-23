package com.sumum.common.datascope.interceptor;

import cn.hutool.core.util.StrUtil;
import com.sumum.common.datascope.context.DataScopeContext;
import com.sumum.common.datascope.context.DataScopeHolder;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.Properties;

/**
 * 数据权限MyBatis拦截器
 * 自动为SQL添加数据权限过滤条件
 *
 * @author sumum
 */
@Intercepts({
    @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class DataScopeInterceptor implements Interceptor {
    private static final Logger log = LoggerFactory.getLogger(DataScopeInterceptor.class);

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 获取数据权限上下文
        DataScopeContext context = DataScopeHolder.get();
        
        // 没有上下文，直接执行
        if (context == null) {
            return invocation.proceed();
        }

        // 获取SQL过滤条件
        String sqlFilter = context.buildSqlFilter();
        
        // 没有过滤条件，直接执行
        if (StrUtil.isBlank(sqlFilter)) {
            return invocation.proceed();
        }

        // 获取StatementHandler
        StatementHandler handler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = SystemMetaObject.forObject(handler);

        // 获取MappedStatement，判断是否为SELECT语句
        MappedStatement ms = (MappedStatement) metaObject.getValue("delegate.mappedStatement");
        if (ms.getSqlCommandType() != SqlCommandType.SELECT) {
            return invocation.proceed();
        }

        // 获取原始SQL
        BoundSql boundSql = (BoundSql) metaObject.getValue("delegate.boundSql");
        String originalSql = boundSql.getSql();

        // 拼接数据权限条件
        String newSql = addDataScopeFilter(originalSql, sqlFilter);
        
        // 设置新的SQL
        metaObject.setValue("delegate.boundSql.sql", newSql);
        
        log.debug("数据权限SQL拦截: 原始SQL={}, 过滤条件={}", originalSql, sqlFilter);

        return invocation.proceed();
    }

    /**
     * 为SQL添加数据权限过滤条件
     */
    private String addDataScopeFilter(String originalSql, String sqlFilter) {
        if (StrUtil.isBlank(originalSql) || StrUtil.isBlank(sqlFilter)) {
            return originalSql;
        }

        // 去掉过滤条件开头的 AND
        String filter = sqlFilter.trim();
        if (filter.toUpperCase().startsWith("AND")) {
            filter = filter.substring(3).trim();
        }

        // 查找WHERE关键字的位置（不区分大小写）
        String upperSql = originalSql.toUpperCase();
        int whereIndex = upperSql.indexOf("WHERE");

        if (whereIndex == -1) {
            // 没有WHERE子句，添加WHERE
            // 查找GROUP BY、ORDER BY、LIMIT等位置
            int insertIndex = findInsertIndex(upperSql);
            if (insertIndex == -1) {
                return originalSql + " WHERE " + filter;
            } else {
                return originalSql.substring(0, insertIndex) + " WHERE " + filter + " " + originalSql.substring(insertIndex);
            }
        } else {
            // 有WHERE子句，在WHERE后面添加条件
            return originalSql.substring(0, whereIndex + 5) + " " + filter + " AND " + originalSql.substring(whereIndex + 6);
        }
    }

    /**
     * 查找SQL中应该插入WHERE的位置
     */
    private int findInsertIndex(String upperSql) {
        String[] keywords = {"GROUP BY", "ORDER BY", "LIMIT", "HAVING", "UNION"};
        int minIndex = upperSql.length();
        
        for (String keyword : keywords) {
            int index = upperSql.indexOf(keyword);
            if (index != -1 && index < minIndex) {
                minIndex = index;
            }
        }
        
        return minIndex == upperSql.length() ? -1 : minIndex;
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 不需要配置属性
    }
}
