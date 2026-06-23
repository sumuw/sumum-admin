# OSS文件存储模块

## 概述

OSS文件存储模块提供统一的文件上传、下载、删除等功能，支持阿里云OSS、腾讯云COS、MinIO等多种存储服务，具有可配置、可扩展的特点。

## 功能清单

| 功能 | 说明 |
|------|------|
| 文件上传 | 支持单文件、多文件上传 |
| 文件删除 | 删除已上传的文件 |
| 文件查询 | 查询文件列表 |
| 预签名URL | 生成临时访问链接 |
| 配置管理 | 支持数据库和配置文件两种配置方式 |
| 上传记录 | 记录所有文件上传信息 |

## 架构设计

```
oss/
├── core/                          # 核心客户端
│   └── AliyunOssClient.java       # 阿里云OSS客户端
├── domain/                        # 实体类
│   ├── SysOssConfig.java          # OSS配置表
│   └── SysOss.java                # 文件记录表
├── mapper/                        # Mapper
│   ├── SysOssConfigMapper.java
│   └── SysOssMapper.java
├── model/                         # 模型
│   ├── OssConfig.java             # 配置模型
│   └── OssResult.java             # 上传结果
└── service/                       # 服务层
    ├── ISysOssService.java
    └── impl/SysOssServiceImpl.java
```

## 数据库表结构

### OSS配置表 (sys_oss_config)

| 字段 | 类型 | 说明 |
|------|------|------|
| oss_id | bigint | 主键ID |
| config_key | varchar(64) | 配置key（唯一） |
| access_key_id | varchar(255) | AccessKey |
| access_key_secret | varchar(255) | AccessKey Secret |
| bucket_name | varchar(255) | 桶名称 |
| prefix | varchar(255) | 文件前缀 |
| endpoint | varchar(255) | 访问端点 |
| domain | varchar(255) | 自定义域名 |
| is_https | char(1) | 是否HTTPS |
| access_policy | char(1) | 存储桶权限 |
| config_mode | varchar(16) | 配置模式（DB/FILE） |
| status | char(1) | 是否默认 |

### 文件记录表 (sys_oss)

| 字段 | 类型 | 说明 |
|------|------|------|
| oss_id | bigint | 主键ID |
| file_name | varchar(255) | 文件名 |
| original_name | varchar(255) | 原始文件名 |
| file_suffix | varchar(10) | 文件后缀 |
| file_size | bigint | 文件大小（字节） |
| file_url | varchar(500) | 文件URL |
| bucket_name | varchar(255) | 桶名称 |
| storage_type | varchar(32) | 存储类型 |

## 配置说明

### 方式一：配置文件（application.yml）

```yaml
oss:
  enabled: true
  type: aliyun
  endpoint: oss-cn-hangzhou.aliyuncs.com
  accessKeyId: your_access_key_id
  accessKeySecret: your_access_key_secret
  bucketName: your_bucket_name
  prefix: uploads
  domain:                        # 可选，自定义域名
  https: false
```

### 方式二：数据库配置

```sql
INSERT INTO sys_oss_config (config_key, access_key_id, access_key_secret, bucket_name, endpoint, config_mode, status)
VALUES ('aliyun', 'your_key', 'your_secret', 'your_bucket', 'oss-cn-hangzhou.aliyuncs.com', 'DB', '0');
```

### 配置优先级

1. 数据库配置（config_mode='DB'）优先
2. 配置文件配置作为兜底

## API接口

### 上传文件

```http
POST /system/oss/upload
Content-Type: multipart/form-data

file: [文件]
```

指定配置上传：
```http
POST /system/oss/upload/{configKey}
Content-Type: multipart/form-data

file: [文件]
```

响应：
```json
{
  "code": 200,
  "data": {
    "success": true,
    "fileName": "uploads/2024/01/01/abc123.jpg",
    "originalName": "photo.jpg",
    "fileUrl": "https://bucket.oss-cn-hangzhou.aliyuncs.com/uploads/2024/01/01/abc123.jpg",
    "bucketName": "your-bucket",
    "storageType": "aliyun"
  }
}
```

### 获取文件列表

```http
GET /system/oss/list?pageNum=1&pageSize=10
```

