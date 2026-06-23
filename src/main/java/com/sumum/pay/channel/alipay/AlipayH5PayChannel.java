package com.sumum.pay.channel.alipay;

import com.sumum.pay.model.PayRequest;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 支付宝H5支付
 *
 * @author sumum
 */
@Component("alipayPayChannel")
public class AlipayH5PayChannel extends AbstractAlipayPayChannel {

    @Override
    public String getChannelCode() {
        return "ALIPAY_H5";
    }

    @Override
    protected String getApiMethod() {
        return "wap.pay";
    }

    @Override
    protected String getProductCode() {
        return "QUICK_WAP_WAY";
    }

    @Override
    protected void addChannelParams(Map<String, String> bizContent, PayRequest request) {
        // H5支付特有参数
        if (request.getReturnUrl() != null) {
            // 同步返回地址会在公共参数中设置
        }
    }

    @Override
    protected String buildPayData(Map<String, String> responseObj) {
        // H5支付返回自动提交表单
        String gateway = isSandbox() ?
            "https://openapi-sandbox.dl.alipaydev.com/gateway.do" :
            "https://openapi.alipay.com/gateway.do";

        StringBuilder form = new StringBuilder();
        form.append("<form id=\"alipaysubmit\" name=\"alipaysubmit\" action=\"")
            .append(gateway)
            .append("\" method=\"POST\">");

        // 构建表单参数
        Map<String, String> params = buildCommonParams(getApiMethod());
        params.put("biz_content", responseObj.get("biz_content"));
        params.put("sign", generateSign(params));

        for (Map.Entry<String, String> entry : params.entrySet()) {
            form.append("<input type=\"hidden\" name=\"")
                .append(entry.getKey())
                .append("\" value=\"")
                .append(entry.getValue())
                .append("\">");
        }

        form.append("</form>");
        form.append("<script>document.forms['alipaysubmit'].submit();</script>");

        return form.toString();
    }
}
