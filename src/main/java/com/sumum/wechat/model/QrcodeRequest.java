package com.sumum.wechat.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 小程序码请求
 *
 * @author sumum
 */
@Data
public class QrcodeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 场景值（最大32个字符） */
    private String scene;

    /** 页面路径（不填默认首页） */
    private String page;

    /** 宽度（px，默认430） */
    private Integer width;

    /** 是否透明底色 */
    private Boolean isHyaline;

    /** 自动配置线条颜色 */
    private Boolean autoColor;
}
