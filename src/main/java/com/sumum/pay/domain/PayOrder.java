package com.sumum.pay.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.sumum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 支付订单表
 *
 * @author sumum
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_order")
public class PayOrder extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商户订单号 */
    private String orderNo;

    /** 第三方交易号 */
    private String tradeNo;

    /** 支付渠道编码 */
    private String channelCode;

    /** 订单标题 */
    private String subject;

    /** 订单描述 */
    private String body;

    /** 支付金额（分） */
    private Long amount;

    /** 货币类型 */
    private String currency;

    /** 订单状态 */
    private Integer status;

    /** 付款方ID */
    private String payerId;

    /** 付款方IP */
    private String payerIp;

    /** 支付成功时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime successTime;

    /** 订单过期时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    /** 异步通知地址 */
    private String notifyUrl;

    /** 同步返回地址 */
    private String returnUrl;

    /** 扩展参数JSON */
    private String extraParams;

    /** 业务系统ID */
    private String businessId;

    /** 业务类型 */
    private String businessType;

    /** 错误信息 */
    private String errorMsg;
}
