package com.sumum.pay.channel.wechat;

import com.sumum.pay.model.PayRequest;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TreeMap;

/**
 * 微信H5支付
 *
 * @author sumum
 */
@Component("wechatPayChannel")
public class WechatH5PayChannel extends AbstractWechatPayChannel {

    @Override
    public String getChannelCode() {
        return "WECHAT_H5";
    }

    @Override
    protected String getTradeType() {
        return "MWEB";
    }

    @Override
    protected void addChannelParams(TreeMap<String, String> params, PayRequest request) {
        // H5支付需要场景信息
        String sceneInfo = "{\"h5_info\": {\"type\": \"Wap\",\"wap_url\": \"https://www.example.com\",\"wap_name\": \"支付\"}}";
        params.put("scene_info", sceneInfo);
    }

    @Override
    protected String buildPayData(Map<String, String> resultMap) {
        // H5支付返回跳转链接
        return resultMap.get("mweb_url");
    }
}
