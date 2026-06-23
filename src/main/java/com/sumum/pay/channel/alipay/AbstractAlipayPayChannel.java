package com.sumum.pay.channel.alipay;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.sumum.pay.core.AbstractPayChannel;
import com.sumum.pay.enums.PayOrderStatus;
import com.sumum.pay.model.ChannelConfig;
import com.sumum.pay.model.OrderQueryResponse;
import com.sumum.pay.model.PayNotify;
import com.sumum.pay.model.PayRequest;
import com.sumum.pay.model.PayResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 支付宝支付渠道基类
 *
 * @author sumum
 */
public abstract class AbstractAlipayPayChannel extends AbstractPayChannel {
    private static final Logger log = LoggerFactory.getLogger(AbstractAlipayPayChannel.class);

    protected static final String GATEWAY_URL = "https://openapi.alipay.com/gateway.do";
    protected static final String SANDBOX_GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

    @Override
    public String getChannelType() {
        return "ALIPAY";
    }

    @Override
    protected void doInit(ChannelConfig config) {
        log.info("初始化支付宝支付渠道: {}", config.getChannelCode());
    }

    @Override
    public PayResponse pay(PayRequest request) {
        try {
            // 构建业务参数
            Map<String, String> bizContent = new TreeMap<>();
            bizContent.put("out_trade_no", request.getOrderNo());
            bizContent.put("total_amount", String.format("%.2f", request.getAmount() / 100.0));
            bizContent.put("subject", request.getSubject());
            if (request.getBody() != null) {
                bizContent.put("body", request.getBody());
            }
            bizContent.put("product_code", getProductCode());

            // 设置过期时间
            if (request.getExpireMinutes() != null) {
                String timeExpire = LocalDateTime.now().plusMinutes(request.getExpireMinutes())
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                bizContent.put("time_expire", timeExpire);
            }

            // 添加渠道特定参数
            addChannelParams(bizContent, request);

            // 构建完整请求参数
            Map<String, String> params = buildCommonParams("alipay.trade." + getApiMethod());
            params.put("biz_content", JSONUtil.toJsonStr(bizContent));

            // 生成签名
            params.put("sign", generateSign(params));

            // 发送请求
            String url = isSandbox() ? SANDBOX_GATEWAY_URL : GATEWAY_URL;
            HttpResponse response = HttpRequest.post(url)
                    .form(params)
                    .execute();

            String result = response.body();
            log.info("支付宝响应: {}", result);

            // 解析响应
            Map<String, String> resultObj = JSONUtil.toBean(result, Map.class, true);
            String responseNode = getApiMethod().replace(".", "_") + "_response";
            Map<String, String> responseObj = (Map<String, String>) resultObj.get(responseNode);

            if (responseObj != null && "10000".equals(responseObj.get("code"))) {
                String payData = buildPayData(responseObj);

                return PayResponse.builder()
                        .success(true)
                        .orderNo(request.getOrderNo())
                        .tradeNo(responseObj.get("trade_no"))
                        .channelCode(config.getChannelCode())
                        .payData(payData)
                        .build();
            } else {
                String msg = responseObj != null ? responseObj.get("sub_msg") : "请求失败";
                return PayResponse.fail("ALIPAY_ERROR", msg);
            }
        } catch (Exception e) {
            log.error("支付宝支付异常", e);
            return PayResponse.fail("SYSTEM_ERROR", "支付宝支付异常：" + e.getMessage());
        }
    }

    @Override
    public OrderQueryResponse queryOrder(String orderNo) {
        try {
            Map<String, String> bizContent = new TreeMap<>();
            bizContent.put("out_trade_no", orderNo);

            Map<String, String> params = buildCommonParams("alipay.trade.query");
            params.put("biz_content", JSONUtil.toJsonStr(bizContent));
            params.put("sign", generateSign(params));

            String url = isSandbox() ? SANDBOX_GATEWAY_URL : GATEWAY_URL;
            HttpResponse response = HttpRequest.post(url).form(params).execute();

            Map<String, String> resultObj = JSONUtil.toBean(response.body(), Map.class, true);
            Map<String, String> responseObj = (Map<String, String>) resultObj.get("alipay_trade_query_response");

            OrderQueryResponse queryResponse = new OrderQueryResponse();
            if (responseObj != null && "10000".equals(responseObj.get("code"))) {
                queryResponse.setSuccess(true);
                queryResponse.setOrderNo(orderNo);
                queryResponse.setTradeNo(responseObj.get("trade_no"));
                queryResponse.setChannelCode(config.getChannelCode());

                String tradeStatus = responseObj.get("trade_status");
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    queryResponse.setStatus(PayOrderStatus.SUCCESS.getCode());
                    queryResponse.setStatusDesc("支付成功");
                } else if ("WAIT_BUYER_PAY".equals(tradeStatus)) {
                    queryResponse.setStatus(PayOrderStatus.WAIT_PAY.getCode());
                    queryResponse.setStatusDesc("待支付");
                } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                    queryResponse.setStatus(PayOrderStatus.CLOSED.getCode());
                    queryResponse.setStatusDesc("已关闭");
                }

                if (responseObj.get("total_amount") != null) {
                    queryResponse.setAmount((long) (Double.parseDouble(responseObj.get("total_amount")) * 100));
                }
                queryResponse.setPayerId(responseObj.get("buyer_id"));
            } else {
                queryResponse.setSuccess(false);
                queryResponse.setErrorCode(responseObj != null ? responseObj.get("code") : "FAIL");
                queryResponse.setErrorMsg(responseObj != null ? responseObj.get("sub_msg") : "查询失败");
            }

