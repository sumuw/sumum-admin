package com.sumum.pay.channel.wechat;

import cn.hutool.json.JSONUtil;
import com.sumum.pay.model.PayRequest;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TreeMap;

/**
 * 微信小程序支付
 *
 * @author sumum
 */
@Component("wechatMiniPayChannel")
public class WechatMiniPayChannel extends AbstractWechatPayChannel {

    @Override
    public String getChannelCode() {
        return "WECHAT_MINI";
    }

    @Override
    protected String getTradeType() {
        return "JSAPI";
    }

    @Override
    protected void addChannelParams(TreeMap<String, String> params, PayRequest request) {
        // 小程序支付需要openid
        if (request.getPayerId() != null && !request.getPayerId().isEmpty()) {
            params.put("openid", request.getPayerId());
        }
    }

    @Override
    protected String buildPayData(Map<String, String> resultMap) {
        // 小程序返回支付参数JSON
        String prepayId = resultMap.get("prepay_id");
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = cn.hutool.core.util.IdUtil.fastSimpleUUID();

        TreeMap<String, String> payParams = new TreeMap<>();
        payParams.put("appId", config.getAppId());
        payParams.put("timeStamp", timeStamp);
        payParams.put("nonceStr", nonceStr);
        payParams.put("package", "prepay_id=" + prepayId);
        payParams.put("signType", "MD5");
        payParams.put("paySign", generateSign(payParams));

        return JSONUtil.toJsonStr(payParams);
    }
}
