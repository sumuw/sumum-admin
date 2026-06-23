# Excel导入导出模块

## 概述

Excel导入导出模块基于阿里巴巴EasyExcel封装，提供简单易用的API，支持大数据量导出、字典转换、数据校验等功能。

## 核心特性

| 特性 | 说明 |
|------|------|
| **简单易用** | 注解驱动，几行代码实现导入导出 |
| **高性能** | 基于SAX模式，内存占用低，支持百万级数据 |
| **字典转换** | 自动将字典值转换为字典标签 |
| **数据校验** | 支持导入时数据校验和错误收集 |
| **模板导出** | 支持按模板格式导出 |
| **多Sheet** | 支持多工作表导出 |

## 快速开始

### 1. 创建Excel实体类

```java
@Data
public class UserExcel {
    @ExcelProperty(value = "用户ID", index = 0)
    private Long userId;

    @ExcelProperty(value = "用户名", index = 1)
    private String userName;

    @ExcelProperty(value = "性别", index = 2)
    @ExcelDictConvert(dictType = "sys_user_sex")  // 字典转换
    private String sex;
}
```

### 2. 导出Excel

```java
@GetMapping("/export")
public void export(HttpServletResponse response) {
    List<User> list = userService.list();
    List<UserExcel> excelList = BeanUtil.copyToList(list, UserExcel.class);
    ExcelUtils.export(response, "用户数据", UserExcel.class, excelList);
}
```

### 3. 导入Excel

```java
@PostMapping("/import")
public R importExcel(@RequestParam("file") MultipartFile file) {
    List<UserExcel> list = ExcelUtils.importExcel(file.getInputStream(), UserExcel.class);
    // 保存到数据库
    return R.ok("导入成功");
}
```

## 注解说明

### @ExcelProperty

EasyExcel内置注解，用于定义Excel列。

```java
@ExcelProperty(value = "列名", index = 0)
private String fieldName;
```

| 属性 | 说明 |
|------|------|
| value | 列名 |
| index | 列索引（从0开始） |
| converter | 自定义转换器 |

### @ExcelDictConvert

自定义注解，用于字典值与标签的转换。

```java
@ExcelProperty(value = "性别")
@ExcelDictConvert(dictType = "sys_user_sex")
private String sex;
```

| 属性 | 说明 | 默认值 |
|------|------|--------|
| dictType | 字典类型 | 必填 |
| separator | 多值分隔符 | "," |
| readConvert | 导入时是否转换 | true |

### @ExcelDropdown

自定义注解，用于导入时提供下拉选项。

```java
@ExcelDropdown(value = {"男", "女"})
private String sex;
```

### @ColumnWidth

EasyExcel内置注解，设置列宽。

```java
@ExcelProperty(value = "用户名")
@ColumnWidth(20)
private String userName;
```

## 工具类API

### ExcelUtils

```java
// 导出Excel
ExcelUtils.export(response, fileName, clazz, dataList);

// 导出多Sheet
ExcelUtils.exportMultiSheet(response, fileName, sheetList);

// 导出模板
ExcelUtils.exportTemplate(response, fileName, clazz);

// 导入Excel
List<T> list = ExcelUtils.importExcel(inputStream, clazz);

// 导入Excel（带监听器）
ExcelUtils.importExcel(inputStream, clazz, listener);
```

### ExcelListener

```java
// 创建监听器
ExcelListener<UserExcel> listener = new ExcelListener<>();

// 导入
ExcelUtils.importExcel(inputStream, UserExcel.class, listener);

// 获取结果
List<UserExcel> dataList = listener.getDataList();
List<String> errorList = listener.getErrorList();
boolean hasErrors = listener.hasErrors();
```

## API接口

### 用户管理接口

| 接口 | 方法 | 权限 | 说明 |
|------|------|------|------|
| `/system/user/export` | POST | system:user:export | 导出用户 |
| `/system/user/import` | POST | system:user:import | 导入用户 |
| `/system/user/importTemplate` | GET | - | 下载导入模板 |

### 请求示例

#### 导出用户

```http
POST /system/user/export
Authorization: Bearer token
Content-Type: application/x-www-form-urlencoded

userName=&status=0
```

响应：Excel文件下载

#### 导入用户

```http
POST /system/user/import
Authorization: Bearer token
Content-Type: multipart/form-data

file: [Excel文件]
```

响应：
```json
{
  "code": 200,
  "msg": "导入成功，共10条"
}
```

