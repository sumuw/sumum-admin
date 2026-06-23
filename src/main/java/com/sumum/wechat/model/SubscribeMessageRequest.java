package com.sumum.wechat.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 订阅消息请求
 *
 * @author sumum
 */
@Data
public class SubscribeMessageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户openid */
    private String openid;

    /** 模板ID */
    private String templateId;

    /** 点击跳转页面 */
    private String page;

    /** 消息数据 */
    private Map<String, Object> data;

    /** 小程序appid（不同小程序订阅时需要） */
    private String appId;
}
