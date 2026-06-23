# XXL-JOB定时任务模块

## 概述

XXL-JOB是一个分布式任务调度平台，本项目集成了XXL-JOB的执行器，支持定时任务的调度和执行。

## 功能清单

| 功能 | 说明 |
|------|------|
| 任务调度 | 支持CRON表达式、固定频率等多种调度策略 |
| 分片广播 | 支持任务分片执行，适用于大数据量场景 |
| 任务回调 | 任务执行结果自动回调到调度中心 |
| 故障转移 | 执行器故障时自动转移到其他执行器 |
| 日志查询 | 支持查看任务执行日志 |

## 配置说明

### application.yml配置

```yaml
xxl:
  job:
    admin:
      addresses: http://127.0.0.1:8080/xxl-job-admin  # 调度中心地址
    executor:
      appname: sumum-admin-executor                    # 执行器AppName
      ip:                                               # 执行器IP（默认自动获取）
      port: 9999                                        # 执行器端口
      logpath: /data/applogs/xxl-job/jobhandler          # 日志路径
      logretentiondays: 30                              # 日志保留天数
    accessToken: default_token                          # 令牌
```

### 配置类

```java
@Configuration
public class XxlJobConfig {
    
    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;
    
    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(adminAddresses);
        executor.setAppname(appname);
        // ... 其他配置
        return executor;
    }
}
```

## 任务处理器示例

### 简单任务

```java
@Component
public class SampleXxlJobHandler {
    
    @XxlJob("sampleJobHandler")
    public void sampleJobHandler() throws Exception {
        // 业务逻辑
        XxlJobHelper.log("任务执行成功");
    }
}
```

### 分片任务

```java
@XxlJob("shardingJobHandler")
public void shardingJobHandler() throws Exception {
    int shardIndex = XxlJobHelper.getShardIndex();
    int shardTotal = XxlJobHelper.getShardTotal();
    
    // 根据分片参数处理数据
    for (int i = 0; i < shardTotal; i++) {
        if (i == shardIndex) {
            // 处理当前分片的数据
        }
    }
}
```

### 命令任务

```java
@XxlJob("commandJobHandler")
public void commandJobHandler() throws Exception {
    String command = XxlJobHelper.getJobParam();
    
    int exitValue = Runtime.getRuntime().exec(command).waitFor();
    if (exitValue == 0) {
        XxlJobHelper.log("命令执行成功");
    } else {
        XxlJobHelper.handleFail("命令执行失败");
    }
}
```

## 预置任务处理器

| Handler名称 | 说明 |
|-------------|------|
| sampleJobHandler | 示例任务 |
| shardingJobHandler | 分片广播任务 |
| commandJobHandler | 命令任务 |
| cleanOperLogJobHandler | 清空操作日志 |
| cleanLoginLogJobHandler | 清空登录日志 |

## 调度中心配置

### 1. 新增执行器

- AppName: `sumum-admin-executor`
- 名称: Sumum管理系统执行器
- 注册方式: 自动注册

### 2. 新增任务

- 任务描述: 示例任务
- 路由策略: 轮询
- Cron: `0 0/5 * * * ?` (每5分钟执行一次)
- JobHandler: `sampleJobHandler`
- 运行模式: BEAN

### 3. 启动任务

在XXL-JOB Admin管理界面点击"启动"按钮

## 依赖配置

```xml
<dependency>
    <groupId>com.xuxueli</groupId>
    <artifactId>xxl-job-core</artifactId>
    <version>2.4.0</version>
</dependency>
```

## 部署说明

### 1. 部署XXL-JOB Admin

下载XXL-JOB发布包，部署`xxl-job-admin`模块，配置数据库连接。

### 2. 初始化数据库

执行XXL-JOB提供的SQL脚本创建相关表。

### 3. 启动应用

配置好`xxl.job.admin.addresses`后启动应用，执行器会自动注册到调度中心。

## 文件结构

```
src/main/java/com/sumum/
├── framework/config/
│   └── XxlJobConfig.java        # XXL-JOB配置类
└── job/handler/
    ├── SampleXxlJobHandler.java  # 示例任务
    └── SysCleanJobHandler.java   # 系统清理任务
```

## 常见问题

### 1. 执行器注册失败

检查`xxl.job.admin.addresses`配置是否正确，调度中心是否启动。

### 2. 任务不执行

- 检查任务是否启动
- 检查CRON表达式是否正确
- 检查执行器是否在线

### 3. 日志查看

在XXL-JOB Admin管理界面查看任务执行日志。
