package com.sumum.oss.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * OSS上传结果
 *
 * @author sumum
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OssResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否成功 */
    private boolean success;

    /** 文件名 */
    private String fileName;

    /** 原始文件名 */
    private String originalName;

    /** 文件URL */
    private String fileUrl;

    /** 桶名称 */
    private String bucketName;

    /** 存储类型 */
    private String storageType;

    /** 文件大小 */
    private Long fileSize;

    /** 错误信息 */
    private String errorMsg;

    /**
     * 成功响应
     */
    public static OssResult success(String fileName, String fileUrl) {
        return OssResult.builder()
            .success(true)
            .fileName(fileName)
            .fileUrl(fileUrl)
            .build();
    }

    /**
     * 失败响应
     */
    public static OssResult fail(String errorMsg) {
        return OssResult.builder()
            .success(false)
            .errorMsg(errorMsg)
            .build();
    }
}
