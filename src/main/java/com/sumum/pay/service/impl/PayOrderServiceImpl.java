package com.sumum.pay.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sumum.common.core.domain.R;
import com.sumum.pay.core.PayChannel;
import com.sumum.pay.domain.PayOrder;
import com.sumum.pay.enums.PayOrderStatus;
import com.sumum.pay.mapper.PayOrderMapper;
import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayNotify;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;
import com.sumum.pay.service.IPayChannelService;
import com.sumum.pay.service.IPayOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 支付订单服务实现
 *
 * @author sumum
 */
@Service
public class PayOrderServiceImpl implements IPayOrderService {
    private static final Logger log = LoggerFactory.getLogger(PayOrderServiceImpl.class);

    @Autowired
    private PayOrderMapper payOrderMapper;

    @Autowired
    private IPayChannelService payChannelService;

    @Override
    @Transactional
    public PayResponse createOrderAndPay(PayRequest request) {
        try {
            // 1. 获取支付渠道
            PayChannel channel = payChannelService.getPayChannel(request.getChannelCode());
            if (channel == null) {
                return PayResponse.fail("CHANNEL_NOT_FOUND", "支付渠道不存在或未启用");
            }

            // 2. 生成订单号
            String orderNo = request.getOrderNo();
            if (orderNo == null || orderNo.isEmpty()) {
                orderNo = generateOrderNo();
            }

            // 3. 创建订单记录
            PayOrder order = new PayOrder();
            order.setOrderNo(orderNo);
            order.setChannelCode(request.getChannelCode());
            order.setSubject(request.getSubject());
            order.setBody(request.getBody());
            order.setAmount(request.getAmount());
            order.setCurrency(request.getCurrency() != null ? request.getCurrency() : "CNY");
            order.setStatus(PayOrderStatus.WAIT_PAY.getCode());
            order.setPayerId(request.getPayerId());
            order.setPayerIp(request.getPayerIp());
            order.setBusinessId(request.getBusinessId());
            order.setBusinessType(request.getBusinessType());
            order.setExtraParams(request.getExtraParams() != null ? request.getExtraParams().toString() : null);

            // 设置过期时间
            if (request.getExpireMinutes() != null) {
                order.setExpireTime(LocalDateTime.now().plusMinutes(request.getExpireMinutes()));
            } else {
                order.setExpireTime(LocalDateTime.now().plusMinutes(30));
            }

            // 设置通知地址
            order.setNotifyUrl(request.getNotifyUrl());
            order.setReturnUrl(request.getReturnUrl());

            payOrderMapper.insert(order);

            // 4. 调用支付渠道发起支付
            request.setOrderNo(orderNo);
            PayResponse response = channel.pay(request);

            if (response.isSuccess()) {
                // 更新订单状态为支付中
                order.setStatus(PayOrderStatus.PAYING.getCode());
                if (response.getTradeNo() != null) {
                    order.setTradeNo(response.getTradeNo());
                }
                payOrderMapper.updateById(order);
            } else {
                // 更新订单状态为失败
                order.setStatus(PayOrderStatus.FAILED.getCode());
                order.setErrorMsg(response.getErrorMsg());
                payOrderMapper.updateById(order);
            }

            return response;
        } catch (Exception e) {
            log.error("创建支付订单异常", e);
            return PayResponse.fail("SYSTEM_ERROR", "系统异常：" + e.getMessage());
        }
    }

    @Override
    public OrderQueryResponse queryOrder(String orderNo) {
        // 先查本地订单
        PayOrder order = getOrderByOrderNo(orderNo);
        if (order == null) {
            OrderQueryResponse response = new OrderQueryResponse();
            response.setSuccess(false);
            response.setErrorCode("ORDER_NOT_FOUND");
            response.setErrorMsg("订单不存在");
            return response;
        }

        // 如果订单已经是终态，直接返回
        if (order.getStatus() == PayOrderStatus.SUCCESS.getCode() ||
            order.getStatus() == PayOrderStatus.CLOSED.getCode() ||
            order.getStatus() == PayOrderStatus.REFUNDED.getCode()) {
            OrderQueryResponse response = new OrderQueryResponse();
            response.setSuccess(true);
            response.setOrderNo(order.getOrderNo());
            response.setTradeNo(order.getTradeNo());
            response.setChannelCode(order.getChannelCode());
            response.setStatus(order.getStatus());
            response.setStatusDesc(PayOrderStatus.getByCode(order.getStatus()).getDesc());
            response.setAmount(order.getAmount());
            response.setPayerId(order.getPayerId());
            response.setSuccessTime(order.getSuccessTime());
            return response;
        }

        // 调用第三方查询
        PayChannel channel = payChannelService.getPayChannel(order.getChannelCode());
        if (channel == null) {
            OrderQueryResponse response = new OrderQueryResponse();
            response.setSuccess(false);
            response.setErrorCode("CHANNEL_NOT_FOUND");
            response.setErrorMsg("支付渠道不存在");
            return response;
        }

        OrderQueryResponse response = channel.queryOrder(orderNo);

        // 同步订单状态
        if (response.isSuccess() && response.getStatus() != null) {
            order.setStatus(response.getStatus());
            if (response.getTradeNo() != null) {
                order.setTradeNo(response.getTradeNo());
            }
            if (response.getSuccessTime() != null) {
                order.setSuccessTime(response.getSuccessTime());
            }
            if (response.getPayerId() != null) {
                order.setPayerId(response.getPayerId());
            }
            payOrderMapper.updateById(order);
        }

        return response;
    }

    @Override
    public PayOrder getOrderByOrderNo(String orderNo) {
        return payOrderMapper.selectOne(
            new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOrderNo, orderNo)
        );
    }

    @Override
    @Transactional
    public boolean updateOrderStatus(String orderNo, Integer status, String tradeNo) {
        PayOrder order = getOrderByOrderNo(orderNo);
        if (order == null) {
            return false;
        }
        order.setStatus(status);
        if (tradeNo != null) {
            order.setTradeNo(tradeNo);
        }
        if (status == PayOrderStatus.SUCCESS.getCode()) {
            order.setSuccessTime(LocalDateTime.now());
        }
        return payOrderMapper.updateById(order) > 0;
    }

    @Override
    public boolean closeOrder(String orderNo) {
        PayOrder order = getOrderByOrderNo(orderNo);
        if (order == null) {
            return false;
        }

        // 调用第三方关闭
        PayChannel channel = payChannelService.getPayChannel(order.getChannelCode());
        if (channel != null) {
            channel.closeOrder(orderNo);
        }

        // 更新本地状态
        order.setStatus(PayOrderStatus.CLOSED.getCode());
        return payOrderMapper.updateById(order) > 0;
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "PAY" + IdUtil.getSnowflakeNextIdStr();
    }
}
