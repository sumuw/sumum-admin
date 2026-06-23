package com.sumum.pay.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 支付订单查询响应
 *
 * @author sumum
 */
@Data
public class OrderQueryResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否成功 */
    private boolean success;

    /** 商户订单号 */
    private String orderNo;

    /** 第三方交易号 */
    private String tradeNo;

    /** 支付渠道编码 */
    private String channelCode;

    /** 订单状态 */
    private Integer status;

    /** 订单状态描述 */
    private String statusDesc;

    /** 支付金额（分） */
    private Long amount;

    /** 付款方ID */
    private String payerId;

    /** 支付成功时间 */
    private LocalDateTime successTime;

    /** 错误码 */
    private String errorCode;

    /** 错误信息 */
    private String errorMsg;
}
