package com.sumum.pay.core;

import com.sumum.pay.model.ChannelConfig;

/**
 * 支付渠道抽象基类
 *
 * @author sumum
 */
public abstract class AbstractPayChannel implements PayChannel {

    /** 渠道配置 */
    protected ChannelConfig config;

    @Override
    public void init(ChannelConfig config) {
        this.config = config;
        doInit(config);
    }

    /**
     * 子类初始化
     */
    protected abstract void doInit(ChannelConfig config);

    @Override
    public String getChannelCode() {
        return config != null ? config.getChannelCode() : null;
    }

    @Override
    public String getChannelType() {
        return config != null ? config.getChannelType() : null;
    }

    /**
     * 获取回调地址
     */
    protected String getNotifyUrl() {
        return config != null ? config.getNotifyUrl() : null;
    }

    /**
     * 获取同步返回地址
     */
    protected String getReturnUrl() {
        return config != null ? config.getReturnUrl() : null;
    }

    /**
     * 是否沙箱环境
     */
    protected boolean isSandbox() {
        return config != null && Boolean.TRUE.equals(config.getSandbox());
    }
}
