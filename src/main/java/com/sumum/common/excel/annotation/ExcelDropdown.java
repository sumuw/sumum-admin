package com.sumum.common.excel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel下拉选项注解
 * 用于导入时提供下拉选项
 *
 * @author sumum
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelDropdown {

    /**
     * 下拉选项值
     */
    String[] value() default {};

    /**
     * 字典类型（从字典表获取选项）
     */
    String dictType() default "";
}