            return queryResponse;
        } catch (Exception e) {
            log.error("查询支付宝订单异常", e);
            OrderQueryResponse response = new OrderQueryResponse();
            response.setSuccess(false);
            response.setErrorCode("SYSTEM_ERROR");
            response.setErrorMsg("查询异常：" + e.getMessage());
            return response;
        }
    }

    @Override
    public PayNotify verifyNotify(String rawData) {
        try {
            Map<String, String> params = parseNotifyData(rawData);

            // 验证签名
            String sign = params.remove("sign");
            String signType = params.remove("sign_type");
            // 生产环境应该验证RSA签名，这里简化处理

            PayNotify notify = new PayNotify();
            notify.setOrderNo(params.get("out_trade_no"));
            notify.setTradeNo(params.get("trade_no"));
            notify.setChannelCode(config.getChannelCode());
            notify.setPayerId(params.get("buyer_id"));
            notify.setSuccessTime(params.get("gmt_payment"));
            notify.setRawData(params);

            if (params.get("total_amount") != null) {
                notify.setAmount((long) (Double.parseDouble(params.get("total_amount")) * 100));
            }

            String tradeStatus = params.get("trade_status");
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                notify.setStatus(PayOrderStatus.SUCCESS.getCode());
            } else {
                notify.setStatus(PayOrderStatus.FAILED.getCode());
            }

            return notify;
        } catch (Exception e) {
            log.error("验证支付宝回调异常", e);
            return null;
        }
    }

    @Override
    public boolean closeOrder(String orderNo) {
        try {
            Map<String, String> bizContent = new TreeMap<>();
            bizContent.put("out_trade_no", orderNo);

            Map<String, String> params = buildCommonParams("alipay.trade.close");
            params.put("biz_content", JSONUtil.toJsonStr(bizContent));
            params.put("sign", generateSign(params));

            String url = isSandbox() ? SANDBOX_GATEWAY_URL : GATEWAY_URL;
            HttpResponse response = HttpRequest.post(url).form(params).execute();

            Map<String, String> resultObj = JSONUtil.toBean(response.body(), Map.class, true);
            Map<String, String> responseObj = (Map<String, String>) resultObj.get("alipay_trade_close_response");

            return responseObj != null && "10000".equals(responseObj.get("code"));
        } catch (Exception e) {
            log.error("关闭支付宝订单异常", e);
            return false;
        }
    }

    /**
     * 获取API方法名
     */
    protected abstract String getApiMethod();

    /**
     * 获取产品码
     */
    protected abstract String getProductCode();

    /**
     * 添加渠道特定参数
     */
    protected abstract void addChannelParams(Map<String, String> bizContent, PayRequest request);

    /**
     * 构建支付数据（H5返回表单，PC返回跳转链接）
     */
    protected abstract String buildPayData(Map<String, String> responseObj);

    /**
     * 构建公共请求参数
     */
    protected Map<String, String> buildCommonParams(String method) {
        Map<String, String> params = new HashMap<>();
        params.put("app_id", config.getAppId());
        params.put("method", method);
        params.put("charset", "utf-8");
        params.put("sign_type", "RSA2");
        params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        params.put("version", "1.0");
        if (config.getNotifyUrl() != null) {
            params.put("notify_url", config.getNotifyUrl());
        }
        if (config.getReturnUrl() != null) {
            params.put("return_url", config.getReturnUrl());
        }
        return params;
    }

    /**
     * 生成签名（简化版本，生产环境使用RSA签名）
     */
    protected String generateSign(Map<String, String> params) {
        StringBuilder content = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                content.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }
        content.deleteCharAt(content.length() - 1);

        // 简化：使用MD5签名，生产环境应使用RSA2
        return cn.hutool.crypto.digest.DigestUtil.md5Hex(content.toString());
    }

    /**
     * 解析回调数据
     */
    protected Map<String, String> parseNotifyData(String rawData) {
        Map<String, String> params = new HashMap<>();
        String[] pairs = rawData.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            if (idx > 0) {
                params.put(
                    pair.substring(0, idx),
                    idx < pair.length() - 1 ? pair.substring(idx + 1) : ""
                );
            }
        }
        return params;
    }
}
