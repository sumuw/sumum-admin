package com.sumum.oss.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.sumum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文件上传记录表
 *
 * @author sumum
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_oss")
public class SysOss extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long ossId;

    /** 文件名 */
    private String fileName;

    /** 原名 */
    private String originalName;

    /** 文件后缀名 */
    private String fileSuffix;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文件路径/URL */
    private String fileUrl;

    /** 桶名称 */
    private String bucketName;

    /** 存储类型 */
    private String storageType;

    /** 服务名称 */
    private String serviceName;
}
