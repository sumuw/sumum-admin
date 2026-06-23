package com.sumum.pay.core;

import com.sumum.pay.model.ChannelConfig;
import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayNotify;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;

/**
 * 支付渠道接口（所有支付渠道实现此接口）
 *
 * @author sumum
 */
public interface PayChannel {

    /**
     * 获取渠道编码
     */
    String getChannelCode();

    /**
     * 获取渠道类型
     */
    String getChannelType();

    /**
     * 初始化渠道配置
     */
    void init(ChannelConfig config);

    /**
     * 发起支付
     *
     * @param request 支付请求
     * @return 支付响应
     */
    PayResponse pay(PayRequest request);

    /**
     * 查询订单
     *
     * @param orderNo 商户订单号
     * @return 订单查询响应
     */
    OrderQueryResponse queryOrder(String orderNo);

    /**
     * 验证回调通知
     *
     * @param rawData 原始通知数据
     * @return 支付通知
     */
    PayNotify verifyNotify(String rawData);

    /**
     * 关闭订单
     *
     * @param orderNo 商户订单号
     * @return 是否成功
     */
    boolean closeOrder(String orderNo);
}
