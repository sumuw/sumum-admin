package com.sumum.wechat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 微信登录响应
 *
 * @author sumum
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxLoginResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否成功 */
    private boolean success;

    /** 用户token（自定义登录态） */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 微信用户ID */
    private Long wxUserId;

    /** openid */
    private String openid;

    /** 是否新用户 */
    private boolean newUser;

    /** 错误信息 */
    private String errorMsg;
}
