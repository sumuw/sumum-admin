package com.sumum.pay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sumum.pay.core.PayChannel;
import com.sumum.pay.domain.PayChannelConfig;
import com.sumum.pay.mapper.PayChannelConfigMapper;
import com.sumum.pay.model.ChannelConfig;
import com.sumum.pay.service.IPayChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 支付渠道服务实现
 * 支持数据库配置和配置文件配置两种模式
 *
 * @author sumum
 */
@Service
public class PayChannelServiceImpl implements IPayChannelService {
    private static final Logger log = LoggerFactory.getLogger(PayChannelServiceImpl.class);

    @Autowired
    private PayChannelConfigMapper channelConfigMapper;

    @Autowired
    private Map<String, PayChannel> payChannelMap;

    /** 渠道配置缓存 */
    private final ConcurrentHashMap<String, ChannelConfig> configCache = new ConcurrentHashMap<>();

    /** 渠道实例缓存 */
    private final ConcurrentHashMap<String, PayChannel> channelCache = new ConcurrentHashMap<>();

    // ========== 配置文件方式配置 ==========
    @Value("${pay.wechat.h5.appId:}")
    private String wechatH5AppId;
    @Value("${pay.wechat.h5.mchId:}")
    private String wechatH5MchId;
    @Value("${pay.wechat.h5.apiKey:}")
    private String wechatH5ApiKey;
    @Value("${pay.wechat.h5.apiSecret:}")
    private String wechatH5ApiSecret;
    @Value("${pay.wechat.h5.certPath:}")
    private String wechatH5CertPath;
    @Value("${pay.wechat.h5.notifyUrl:}")
    private String wechatH5NotifyUrl;

    @Value("${pay.wechat.mini.appId:}")
    private String wechatMiniAppId;
    @Value("${pay.wechat.mini.mchId:}")
    private String wechatMiniMchId;
    @Value("${pay.wechat.mini.apiKey:}")
    private String wechatMiniApiKey;
    @Value("${pay.wechat.mini.apiSecret:}")
    private String wechatMiniApiSecret;
    @Value("${pay.wechat.mini.certPath:}")
    private String wechatMiniCertPath;
    @Value("${pay.wechat.mini.notifyUrl:}")
    private String wechatMiniNotifyUrl;

    @Value("${pay.alipay.h5.appId:}")
    private String alipayH5AppId;
    @Value("${pay.alipay.h5.apiSecret:}")
    private String alipayH5ApiSecret;
    @Value("${pay.alipay.h5.apiKey:}")
    private String alipayH5ApiKey;
    @Value("${pay.alipay.h5.notifyUrl:}")
    private String alipayH5NotifyUrl;
    @Value("${pay.alipay.h5.returnUrl:}")
    private String alipayH5ReturnUrl;

    @PostConstruct
    public void init() {
        refreshChannelConfig();
    }

    @Override
    public PayChannel getPayChannel(String channelCode) {
        // 从缓存获取
        PayChannel channel = channelCache.get(channelCode);
        if (channel != null) {
            return channel;
        }

        // 获取配置
        ChannelConfig config = getChannelConfig(channelCode);
        if (config == null || !Boolean.TRUE.equals(config.getEnabled())) {
            log.warn("支付渠道不存在或未启用: {}", channelCode);
            return null;
        }

        // 获取渠道实例
        String channelType = config.getChannelType();
        channel = payChannelMap.get(channelType.toLowerCase() + "PayChannel");
        if (channel == null) {
            log.warn("支付渠道实现未找到: {}", channelType);
            return null;
        }

        // 初始化并缓存
        channel.init(config);
        channelCache.put(channelCode, channel);
        return channel;
    }

    @Override
    public ChannelConfig getChannelConfig(String channelCode) {
        // 先从缓存获取
        ChannelConfig config = configCache.get(channelCode);
        if (config != null) {
            return config;
        }

        // 从数据库加载
        config = loadFromDatabase(channelCode);
        if (config != null) {
            configCache.put(channelCode, config);
            return config;
        }

        // 从配置文件加载
        config = loadFromFile(channelCode);
        if (config != null) {
            configCache.put(channelCode, config);
            return config;
        }

        return null;
    }

    @Override
    public void refreshChannelConfig() {
        configCache.clear();
        channelCache.clear();
        log.info("支付渠道配置缓存已刷新");
    }

    /**
     * 从数据库加载配置
     */
    private ChannelConfig loadFromDatabase(String channelCode) {
        PayChannelConfig entity = channelConfigMapper.selectOne(
            new LambdaQueryWrapper<PayChannelConfig>()
                .eq(PayChannelConfig::getChannelCode, channelCode)
                .eq(PayChannelConfig::getEnabled, true)
        );
        if (entity == null || !"DB".equals(entity.getConfigMode())) {
            return null;
        }

        ChannelConfig config = new ChannelConfig();
        BeanUtils.copyProperties(entity, config);
        return config;
    }

    /**
     * 从配置文件加载配置
     */
    private ChannelConfig loadFromFile(String channelCode) {
        ChannelConfig config = new ChannelConfig();
        config.setChannelCode(channelCode);
        config.setConfigMode("FILE");
        config.setEnabled(true);
        config.setSandbox(false);

        switch (channelCode) {
            case "WECHAT_H5":
                config.setChannelName("微信H5支付");
                config.setChannelType("WECHAT");
                config.setAppId(wechatH5AppId);
                config.setMchId(wechatH5MchId);
                config.setApiKey(wechatH5ApiKey);
                config.setApiSecret(wechatH5ApiSecret);
                config.setCertPath(wechatH5CertPath);
                config.setNotifyUrl(wechatH5NotifyUrl);
                break;
            case "WECHAT_MINI":
                config.setChannelName("微信小程序支付");
                config.setChannelType("WECHAT");
                config.setAppId(wechatMiniAppId);
                config.setMchId(wechatMiniMchId);
                config.setApiKey(wechatMiniApiKey);
                config.setApiSecret(wechatMiniApiSecret);
                config.setCertPath(wechatMiniCertPath);
                config.setNotifyUrl(wechatMiniNotifyUrl);
                break;
            case "ALIPAY_H5":
                config.setChannelName("支付宝H5支付");
                config.setChannelType("ALIPAY");
                config.setAppId(alipayH5AppId);
                config.setApiSecret(alipayH5ApiSecret);
                config.setApiKey(alipayH5ApiKey);
                config.setNotifyUrl(alipayH5NotifyUrl);
                config.setReturnUrl(alipayH5ReturnUrl);
                break;
            default:
                return null;
        }

        // 检查配置是否有效
        if (config.getAppId() == null || config.getAppId().isEmpty()) {
            log.debug("支付渠道 {} 配置文件未配置", channelCode);
            return null;
        }

        return config;
    }
}
