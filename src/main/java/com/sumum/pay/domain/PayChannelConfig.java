package com.sumum.pay.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sumum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 支付渠道配置表
 *
 * @author sumum
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_channel_config")
public class PayChannelConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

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

    /** 备注 */
    private String remark;
}
