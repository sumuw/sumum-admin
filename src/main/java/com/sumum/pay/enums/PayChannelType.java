package com.sumum.pay.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付渠道类型枚举
 *
 * @author sumum
 */
@Getter
@AllArgsConstructor
public enum PayChannelType {

    /** 微信支付 */
    WECHAT("WECHAT", "微信支付"),

    /** 支付宝 */
    ALIPAY("ALIPAY", "支付宝"),

    /** 银联支付 */
    UNIONPAY("UNIONPAY", "银联支付");

    /** 渠道类型编码 */
    private final String code;

    /** 渠道类型名称 */
    private final String name;

    /**
     * 根据编码获取枚举
     */
    public static PayChannelType getByCode(String code) {
        for (PayChannelType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
