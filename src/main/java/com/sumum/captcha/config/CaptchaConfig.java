package com.sumum.captcha.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 验证码配置
 *
 * @author sumum
 */
@Data
@Component
@ConfigurationProperties(prefix = "captcha")
public class CaptchaConfig {

    /** 是否开启验证码 */
    private boolean enabled = true;

    /** 图形验证码配置 */
    private Image image = new Image();

    /** 短信验证码配置 */
    private Sms sms = new Sms();

    @Data
    public static class Image {
        /** 是否开启图形验证码 */
        private boolean enabled = true;

        /** 验证码类型（math计算, char字符） */
        private String type = "math";

        /** 验证码长度 */
        private int length = 4;

        /** 验证码宽度 */
        private int width = 111;

        /** 验证码高度 */
        private int height = 36;

        /** 验证码过期时间（秒） */
        private int expireSeconds = 120;
    }

    @Data
    public static class Sms {
        /** 是否开启短信验证码 */
        private boolean enabled = true;

        /** 验证码长度 */
        private int length = 6;

        /** 验证码过期时间（秒） */
        private int expireSeconds = 300;

        /** 每日最大发送次数 */
        private int dailyMaxCount = 10;

        /** 发送间隔（秒） */
        private int intervalSeconds = 60;

        /** 短信平台（aliyun） */
        private String platform = "aliyun";

        /** 阿里云短信配置 */
        private Aliyun aliyun = new Aliyun();
    }

    @Data
    public static class Aliyun {
        /** AccessKey ID */
        private String accessKeyId;

        /** AccessKey Secret */
        private String accessKeySecret;

        /** 短信签名 */
        private String signName;

        /** 验证码模板CODE */
        private String templateCode;

        /** 短信API域名 */
        private String endpoint = "dysmsapi.aliyuncs.com";
    }
}
