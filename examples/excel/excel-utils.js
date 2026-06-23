/**
 * Excel导入导出前端示例
 * examples/excel/excel-utils.js
 */

const BASE_URL = 'http://your-domain:8080'

/**
 * 导出Excel
 * @param {string} url - 导出接口地址
 * @param {object} params - 查询参数
 * @param {string} fileName - 文件名
 */
export function exportExcel(url, params = {}, fileName = '导出数据') {
  const token = localStorage.getItem('token')
  
  // 构建表单数据
  const formData = new FormData()
  Object.keys(params).forEach(key => {
    if (params[key] !== undefined && params[key] !== null) {
      formData.append(key, params[key])
    }
  })

  // 发送请求
  fetch(BASE_URL + url, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  })
  .then(response => response.blob())
  .then(blob => {
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName + '.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  })
  .catch(error => {
    console.error('导出失败', error)
    alert('导出失败')
  })
}

/**
 * 导入Excel
 * @param {string} url - 导入接口地址
 * @param {File} file - 文件对象
 * @returns {Promise} 导入结果
 */
export function importExcel(url, file) {
  const token = localStorage.getItem('token')
  
  const formData = new FormData()
  formData.append('file', file)

  return fetch(BASE_URL + url, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  })
  .then(response => response.json())
  .then(data => {
    if (data.code === 200) {
      return { success: true, message: data.msg }
    } else {
      return { success: false, message: data.msg }
    }
  })
}

/**
 * 下载导入模板
 * @param {string} url - 模板下载地址
 * @param {string} fileName - 文件名
 */
export function downloadTemplate(url, fileName = '导入模板') {
  const token = localStorage.getItem('token')
  
  fetch(BASE_URL + url, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  })
  .then(response => response.blob())
  .then(blob => {
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName + '.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  })
}
