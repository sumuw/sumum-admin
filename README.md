# Sumum管理系统（Spring Boot版）

基于Spring Boot + Spring Security + MyBatis-Plus + MySQL + Redis的后台管理系统。

## 技术栈

- **后端框架**: Spring Boot 2.7.18
- **安全框架**: Spring Security
- **ORM框架**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **工具库**: Hutool、Lombok

## 功能特性

- ✅ 用户管理（CRUD、重置密码）
- ✅ 角色管理（CRUD、菜单权限分配）
- ✅ 菜单管理（CRUD、树形结构）
- ✅ JWT登录认证
- ✅ 权限控制（基于注解）
- ✅ 分页查询

## 项目结构

```
sumum-admin/
├── sql/                           # 数据库脚本
│   └── sumum.sql                  # DDL + 初始化数据
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/sumum/
│   │   │       ├── SumumApplication.java    # 启动类
│   │   │       ├── common/                  # 通用模块
│   │   │       │   └── core/domain/         # 实体基类、返回结果
│   │   │       ├── framework/               # 框架模块
│   │   │       │   ├── config/              # 配置类
│   │   │       │   ├── security/            # 安全配置、JWT
│   │   │       │   └── web/service/         # 权限服务
│   │   │       ├── system/                  # 系统模块
│   │   │       │   ├── domain/              # 实体类
│   │   │       │   ├── mapper/              # MyBatis接口
│   │   │       │   └── service/             # 业务接口及实现
│   │   │       └── web/controller/          # 控制器
│   │   └── resources/
│   │       ├── application.yml              # 配置文件
│   │       └── mapper/sys/                  # MyBatis XML
│   └── test/
└── pom.xml
```

## 快速开始

### 1. 环境准备

- JDK 11+
- MySQL 8.0+
- Redis
- Maven 3.6+

### 2. 数据库配置

```sql
-- 执行数据库脚本
source sql/sumum.sql
```

### 3. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库和Redis连接信息：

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

### 4. 启动项目

```bash
mvn spring-boot:run
```

### 5. 测试接口

**登录获取Token:**
```bash
POST http://localhost:8080/api/login
Content-Type: application/json

{
  "userName": "admin",
  "password": "admin123"
}
```

**获取用户信息:**
```bash
GET http://localhost:8080/api/getInfo
Authorization: Bearer {token}
```

**获取菜单列表:**
```bash
GET http://localhost:8080/system/menu/list
Authorization: Bearer {token}
```

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin  | admin123 | 超级管理员 |
| ry     | admin123 | 普通角色 |

## API接口

### 认证接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/login | POST | 登录获取Token |
| /api/getInfo | GET | 获取当前用户信息 |
| /api/getRouters | GET | 获取路由菜单 |

### 用户管理

| 接口 | 方法 | 权限 | 说明 |
|------|------|------|------|
| /system/user/list | GET | system:user:list | 用户列表 |
| /system/user/{id} | GET | system:user:query | 用户详情 |
| /system/user | POST | system:user:add | 新增用户 |
| /system/user | PUT | system:user:edit | 修改用户 |
| /system/user/{ids} | DELETE | system:user:remove | 删除用户 |
| /system/user/resetPwd | PUT | system:user:resetPwd | 重置密码 |

### 角色管理

| 接口 | 方法 | 权限 | 说明 |
|------|------|------|------|
| /system/role/list | GET | system:role:list | 角色列表 |
| /system/role/{id} | GET | system:role:query | 角色详情 |
| /system/role | POST | system:role:add | 新增角色 |
| /system/role | PUT | system:role:edit | 修改角色 |
| /system/role/{ids} | DELETE | system:role:remove | 删除角色 |

### 菜单管理

| 接口 | 方法 | 权限 | 说明 |
|------|------|------|------|
| /system/menu/list | GET | system:menu:list | 菜单列表 |
| /system/menu/treeselect | GET | system:menu:list | 菜单树 |
| /system/menu/{id} | GET | system:menu:query | 菜单详情 |
| /system/menu | POST | system:menu:add | 新增菜单 |
| /system/menu | PUT | system:menu:edit | 修改菜单 |
| /system/menu/{id} | DELETE | system:menu:remove | 删除菜单 |
