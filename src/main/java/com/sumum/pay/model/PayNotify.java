package com.sumum.pay.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 支付回调通知
 *
 * @author sumum
 */
@Data
public class PayNotify implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商户订单号 */
    private String orderNo;

    /** 第三方交易号 */
    private String tradeNo;

    /** 支付渠道编码 */
    private String channelCode;

    /** 支付状态 */
    private Integer status;

    /** 支付金额（分） */
    private Long amount;

    /** 付款方ID */
    private String payerId;

    /** 支付成功时间 */
    private String successTime;

    /** 原始通知数据 */
    private Map<String, String> rawData;
}