### 删除文件

```http
DELETE /system/oss/{ossIds}
```

### 获取预签名URL

```http
GET /system/oss/presigned/{ossId}?expireTime=3600
```

### 配置管理

```http
GET    /system/oss/config/list      # 配置列表
GET    /system/oss/config/{ossId}   # 配置详情
POST   /system/oss/config           # 新增配置
PUT    /system/oss/config           # 修改配置
DELETE /system/oss/config/{ossIds}  # 删除配置
GET    /system/oss/config/current   # 当前配置
```

## 业务代码调用

### 最简调用（1行代码）

```java
@Autowired
private ISysOssService ossService;

// 上传文件
OssResult result = ossService.upload(file);

if (result.isSuccess()) {
    String fileUrl = result.getFileUrl();
    // 保存fileUrl到业务表
}
```

### 指定配置上传

```java
// 使用指定的OSS配置
OssResult result = ossService.upload("aliyun", file);
```

### 输入流上传

```java
InputStream inputStream = new FileInputStream("path/to/file.jpg");
OssResult result = ossService.upload("aliyun", inputStream, "file.jpg");
```

### 删除文件

```java
// 按记录ID删除
ossService.delete(ossId);

// 批量删除
ossService.deleteBatch(Arrays.asList(1L, 2L, 3L));
```

### 获取临时访问URL

```java
// 获取1小时有效的预签名URL
String url = ossService.getPresignedUrl(ossId, 3600);
```

### 查询配置

```java
// 获取默认配置
OssConfig config = ossService.getDefaultOssConfig();

// 获取指定配置
OssConfig config = ossService.getOssConfig("aliyun");
```

## 支持的存储类型

| 类型 | 说明 | 状态 |
|------|------|------|
| aliyun | 阿里云OSS | ✅ 已实现 |
| qcloud | 腾讯云COS | 🔲 待实现 |
| minio | MinIO | 🔲 待实现 |
| local | 本地存储 | 🔲 待实现 |

## 扩展新存储类型

### 1. 创建客户端类

```java
public class QCloudCosClient {
    
    private OssConfig config;
    
    public QCloudCosClient(OssConfig config) {
        this.config = config;
        init();
    }
    
    private void init() {
        // 初始化腾讯云COS客户端
    }
    
    public OssResult upload(InputStream inputStream, String fileName) {
        // 实现上传逻辑
    }
    
    // ... 其他方法
}
```

### 2. 修改服务实现

在`SysOssServiceImpl`中添加对新存储类型的支持：

```java
private Object getClient(OssConfig config) {
    switch (config.getConfigKey()) {
        case "aliyun":
            return new AliyunOssClient(config);
        case "qcloud":
            return new QCloudCosClient(config);
        default:
            return new AliyunOssClient(config);
    }
}
```

## 文件命名规则

文件名生成规则：`{prefix}/{yyyy/MM/dd}/{uuid}.{extension}`

示例：`uploads/2024/01/01/abc123def456.jpg`

## 文件结构

```
src/main/java/com/sumum/
├── oss/
│   ├── core/
│   │   └── AliyunOssClient.java
│   ├── domain/
│   │   ├── SysOssConfig.java
│   │   └── SysOss.java
│   ├── mapper/
│   │   ├── SysOssConfigMapper.java
│   │   └── SysOssMapper.java
│   ├── model/
│   │   ├── OssConfig.java
│   │   └── OssResult.java
│   └── service/
│       ├── ISysOssService.java
│       └── impl/SysOssServiceImpl.java
└── web/controller/
    └── SysOssController.java
```

## 注意事项

1. **文件大小限制**：默认限制100MB，可根据需求调整
2. **文件类型限制**：建议在业务层限制允许上传的文件类型
3. **访问权限**：注意设置正确的Bucket权限
4. **跨域配置**：如需前端直传，需配置CORS
5. **防盗链**：配置Referer防盗链，防止资源被盗用
6. **CDN加速**：建议配置CDN加速访问

## 依赖配置

```xml
<dependency>
    <groupId>com.aliyun.oss</groupId>
    <artifactId>aliyun-sdk-oss</artifactId>
    <version>3.17.4</version>
</dependency>
```