#### 下载模板

```http
GET /system/user/importTemplate
Authorization: Bearer token
```

响应：Excel模板文件下载

## 前端集成

### JavaScript工具类

```javascript
import { exportExcel, importExcel, downloadTemplate } from './excel-utils'

// 导出
await exportExcel('/system/user/export', {}, '用户数据')

// 导入
const result = await importExcel('/system/user/import', file)

// 下载模板
downloadTemplate('/system/user/importTemplate', '用户导入模板')
```

### Vue组件示例

```vue
<template>
  <div>
    <button @click="handleExport">导出</button>
    <button @click="handleDownloadTemplate">下载模板</button>
    <input type="file" @change="handleImport" />
  </div>
</template>

<script>
import { exportExcel, importExcel, downloadTemplate } from './excel-utils'

export default {
  methods: {
    handleExport() {
      exportExcel('/system/user/export', {}, '用户数据')
    },
    handleDownloadTemplate() {
      downloadTemplate('/system/user/importTemplate')
    },
    async handleImport(e) {
      const file = e.target.files[0]
      const result = await importExcel('/system/user/import', file)
      if (result.success) {
        alert(result.message)
      }
    }
  }
}
</script>
```

## 使用场景

### 场景1：简单导出

```java
@Data
public class SimpleExcel {
    @ExcelProperty("姓名")
    private String name;
    
    @ExcelProperty("年龄")
    private Integer age;
}

// 导出
ExcelUtils.export(response, "简单数据", SimpleExcel.class, dataList);
```

### 场景2：带字典转换

```java
@Data
public class DictExcel {
    @ExcelProperty("状态")
    @ExcelDictConvert(dictType = "sys_normal_disable")
    private String status;  // 0 -> 正常, 1 -> 停用
}
```

### 场景3：多Sheet导出

```java
List<SheetData<?>> sheetList = new ArrayList<>();
sheetList.add(new SheetData<>("用户", UserExcel.class, userList));
sheetList.add(new SheetData<>("角色", RoleExcel.class, roleList));

ExcelUtils.exportMultiSheet(response, "系统数据", sheetList);
```

### 场景4：带校验的导入

```java
public class UserExcelListener extends ExcelListener<UserExcel> {
    @Override
    protected boolean validate(UserExcel data) {
        if (StrUtil.isBlank(data.getUserName())) {
            addError(currentRow, "用户名不能为空");
            return false;
        }
        return true;
    }
}

// 使用
UserExcelListener listener = new UserExcelListener();
ExcelUtils.importExcel(inputStream, UserExcel.class, listener);

if (listener.hasErrors()) {
    // 导出错误数据
    exportErrors(listener.getErrorList());
}
```

## 文件结构

```
src/main/java/com/sumum/common/excel/
├── ExcelUtils.java                 # Excel工具类
├── ExcelListener.java              # 导入监听器
├── annotation/
│   ├── ExcelDictConvert.java       # 字典转换注解
│   └── ExcelDropdown.java          # 下拉选项注解
└── convert/
    └── DictConvert.java            # 字典转换器

src/main/java/com/sumum/system/domain/excel/
├── UserExcel.java                  # 用户Excel实体
└── RoleExcel.java                  # 角色Excel实体

examples/excel/
├── excel-utils.js                  # 前端工具类
└── excel-page.vue                  # Vue示例页面
```

## 依赖

```xml
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>easyexcel</artifactId>
    <version>3.3.3</version>
</dependency>
```

## 注意事项

1. **大数据量导出**：超过10万条数据建议使用流式查询
2. **文件大小限制**：Spring Boot默认限制上传文件为1MB，需在配置中调整
3. **内存占用**：导入大文件时注意内存占用，可使用监听器分批处理
4. **字符编码**：EasyExcel默认使用UTF-8编码，无需额外处理

## 常见问题

### Q1: 导出中文乱码？

A: EasyExcel已处理编码问题，检查响应头设置是否正确。

### Q2: 导入数据为空？

A: 检查`@ExcelProperty`的index是否正确，从0开始。

### Q3: 字典转换不生效？

A: 检查字典类型是否正确，DictConvert是否注册。

### Q4: 如何自定义样式？

A: 使用`registerWriteHandler`注册自定义样式处理器。

## 扩展阅读

- [EasyExcel官方文档](https://www.yuque.com/easyexcel/doc/easyexcel)
- [EasyExcel GitHub](https://github.com/alibaba/easyexcel)
