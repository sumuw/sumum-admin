package com.sumum.common.excel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel字典转换注解
 * 用于导出时将字典值转换为字典标签
 *
 * @author sumum
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelDictConvert {

    /**
     * 字典类型
     */
    String dictType();

    /**
     * 分隔符（多个值时使用）
     */
    String separator() default ",";

    /**
     * 读取时是否将字典标签转换为字典值
     */
    boolean readConvert() default true;
}
