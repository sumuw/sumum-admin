package com.sumum.oss.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * OSS配置模型
 *
 * @author sumum
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OssConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 配置key */
    private String configKey;

    /** accessKey */
    private String accessKeyId;

    /** 秘钥 */
    private String accessKeySecret;

    /** 桶名称 */
    private String bucketName;

    /** 前缀 */
    private String prefix;

    /** 访问站点 */
    private String endpoint;

    /** 自定义域名 */
    private String domain;

    /** 是否https */
    private String isHttps;

    /** 域 */
    private String region;

    /** 存储桶权限 */
    private String accessPolicy;
}
