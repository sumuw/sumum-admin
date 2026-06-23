package com.sumum.pay.service;

import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;

/**
 * 统一支付服务门面（业务系统调用此接口）
 * 最小化调用：只需传入渠道编码、金额、标题即可
 *
 * @author sumum
 */
public interface IPayService {

    /**
     * 发起支付（最简调用）
     *
     * @param channelCode 渠道编码（WECHAT_H5/WECHAT_MINI/ALIPAY_H5）
     * @param subject     订单标题
     * @param amount      支付金额（分）
     * @param orderNo     商户订单号（为空则自动生成）
     * @return 支付响应
     */
    PayResponse pay(String channelCode, String subject, Long amount, String orderNo);

    /**
     * 发起支付（完整参数）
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
     * 关闭订单
     *
     * @param orderNo 商户订单号
     * @return 是否成功
     */
    boolean closeOrder(String orderNo);
}
