package com.sumum.common.datascope.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解
 * 
 * 用于标注需要数据权限过滤的方法。
 * 无论是否启用数据权限功能，注解都存在，只是在未启用时不生效。
 *
 * @author sumum
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DataScope {

    /**
     * 部门表别名
     * 用于SQL中关联部门表时的别名，如：sys_dept d 中的 d
     */
    String deptAlias() default "";

    /**
     * 用户表别名
     * 用于SQL中关联用户表时的别名，如：sys_user u 中的 u
     */
    String userAlias() default "";

    /**
     * 是否忽略数据权限
     * 用于特殊场景，强制跳过数据权限过滤
     */
    boolean ignore() default false;
}
