/**
 * 微信小程序API封装
 * utils/wx-api.js
 */

const BASE_URL = 'http://your-domain:8080' // 后端接口地址

/**
 * 封装wx.request
 */
const request = (url, method, data) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token')
    wx.request({
      url: BASE_URL + url,
      method: method,
      data: data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        if (res.data.code === 200) {
          resolve(res.data)
        } else {
          wx.showToast({
            title: res.data.msg || '请求失败',
            icon: 'none'
          })
          reject(res.data)
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

/**
 * 微信登录
 */
const wxLogin = () => {
  return new Promise((resolve, reject) => {
    wx.login({
      success: async (loginRes) => {
        if (loginRes.code) {
          try {
            const res = await request('/wx/mini/login', 'POST', {
              code: loginRes.code
            })
            // 保存token
            wx.setStorageSync('token', res.data.token)
            wx.setStorageSync('openid', res.data.openid)
            wx.setStorageSync('wxUserId', res.data.wxUserId)
            resolve(res.data)
          } catch (err) {
            reject(err)
          }
        } else {
          reject(new Error('登录失败'))
        }
      },
      fail: reject
    })
  })
}

/**
 * 获取用户手机号（需要用户点击按钮授权）
 * 需要在wxml中使用 <button open-type="getPhoneNumber" bindgetphonenumber="getPhoneNumber">
 */
const getPhoneNumber = (e) => {
  return new Promise(async (resolve, reject) => {
    if (e.detail.errMsg === 'getPhoneNumber:ok') {
      try {
        const res = await request('/wx/mini/getPhoneNumber', 'POST', {
          code: e.detail.code
        })
        resolve(res.data)
      } catch (err) {
        reject(err)
      }
    } else {
      reject(new Error('用户拒绝授权'))
    }
  })
}

/**
 * 发送订阅消息
 */
const sendSubscribeMessage = (openid, templateId, data, page) => {
  return request('/wx/mini/subscribe/send', 'POST', {
    openid,
    templateId,
    data,
    page
  })
}

/**
 * 订阅消息（引导用户授权）
 * @param {Array} tmplIds - 模板ID数组
 */
const requestSubscribeMessage = (tmplIds) => {
  return new Promise((resolve, reject) => {
    wx.requestSubscribeMessage({
      tmplIds,
      success: (res) => {
        // res = {TEMPLATE_ID: 'accept' | 'reject' | 'ban'}
        resolve(res)
      },
      fail: reject
    })
  })
}

/**
 * 生成小程序码
 */
const generateQrcode = (scene, page, width) => {
  return request('/wx/mini/qrcode/generate', 'POST', {
    scene,
    page,
    width: width || 430
  })
}

/**
 * 获取用户信息
 */
const getUserInfo = (openid) => {
  return request(`/wx/mini/user/info?openid=${openid}`, 'GET')
}

module.exports = {
  wxLogin,
  getPhoneNumber,
  sendSubscribeMessage,
  requestSubscribeMessage,
  generateQrcode,
  getUserInfo
}
