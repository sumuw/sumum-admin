package com.sumum.pay.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一支付响应
 *
 * @author sumum
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否成功 */
    private boolean success;

    /** 商户订单号 */
    private String orderNo;

    /** 第三方交易号 */
    private String tradeNo;

    /** 支付渠道编码 */
    private String channelCode;

    /** 支付表单/H5页面/小程序参数等 */
    private String payData;

    /** 支付链接（H5跳转用） */
    private String payUrl;

    /** 小程序支付参数JSON */
    private String miniProgramParams;

    /** 错误码 */
    private String errorCode;

    /** 错误信息 */
    private String errorMsg;

    /**
     * 成功响应
     */
    public static PayResponse success(String orderNo, String channelCode, String payData) {
        return PayResponse.builder()
                .success(true)
                .orderNo(orderNo)
                .channelCode(channelCode)
                .payData(payData)
                .build();
    }

    /**
     * 失败响应
     */
    public static PayResponse fail(String errorCode, String errorMsg) {
        return PayResponse.builder()
                .success(false)
                .errorCode(errorCode)
                .errorMsg(errorMsg)
                .build();
    }
}
