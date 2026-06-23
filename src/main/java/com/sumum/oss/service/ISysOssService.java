package com.sumum.oss.service;

import com.sumum.oss.model.OssConfig;
import com.sumum.oss.model.OssResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

/**
 * OSS服务接口
 *
 * @author sumum
 */
public interface ISysOssService {

    /**
     * 上传文件（最简调用）
     *
     * @param file 文件
     * @return 上传结果
     */
    OssResult upload(MultipartFile file);

    /**
     * 上传文件（指定配置key）
     *
     * @param configKey 配置key
     * @param file      文件
     * @return 上传结果
     */
    OssResult upload(String configKey, MultipartFile file);

    /**
     * 上传文件（输入流）
     *
     * @param configKey 配置key
     * @param inputStream 输入流
     * @param fileName 文件名
     * @return 上传结果
     */
    OssResult upload(String configKey, InputStream inputStream, String fileName);

    /**
     * 删除文件
     *
     * @param ossId 文件记录ID
     * @return 是否成功
     */
    boolean delete(Long ossId);

    /**
     * 批量删除
     *
     * @param ossIds 文件记录ID数组
     * @return 是否成功
     */
    boolean deleteBatch(List<Long> ossIds);

    /**
     * 获取预签名URL
     *
     * @param ossId 文件记录ID
     * @param expireTime 过期时间（秒）
     * @return 预签名URL
     */
    String getPresignedUrl(Long ossId, long expireTime);

    /**
     * 获取OSS配置
     *
     * @param configKey 配置key
     * @return OSS配置
     */
    OssConfig getOssConfig(String configKey);

    /**
     * 获取默认OSS配置
     *
     * @return OSS配置
     */
    OssConfig getDefaultOssConfig();

    /**
     * 刷新配置缓存
     */
    void refreshConfigCache();
}
