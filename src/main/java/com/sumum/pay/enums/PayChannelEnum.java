package com.sumum.pay.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付渠道编码枚举
 *
 * @author sumum
 */
@Getter
@AllArgsConstructor
public enum PayChannelEnum {

    /** 微信H5支付 */
    WECHAT_H5("WECHAT_H5", "微信H5支付", PayChannelType.WECHAT),

    /** 微信小程序支付 */
    WECHAT_MINI("WECHAT_MINI", "微信小程序支付", PayChannelType.WECHAT),

    /** 微信Native支付 */
    WECHAT_NATIVE("WECHAT_NATIVE", "微信扫码支付", PayChannelType.WECHAT),

    /** 微信APP支付 */
    WECHAT_APP("WECHAT_APP", "微信APP支付", PayChannelType.WECHAT),

    /** 支付宝H5支付 */
    ALIPAY_H5("ALIPAY_H5", "支付宝H5支付", PayChannelType.ALIPAY),

    /** 支付宝PC支付 */
    ALIPAY_PC("ALIPAY_PC", "支付宝PC支付", PayChannelType.ALIPAY),

    /** 支付宝APP支付 */
    ALIPAY_APP("ALIPAY_APP", "支付宝APP支付", PayChannelType.ALIPAY);

    /** 渠道编码 */
    private final String code;

    /** 渠道名称 */
    private final String name;

    /** 渠道类型 */
    private final PayChannelType channelType;

    /**
     * 根据编码获取枚举
     */
    public static PayChannelEnum getByCode(String code) {
        for (PayChannelEnum channel : values()) {
            if (channel.getCode().equals(code)) {
                return channel;
            }
        }
        return null;
    }
}
