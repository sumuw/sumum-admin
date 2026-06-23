package com.sumum.web.controller;

import com.sumum.common.core.domain.R;
import com.sumum.pay.core.PayChannel;
import com.sumum.pay.domain.PayOrder;
import com.sumum.pay.enums.PayOrderStatus;
import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayNotify;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;
import com.sumum.pay.service.IPayChannelService;
import com.sumum.pay.service.IPayOrderService;
import com.sumum.pay.service.IPayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;

/**
 * 支付管理Controller
 *
 * @author sumum
 */
@RestController
@RequestMapping("/pay")
public class PayController {
    private static final Logger log = LoggerFactory.getLogger(PayController.class);

    @Autowired
    private IPayService payService;

    @Autowired
    private IPayOrderService payOrderService;

    @Autowired
    private IPayChannelService payChannelService;

    /**
     * 发起支付
     */
    @PostMapping("/create")
    public R<PayResponse> create(@RequestBody PayRequest request) {
        PayResponse response = payService.pay(request);
        if (response.isSuccess()) {
            return R.ok(response, "支付创建成功");
        } else {
            return R.fail(response.getErrorMsg());
        }
    }

    /**
     * 查询订单
     */
    @GetMapping("/query/{orderNo}")
    public R<OrderQueryResponse> query(@PathVariable String orderNo) {
        OrderQueryResponse response = payService.queryOrder(orderNo);
        if (response.isSuccess()) {
            return R.ok(response);
        } else {
            return R.fail(response.getErrorMsg());
        }
    }

    /**
     * 关闭订单
     */
    @PostMapping("/close/{orderNo}")
    public R<Void> close(@PathVariable String orderNo) {
        boolean success = payService.closeOrder(orderNo);
        return success ? R.ok() : R.fail("关闭订单失败");
    }

    /**
     * 微信支付回调
     */
    @PostMapping("/notify/wechat")
    public String wechatNotify(HttpServletRequest request) {
        try {
            String xmlData = readRequestBody(request);
            log.info("微信支付回调: {}", xmlData);

            // 解析回调
            PayChannel channel = payChannelService.getPayChannel("WECHAT_H5");
            if (channel == null) {
                channel = payChannelService.getPayChannel("WECHAT_MINI");
            }

            if (channel != null) {
                PayNotify notify = channel.verifyNotify(xmlData);
                if (notify != null && notify.getStatus() == PayOrderStatus.SUCCESS.getCode()) {
                    // 更新订单状态
                    payOrderService.updateOrderStatus(notify.getOrderNo(), PayOrderStatus.SUCCESS.getCode(), notify.getTradeNo());

                    // 记录回调日志（可选）
                    log.info("微信支付回调处理成功: orderNo={}", notify.getOrderNo());
                    return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
                }
            }

            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[FAIL]]></return_msg></xml>";
        } catch (Exception e) {
            log.error("微信支付回调处理异常", e);
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[FAIL]]></return_msg></xml>";
        }
    }

    /**
     * 支付宝支付回调
     */
    @PostMapping("/notify/alipay")
    public String alipayNotify(HttpServletRequest request) {
        try {
            String formData = readFormData(request);
            log.info("支付宝支付回调: {}", formData);

            PayChannel channel = payChannelService.getPayChannel("ALIPAY_H5");
            if (channel != null) {
                PayNotify notify = channel.verifyNotify(formData);
                if (notify != null && notify.getStatus() == PayOrderStatus.SUCCESS.getCode()) {
                    // 更新订单状态
                    payOrderService.updateOrderStatus(notify.getOrderNo(), PayOrderStatus.SUCCESS.getCode(), notify.getTradeNo());

                    log.info("支付宝支付回调处理成功: orderNo={}", notify.getOrderNo());
                    return "success";
                }
            }

            return "fail";
        } catch (Exception e) {
            log.error("支付宝支付回调处理异常", e);
            return "fail";
        }
    }

    /**
     * 微信支付同步返回
     */
    @GetMapping("/return/wechat")
    public String wechatReturn(@RequestParam(required = false) String out_trade_no) {
        if (out_trade_no != null) {
            // 查询订单状态
            OrderQueryResponse response = payService.queryOrder(out_trade_no);
            if (response.isSuccess() && response.getStatus() == PayOrderStatus.SUCCESS.getCode()) {
                return "支付成功！订单号：" + out_trade_no;
            }
        }
        return "支付处理中...";
    }

    /**
     * 支付宝支付同步返回
     */
    @GetMapping("/return/alipay")
    public String alipayReturn(@RequestParam(required = false) String out_trade_no) {
        if (out_trade_no != null) {
            OrderQueryResponse response = payService.queryOrder(out_trade_no);
            if (response.isSuccess() && response.getStatus() == PayOrderStatus.SUCCESS.getCode()) {
                return "支付成功！订单号：" + out_trade_no;
            }
        }
        return "支付处理中...";
    }

    /**
     * 读取请求体（XML）
     */
    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    /**
     * 读取表单数据
     */
    private String readFormData(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
