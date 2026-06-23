package com.sumum.wechat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 微信登录请求
 *
 * @author sumum
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxLoginRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 微信登录code */
    private String code;

    /** 用户昵称 */
    private String nickname;

    /** 头像URL */
    private String avatarUrl;

    /** 性别 */
    private Integer gender;

    /** 国家 */
    private String country;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 语言 */
    private String language;
}
