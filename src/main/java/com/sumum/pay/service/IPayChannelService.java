package com.sumum.pay.service;

import com.sumum.pay.core.PayChannel;
import com.sumum.pay.model.ChannelConfig;

/**
 * 支付渠道服务接口
 *
 * @author sumum
 */
public interface IPayChannelService {

    /**
     * 获取支付渠道实例
     *
     * @param channelCode 渠道编码
     * @return 支付渠道实例
     */
    PayChannel getPayChannel(String channelCode);

    /**
     * 获取渠道配置
     *
     * @param channelCode 渠道编码
     * @return 渠道配置
     */
    ChannelConfig getChannelConfig(String channelCode);

    /**
     * 刷新渠道配置缓存
     */
    void refreshChannelConfig();
}
