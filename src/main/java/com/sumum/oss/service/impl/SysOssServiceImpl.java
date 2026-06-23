package com.sumum.oss.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sumum.oss.core.AliyunOssClient;
import com.sumum.oss.domain.SysOss;
import com.sumum.oss.domain.SysOssConfig;
import com.sumum.oss.mapper.SysOssConfigMapper;
import com.sumum.oss.mapper.SysOssMapper;
import com.sumum.oss.model.OssConfig;
import com.sumum.oss.model.OssResult;
import com.sumum.oss.service.ISysOssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * OSS服务实现
 * 支持数据库配置和配置文件配置两种模式
 *
 * @author sumum
 */
@Slf4j
@Service
public class SysOssServiceImpl extends ServiceImpl<SysOssMapper, SysOss> implements ISysOssService {

    @Autowired
    private SysOssConfigMapper ossConfigMapper;

    @Autowired
    private SysOssMapper ossMapper;

    /** 配置缓存 */
    private final ConcurrentHashMap<String, OssConfig> configCache = new ConcurrentHashMap<>();

    /** 客户端缓存 */
    private final ConcurrentHashMap<String, AliyunOssClient> clientCache = new ConcurrentHashMap<>();

    // ========== 配置文件方式配置 ==========
    @Value("${oss.enabled:false}")
    private boolean ossEnabled;

    @Value("${oss.type:aliyun}")
    private String ossType;

    @Value("${oss.endpoint:oss-cn-hangzhou.aliyuncs.com}")
    private String endpoint;

