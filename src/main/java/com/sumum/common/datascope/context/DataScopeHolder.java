package com.sumum.common.datascope.context;

/**
 * 数据权限上下文持有者
 * 使用ThreadLocal存储当前请求的数据权限上下文
 *
 * @author sumum
 */
public class DataScopeHolder {

    private static final ThreadLocal<DataScopeContext> CONTEXT = new ThreadLocal<>();

    /**
     * 设置数据权限上下文
     */
    public static void set(DataScopeContext context) {
        CONTEXT.set(context);
    }

    /**
     * 获取数据权限上下文
     */
    public static DataScopeContext get() {
        return CONTEXT.get();
    }

    /**
     * 获取数据权限SQL条件
     */
    public static String getSqlFilter() {
        DataScopeContext context = get();
        if (context != null) {
            return context.buildSqlFilter();
        }
        return "";
    }

    /**
     * 清除数据权限上下文
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
