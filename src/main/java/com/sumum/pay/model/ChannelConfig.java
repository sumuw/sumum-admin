package com.sumum.pay.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 支付渠道配置（从数据库或配置文件加载）
 *
 * @author sumum
 */
@Data
public class ChannelConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 渠道编码 */
    private String channelCode;

    /** 渠道名称 */
    private String channelName;

    /** 渠道类型 */
    private String channelType;

    /** 配置模式（DB/FILE） */
    private String configMode;

    /** 是否启用 */
    private Boolean enabled;

    /** 是否沙箱环境 */
    private Boolean sandbox;

    /** 应用ID/APPID */
    private String appId;

    /** 商户号 */
    private String mchId;

    /** API密钥 */
    private String apiKey;

    /** API密钥/私钥 */
    private String apiSecret;

    /** 证书路径 */
    private String certPath;

    /** 回调地址 */
    private String notifyUrl;

    /** 同步返回地址 */
    private String returnUrl;

    /** 扩展配置JSON */
    private String extraConfig;
}
