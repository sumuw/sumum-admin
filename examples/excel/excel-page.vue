<!--
  Excel导入导出前端示例页面
  examples/excel/excel-page.vue
-->
<template>
  <div class="excel-container">
    <h2>用户管理</h2>
    
    <!-- 操作按钮 -->
    <div class="toolbar">
      <button @click="handleExport" :loading="exporting">导出Excel</button>
      <button @click="handleDownloadTemplate">下载模板</button>
      <button @click="showImportDialog = true">导入Excel</button>
    </div>

    <!-- 用户列表 -->
    <table>
      <thead>
        <tr>
          <th>用户ID</th>
          <th>用户名</th>
          <th>昵称</th>
          <th>手机号</th>
          <th>状态</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in userList" :key="user.userId">
          <td>{{ user.userId }}</td>
          <td>{{ user.userName }}</td>
          <td>{{ user.nickName }}</td>
          <td>{{ user.phonenumber }}</td>
          <td>{{ user.status === '0' ? '正常' : '停用' }}</td>
        </tr>
      </tbody>
    </table>

    <!-- 导入弹窗 -->
    <div v-if="showImportDialog" class="dialog">
      <div class="dialog-content">
        <h3>导入用户</h3>
        <p>请选择Excel文件（.xlsx格式）</p>
        <input type="file" accept=".xlsx,.xls" @change="handleFileChange" />
        <div class="dialog-footer">
          <button @click="showImportDialog = false">取消</button>
          <button @click="handleImport" :loading="importing">确定导入</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { exportExcel, importExcel, downloadTemplate } from './excel-utils'

export default {
  data() {
    return {
      userList: [],
      showImportDialog: false,
      exporting: false,
      importing: false,
      selectedFile: null
    }
  },
  methods: {
    // 导出Excel
    async handleExport() {
      this.exporting = true
      try {
        await exportExcel('/system/user/export', {}, '用户数据')
        alert('导出成功')
      } catch (error) {
        alert('导出失败')
      } finally {
        this.exporting = false
      }
    },

    // 下载导入模板
    handleDownloadTemplate() {
      downloadTemplate('/system/user/importTemplate', '用户导入模板')
    },

    // 选择文件
    handleFileChange(event) {
      this.selectedFile = event.target.files[0]
    },

    // 导入Excel
    async handleImport() {
      if (!this.selectedFile) {
        alert('请选择文件')
        return
      }

      this.importing = true
      try {
        const result = await importExcel('/system/user/import', this.selectedFile)
        if (result.success) {
          alert(result.message)
          this.showImportDialog = false
          this.loadUserList() // 刷新列表
        } else {
          alert('导入失败：' + result.message)
        }
      } catch (error) {
        alert('导入失败')
      } finally {
        this.importing = false
      }
    },

    // 加载用户列表
    async loadUserList() {
      // TODO: 调用接口获取用户列表
    }
  },
  mounted() {
    this.loadUserList()
  }
}
</script>

<style scoped>
.excel-container {
  padding: 20px;
}
.toolbar {
  margin-bottom: 20px;
}
.toolbar button {
  margin-right: 10px;
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th, td {
  border: 1px solid #ddd;
  padding: 8px;
  text-align: left;
}
th {
  background-color: #f5f5f5;
}
.dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}
.dialog-content {
  background: white;
  padding: 20px;
  border-radius: 8px;
  min-width: 400px;
}
.dialog-footer {
  margin-top: 20px;
  text-align: right;
}
.dialog-footer button {
  margin-left: 10px;
}
</style>
