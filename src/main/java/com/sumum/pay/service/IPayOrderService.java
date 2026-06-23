package com.sumum.pay.service;

import com.sumum.pay.domain.PayOrder;
import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;

/**
 * 支付订单服务接口
 *
 * @author sumum
 */
public interface IPayOrderService {

    /**
     * 创建支付订单并发起支付
     *
     * @param request 支付请求
     * @return 支付响应
     */
    PayResponse createOrderAndPay(PayRequest request);

    /**
     * 查询订单状态
     *
     * @param orderNo 商户订单号
     * @return 订单查询响应
     */
    OrderQueryResponse queryOrder(String orderNo);

    /**
     * 根据订单号查询订单
     *
     * @param orderNo 商户订单号
     * @return 订单信息
     */
    PayOrder getOrderByOrderNo(String orderNo);

    /**
     * 更新订单状态
     *
     * @param orderNo 订单号
     * @param status 状态
     * @param tradeNo 第三方交易号
     * @return 是否成功
     */
    boolean updateOrderStatus(String orderNo, Integer status, String tradeNo);

    /**
     * 关闭订单
     *
     * @param orderNo 商户订单号
     * @return 是否成功
     */
    boolean closeOrder(String orderNo);
}
