# Sumum管理系统 - 功能模块文档

## 文档目录

| 序号 | 模块 | 文档 | 说明 |
|------|------|------|------|
| 1 | 系统管理 | [01-系统管理模块.md](01-系统管理模块.md) | 用户、角色、菜单管理 |
| 2 | 日志管理 | [02-日志管理模块.md](02-日志管理模块.md) | 操作日志、登录日志 |
| 3 | 字典管理 | [03-字典管理模块.md](03-字典管理模块.md) | 字典类型、字典数据 |
| 4 | 系统监控 | [04-系统监控模块.md](04-系统监控模块.md) | 服务器监控、在线用户 |
| 5 | 定时任务 | [05-XXL-JOB定时任务模块.md](05-XXL-JOB定时任务模块.md) | XXL-JOB集成 |
| 6 | 支付模块 | [06-支付模块.md](06-支付模块.md) | 微信、支付宝支付 |
| 7 | 文件存储 | [07-OSS文件存储模块.md](07-OSS文件存储模块.md) | 阿里云OSS |

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 基础框架 |
| Spring Security | - | 安全框架 |
| MyBatis-Plus | 3.5.5 | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| Redis | - | 缓存 |
| XXL-JOB | 2.4.0 | 分布式任务调度 |
| 阿里云OSS SDK | 3.17.4 | 对象存储 |
| Hutool | 5.8.25 | 工具库 |
| Lombok | - | 代码简化 |

## 快速开始

### 1. 数据库初始化

```bash
# 按顺序执行SQL脚本
mysql -u root -p sumum < sql/sumum.sql
mysql -u root -p sumum < sql/sumum_log_dict.sql
mysql -u root -p sumum < sql/sumum_pay.sql
mysql -u root -p sumum < sql/sumum_oss.sql
```

### 2. 配置修改

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sumum?...
    username: root
    password: your_password
  redis:
    host: localhost
    port: 6379
```

### 3. 启动应用

```bash
mvn spring-boot:run
```

### 4. 访问系统

- 默认账号：admin / admin123
- 接口地址：http://localhost:8080

## 项目结构

```
sumum-admin/
├── sql/                           # 数据库脚本
│   ├── sumum.sql                  # 主表
│   ├── sumum_log_dict.sql         # 日志、字典表
│   ├── sumum_pay.sql              # 支付表
│   └── sumum_oss.sql              # OSS表
├── docs/                          # 功能文档
├── src/main/java/com/sumum/
│   ├── common/                    # 公共模块
│   │   ├── core/domain/           # 基础实体
│   │   └── utils/                 # 工具类
│   ├── framework/                 # 框架模块
│   │   ├── config/                # 配置类
│   │   ├── security/              # 安全模块
│   │   └── web/service/           # 权限服务
│   ├── system/                    # 系统模块
│   │   ├── domain/                # 实体类
│   │   ├── mapper/                # Mapper
│   │   └── service/               # 服务层
│   ├── pay/                       # 支付模块
│   ├── oss/                       # OSS模块
│   ├── job/                       # 定时任务
│   └── web/controller/            # 控制器
└── src/main/resources/
    ├── application.yml            # 配置文件
    └── mapper/                    # MyBatis XML
```

## 模块依赖关系

```
┌─────────────────────────────────────────────────────────────┐
│                      Web Controller                         │
├─────────────────────────────────────────────────────────────┤
│   System    │   Pay    │   OSS   │   Job   │   Monitor     │
├─────────────────────────────────────────────────────────────┤
│                      Service Layer                          │
├─────────────────────────────────────────────────────────────┤
│                      Mapper Layer                           │
├─────────────────────────────────────────────────────────────┤
│   MySQL     │   Redis   │   XXL-JOB   │   Aliyun OSS      │
└─────────────────────────────────────────────────────────────┘
```

## 配置方式说明

本系统支持两种配置方式：

### 1. 配置文件方式

在 `application.yml` 中配置，适合单机部署、开发环境。

### 2. 数据库配置方式

在数据库表中配置，适合多实例部署、动态配置场景。

### 配置优先级

数据库配置 > 配置文件配置

## 常见问题

### 1. 如何新增支付渠道？

参考 [06-支付模块.md](06-支付模块.md) 中的"扩展新支付渠道"章节。

### 2. 如何新增OSS存储类型？

参考 [07-OSS文件存储模块.md](07-OSS文件存储模块.md) 中的"扩展新存储类型"章节。

### 3. 如何自定义定时任务？

参考 [05-XXL-JOB定时任务模块.md](05-XXL-JOB定时任务模块.md) 中的"任务处理器示例"章节。

## 更新日志

### v1.0.0 (2024-01-01)

- 初始版本
- 系统管理（用户、角色、菜单）
- 日志管理（操作日志、登录日志）
- 字典管理
- 系统监控
- XXL-JOB定时任务
- 支付模块（微信、支付宝）
- OSS文件存储
