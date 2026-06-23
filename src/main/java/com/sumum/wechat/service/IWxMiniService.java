package com.sumum.wechat.service;

import com.sumum.wechat.domain.WxUser;
import com.sumum.wechat.model.QrcodeRequest;
import com.sumum.wechat.model.SubscribeMessageRequest;
import com.sumum.wechat.model.WxLoginRequest;
import com.sumum.wechat.model.WxLoginResponse;

import java.util.Map;

/**
 * 微信小程序服务接口
 *
 * @author sumum
 */
public interface IWxMiniService {

    /**
     * 微信登录
     *
     * @param request 登录请求
     * @return 登录响应
     */
    WxLoginResponse login(WxLoginRequest request);

    /**
     * 获取用户手机号
     *
     * @param code 手机号获取code
     * @return 手机号
     */
    String getPhoneNumber(String code);

    /**
     * 发送订阅消息
     *
     * @param request 订阅消息请求
     * @return 是否成功
     */
    boolean sendSubscribeMessage(SubscribeMessageRequest request);

    /**
     * 生成小程序码
     *
     * @param request 小程序码请求
     * @return 小程序码图片URL
     */
    String generateQrcode(QrcodeRequest request);

    /**
     * 根据openid获取微信用户
     *
     * @param openid 用户openid
     * @return 微信用户
     */
    WxUser getWxUserByOpenid(String openid);

    /**
     * 解密用户信息
     *
     * @param encryptedData 加密数据
     * @param iv            加密向量
     * @param sessionKey    会话密钥
     * @return 用户信息Map
     */
    Map<String, Object> decryptUserInfo(String encryptedData, String iv, String sessionKey);
}
