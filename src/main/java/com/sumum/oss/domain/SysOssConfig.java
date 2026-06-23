package com.sumum.oss.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sumum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * OSS配置表
 *
 * @author sumum
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_oss_config")
public class SysOssConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long ossId;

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

    /** 是否https（Y是 N否） */
    private String isHttps;

    /** 域 */
    private String region;

    /** 存储桶权限（0private 1public 2custom） */
    private String accessPolicy;

    /** 是否默认（0是 1否） */
    private String status;

    /** 配置模式（DB数据库/FILE配置文件） */
    private String configMode;

    /** 备注 */
    private String remark;
}
