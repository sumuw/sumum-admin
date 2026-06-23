package com.sumum.pay.model;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Map;

/**
 * 统一支付请求
 *
 * @author sumum
 */
@Data
public class PayRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商户订单号（为空则自动生成） */
    private String orderNo;

    /** 支付渠道编码（必填） */
    @NotBlank(message = "支付渠道不能为空")
    private String channelCode;

    /** 订单标题（必填） */
    @NotBlank(message = "订单标题不能为空")
    private String subject;

    /** 订单描述 */
    private String body;

    /** 支付金额，单位：分（必填） */
    @NotNull(message = "支付金额不能为空")
    @Min(value = 1, message = "支付金额必须大于0")
    private Long amount;

    /** 货币类型，默认CNY */
    private String currency = "CNY";

    /** 异步通知地址（可选，为空则使用配置默认地址） */
    private String notifyUrl;

    /** 同步返回地址（可选） */
    private String returnUrl;

    /** 付款方ID（微信openId/支付宝buyerId等） */
    private String payerId;

    /** 付款方IP */
    private String payerIp;

    /** 订单过期时间（分钟） */
    private Integer expireMinutes;

    /** 业务系统ID */
    private String businessId;

    /** 业务类型 */
    private String businessType;

    /** 扩展参数 */
    private Map<String, String> extraParams;
}