    @Value("${oss.accessKeyId:****    private String accessKeyId;

    @Value("${oss.accessKeySecret:****    private String accessKeySecret;

    @Value("${oss.bucketName:****    private String bucketName;

    @Value(${oss.prefix:uploads}")
    private String prefix;

    @Value("${oss.domain:}")
    private String domain;

    @Value("${oss.https:false}")
    private boolean https;

    @PostConstruct
    public void init() {
        refreshConfigCache();
    }

    @Override
    public OssResult upload(MultipartFile file) {
        OssConfig config = getDefaultOssConfig();
        if (config == null) {
            return OssResult.fail("OSS配置未找到");
        }
        return doUpload(config, file);
    }

    @Override
    public OssResult upload(String configKey, MultipartFile file) {
        OssConfig config = getOssConfig(configKey);
        if (config == null) {
            return OssResult.fail("OSS配置未找到: " + configKey);
        }
        return doUpload(config, file);
    }

    @Override
    public OssResult upload(String configKey, InputStream inputStream, String fileName) {
        OssConfig config = getOssConfig(configKey);
        if (config == null) {
            return OssResult.fail("OSS配置未找到: " + configKey);
        }

        AliyunOssClient client = getClient(config);
        OssResult result = client.upload(inputStream, fileName);

        if (result.isSuccess()) {
            // 保存上传记录
            saveOssRecord(config, result);
        }

        return result;
    }

    @Override
    public boolean delete(Long ossId) {
        SysOss oss = ossMapper.selectById(ossId);
        if (oss == null) {
            return false;
        }

        // 获取配置
        OssConfig config = getOssConfig(oss.getStorageType());
        if (config == null) {
            config = getDefaultOssConfig();
        }

        if (config != null) {
            AliyunOssClient client = getClient(config);
            // 从URL提取文件名删除
            String objectName = extractObjectName(oss.getFileUrl());
            client.delete(objectName);
        }

        // 删除记录
        return ossMapper.deleteById(ossId) > 0;
    }

    @Override
    public boolean deleteBatch(List<Long> ossIds) {
        for (Long ossId : ossIds) {
            delete(ossId);
        }
        return true;
    }

    @Override
    public String getPresignedUrl(Long ossId, long expireTime) {
        SysOss oss = ossMapper.selectById(ossId);
        if (oss == null) {
            return null;
        }

        OssConfig config = getOssConfig(oss.getStorageType());
        if (config == null) {
            config = getDefaultOssConfig();
        }

        if (config != null) {
            AliyunOssClient client = getClient(config);
            String objectName = extractObjectName(oss.getFileUrl());
            return client.getPresignedUrl(objectName, expireTime);
        }

        return null;
    }

    @Override
    public OssConfig getOssConfig(String configKey) {
        // 从缓存获取
        OssConfig config = configCache.get(configKey);
        if (config != null) {
            return config;
        }

        // 从数据库加载
        config = loadFromDatabase(configKey);
        if (config != null) {
            configCache.put(configKey, config);
            return config;
        }

        // 从配置文件加载
        config = loadFromFile(configKey);
        if (config != null) {
            configCache.put(configKey, config);
            return config;
        }

        return null;
    }

    @Override
    public OssConfig getDefaultOssConfig() {
        // 优先使用配置文件默认配置
        if (ossEnabled && accessKeyId != null && !accessKeyId.isEmpty()) {
            return getOssConfig(ossType);
        }

        // 从数据库获取默认配置
        SysOssConfig entity = ossConfigMapper.selectOne(
            new LambdaQueryWrapper<SysOssConfig>()
                .eq(SysOssConfig::getStatus, "0")
                .last("LIMIT 1")
        );

        if (entity != null) {
            return convertToModel(entity);
        }

        return getOssConfig("aliyun");
    }

    @Override
    public void refreshConfigCache() {
        configCache.clear();
        clientCache.clear();
        log.info("OSS配置缓存已刷新");
    }

    /**
     * 执行上传
     */
    private OssResult doUpload(OssConfig config, MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return OssResult.fail("上传文件不能为空");
            }

            // 文件大小限制（100MB）
            if (file.getSize() > 100 * 1024 * 1024) {
                return OssResult.fail("文件大小不能超过100MB");
            }

            AliyunOssClient client = getClient(config);
            OssResult result = client.upload(file.getInputStream(), file.getOriginalFilename());

            if (result.isSuccess()) {
                result.setFileSize(file.getSize());
                // 保存上传记录
                saveOssRecord(config, result);
            }

            return result;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return OssResult.fail("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 保存上传记录
     */
    private void saveOssRecord(OssConfig config, OssResult result) {
        try {
            SysOss oss = new SysOss();
            oss.setFileName(result.getFileName());
            oss.setOriginalName(result.getOriginalName());
            oss.setFileSuffix(getFileSuffix(result.getOriginalName()));
            oss.setFileSize(result.getFileSize());
            oss.setFileUrl(result.getFileUrl());
            oss.setBucketName(config.getBucketName());
            oss.setStorageType(config.getConfigKey());
            oss.setServiceName(config.getBucketName());
            oss.setCreateTime(LocalDateTime.now());
            ossMapper.insert(oss);
        } catch (Exception e) {
            log.error("保存上传记录失败", e);
        }
    }

    /**
     * 获取OSS客户端
     */
    private AliyunOssClient getClient(OssConfig config) {
        AliyunOssClient client = clientCache.get(config.getConfigKey());
        if (client == null) {
            client = new AliyunOssClient(config);
            clientCache.put(config.getConfigKey(), client);
        }
        return client;
    }

    /**
     * 从数据库加载配置
     */
    private OssConfig loadFromDatabase(String configKey) {
        SysOssConfig entity = ossConfigMapper.selectOne(
            new LambdaQueryWrapper<SysOssConfig>()
                .eq(SysOssConfig::getConfigKey, configKey)
                .eq(SysOssConfig::getConfigMode, "DB")
        );
        return entity != null ? convertToModel(entity) : null;
    }

    /**
     * 从配置文件加载配置
     */
    private OssConfig loadFromFile(String configKey) {
        // 只支持配置文件中定义的类型
        if (!"aliyun".equals(configKey) && !"qcloud".equals(configKey) && !"minio".equals(configKey)) {
            return null;
        }

        if (!ossEnabled || accessKeyId == null || accessKeyId.isEmpty()) {
            return null;
        }

        // 目前只支持阿里云配置文件方式
        if (!"aliyun".equals(configKey)) {
            return null;
        }

        OssConfig config = OssConfig.builder()
            .configKey(configKey)
            .accessKeyId(accessKeyId)
            .accessKeySecret(accessKeySecret)
            .bucketName(bucketName)
            .prefix(prefix)
            .endpoint(endpoint)
            .domain(domain)
            .isHttps(https ? "Y" : "N")
            .accessPolicy("1")
            .build();

        return config;
    }

    /**
     * 实体转换为模型
     */
    private OssConfig convertToModel(SysOssConfig entity) {
        OssConfig config = new OssConfig();
        BeanUtils.copyProperties(entity, config);
        return config;
    }

    /**
     * 获取文件后缀
     */
    private String getFileSuffix(String fileName) {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return "";
    }

    /**
     * 从URL提取对象名
     */
    private String extractObjectName(String fileUrl) {
        if (fileUrl == null) {
            return null;
        }
        try {
            // 移除协议和域名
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
