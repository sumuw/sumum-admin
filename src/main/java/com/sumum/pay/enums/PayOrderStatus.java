package com.sumum.pay.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付订单状态枚举
 *
 * @author sumum
 */
@Getter
@AllArgsConstructor
public enum PayOrderStatus {

    /** 待支付 */
    WAIT_PAY(0, "待支付"),

    /** 支付中 */
    PAYING(1, "支付中"),

    /** 支付成功 */
    SUCCESS(2, "支付成功"),

    /** 支付失败 */
    FAILED(3, "支付失败"),

    /** 已关闭 */
    CLOSED(4, "已关闭"),

    /** 已退款 */
    REFUNDED(5, "已退款");

    /** 状态码 */
    private final Integer code;

    /** 状态描述 */
    private final String desc;

    /**
     * 根据状态码获取枚举
     */
    public static PayOrderStatus getByCode(Integer code) {
        for (PayOrderStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
