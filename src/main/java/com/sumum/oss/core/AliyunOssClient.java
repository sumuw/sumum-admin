package com.sumum.oss.core;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.*;
import com.sumum.oss.model.OssConfig;
import com.sumum.oss.model.OssResult;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

/**
 * 阿里云OSS客户端
 *
 * @author sumum
 */
@Slf4j
public class AliyunOssClient {

    private OssConfig config;
    private OSS ossClient;

    public AliyunOssClient(OssConfig config) {
        this.config = config;
        init();
    }

    /**
     * 初始化OSS客户端
     */
    private void init() {
        try {
            ossClient = new OSSClientBuilder().build(
                config.getEndpoint(),
                config.getAccessKeyId(),
                config.getAccessKeySecret()
            );
            log.info("阿里云OSS客户端初始化成功, endpoint: {}, bucket: {}", config.getEndpoint(), config.getBucketName());
        } catch (Exception e) {
            log.error("阿里云OSS客户端初始化失败", e);
            throw new RuntimeException("OSS客户端初始化失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件
     *
     * @param inputStream 文件流
     * @param fileName    文件名
     * @return 上传结果
     */
    public OssResult upload(InputStream inputStream, String fileName) {
        try {
            // 生成唯一的文件名
            String objectName = buildObjectName(fileName);

            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                config.getBucketName(), objectName, inputStream
            );

            // 设置存储类型
            if (config.getAccessPolicy() != null && config.getAccessPolicy().equals("0")) {
                putObjectRequest.setCannedACL(CannedAccessControlList.Private);
            }

            // 上传文件
            ossClient.putObject(putObjectRequest);

            // 构建访问URL
            String fileUrl = buildFileUrl(objectName);

            log.info("文件上传成功, fileName: {}, url: {}", fileName, fileUrl);

            return OssResult.builder()
                .success(true)
                .fileName(objectName)
                .originalName(fileName)
                .fileUrl(fileUrl)
                .bucketName(config.getBucketName())
                .storageType("aliyun")
                .build();
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return OssResult.fail("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件（字节数组）
     *
     * @param data     文件数据
     * @param fileName 文件名
     * @return 上传结果
     */
    public OssResult upload(byte[] data, String fileName) {
        return upload(new ByteArrayInputStream(data), fileName);
    }

    /**
     * 删除文件
     *
     * @param objectName 文件对象名
     * @return 是否成功
     */
    public boolean delete(String objectName) {
        try {
            ossClient.deleteObject(config.getBucketName(), objectName);
            log.info("文件删除成功, objectName: {}", objectName);
            return true;
        } catch (Exception e) {
            log.error("文件删除失败", e);
            return false;
        }
    }

    /**
     * 删除文件（通过URL）
     *
     * @param fileUrl 文件URL
     * @return 是否成功
     */
    public boolean deleteByUrl(String fileUrl) {
        String objectName = getObjectNameFromUrl(fileUrl);
        return delete(objectName);
    }

    /**
     * 获取文件访问URL
     *
     * @param objectName 文件对象名
     * @param expireTime 过期时间（秒）
     * @return 访问URL
     */
    public String getPresignedUrl(String objectName, long expireTime) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + expireTime * 1000);
            URL url = ossClient.generatePresignedUrl(config.getBucketName(), objectName, expiration);
            return url.toString();
        } catch (Exception e) {
            log.error("获取预签名URL失败", e);
            return null;
        }
    }

    /**
     * 检查文件是否存在
     *
     * @param objectName 文件对象名
     * @return 是否存在
     */
    public boolean doesObjectExist(String objectName) {
        try {
            return ossClient.doesObjectExist(config.getBucketName(), objectName);
        } catch (Exception e) {
            log.error("检查文件存在失败", e);
            return false;
        }
    }

    /**
     * 获取文件输入流
     *
     * @param objectName 文件对象名
     * @return 文件输入流
     */
    public InputStream getObject(String objectName) {
        try {
            OSSObject ossObject = ossClient.getObject(config.getBucketName(), objectName);
            return ossObject.getObjectContent();
        } catch (Exception e) {
            log.error("获取文件失败", e);
            return null;
        }
    }

    /**
     * 复制文件
     *
     * @param sourceObjectName 源文件对象名
     * @param targetObjectName 目标文件对象名
     * @return 是否成功
     */
    public boolean copyObject(String sourceObjectName, String targetObjectName) {
        try {
            CopyObjectRequest copyObjectRequest = new CopyObjectRequest(
                config.getBucketName(), sourceObjectName,
                config.getBucketName(), targetObjectName
            );
            ossClient.copyObject(copyObjectRequest);
            return true;
        } catch (Exception e) {
            log.error("复制文件失败", e);
            return false;
        }
    }

    /**
     * 创建存储桶
     *
     * @return 是否成功
     */
    public boolean createBucket() {
        try {
            if (!ossClient.doesBucketExist(config.getBucketName())) {
                ossClient.createBucket(config.getBucketName());
                log.info("存储桶创建成功: {}", config.getBucketName());
            }
            return true;
        } catch (Exception e) {
            log.error("创建存储桶失败", e);
            return false;
        }
    }

    /**
     * 关闭客户端
     */
    public void shutdown() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }

    /**
     * 生成对象名
     */
    private String buildObjectName(String fileName) {
        String prefix = config.getPrefix();
        if (prefix == null || prefix.isEmpty()) {
            prefix = "uploads";
        }

        String extension = "";
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex > 0) {
            extension = fileName.substring(dotIndex);
        }

        String datePath = cn.hutool.core.date.DateUtil.format(new java.util.Date(), "yyyy/MM/dd");
        String uuid = UUID.randomUUID().toString().replace("-", "");

        return prefix + "/" + datePath + "/" + uuid + extension;
    }

    /**
     * 构建访问URL
     */
    private String buildFileUrl(String objectName) {
        String domain = config.getDomain();
        if (domain != null && !domain.isEmpty()) {
            // 使用自定义域名
            String protocol = "Y".equals(config.getIsHttps()) ? "https://" : "http://";
            return protocol + domain + "/" + objectName;
        }

        // 使用默认域名
        String protocol = "Y".equals(config.getIsHttps()) ? "https://" : "http://";
        return protocol + config.getBucketName() + "." + config.getEndpoint() + "/" + objectName;
    }

    /**
     * 从URL中提取对象名
     */
    private String getObjectNameFromUrl(String fileUrl) {
        try {
            // 移除协议和域名部分
            String[] parts = fileUrl.split("/");
            if (parts.length > 3) {
                StringBuilder objectName = new StringBuilder();
                for (int i = 3; i < parts.length; i++) {
                    if (i > 3) {
                        objectName.append("/");
                    }
                    objectName.append(parts[i]);
                }
                return objectName.toString();
            }
        } catch (Exception e) {
            log.error("解析URL失败", e);
        }
        return fileUrl;
    }
}
