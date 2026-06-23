package com.sumum.pay.service.impl;

import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;
import com.sumum.pay.service.IPayOrderService;
import com.sumum.pay.service.IPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 统一支付服务门面实现
 *
 * @author sumum
 */
@Service
public class PayServiceImpl implements IPayService {

    @Autowired
    private IPayOrderService payOrderService;

    @Override
    public PayResponse pay(String channelCode, String subject, Long amount, String orderNo) {
        PayRequest request = new PayRequest();
        request.setChannelCode(channelCode);
        request.setSubject(subject);
        request.setAmount(amount);
        request.setOrderNo(orderNo);
        return payOrderService.createOrderAndPay(request);
    }

    @Override
    public PayResponse pay(PayRequest request) {
        return payOrderService.createOrderAndPay(request);
    }

    @Override
    public OrderQueryResponse queryOrder(String orderNo) {
        return payOrderService.queryOrder(orderNo);
    }

    @Override
    public boolean closeOrder(String orderNo) {
        return payOrderService.closeOrder(orderNo);
    }
}
