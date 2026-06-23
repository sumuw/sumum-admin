/**
 * 微信小程序登录页面示例
 * pages/login/login.js
 */

const wxApi = require('../../utils/wx-api')

Page({
  data: {
    loginLoading: false,
    userInfo: null
  },

  onLoad() {
    // 检查是否已登录
    const token = wx.getStorageSync('token')
    const openid = wx.getStorageSync('openid')
    if (token && openid) {
      this.loadUserInfo(openid)
    }
  },

  /**
   * 微信登录
   */
  async handleLogin() {
    this.setData({ loginLoading: true })
    try {
      const result = await wxApi.wxLogin()
      console.log('登录成功', result)
      
      if (result.isNewUser) {
        wx.showToast({ title: '欢迎新用户！', icon: 'success' })
      } else {
        wx.showToast({ title: '欢迎回来！', icon: 'success' })
      }

      // 加载用户信息
      this.loadUserInfo(result.openid)
      
      // 跳转到首页
      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' })
      }, 1500)
    } catch (err) {
      console.error('登录失败', err)
    } finally {
      this.setData({ loginLoading: false })
    }
  },

  /**
   * 获取手机号
   */
  async handleGetPhoneNumber(e) {
    try {
      const phoneNumber = await wxApi.getPhoneNumber(e)
      console.log('获取手机号成功', phoneNumber)
      
      // 更新用户信息
      this.setData({
        'userInfo.phone': phoneNumber
      })
      
      wx.showToast({ title: '手机号获取成功', icon: 'success' })
    } catch (err) {
      console.error('获取手机号失败', err)
    }
  },

  /**
   * 加载用户信息
   */
  async loadUserInfo(openid) {
    try {
      const res = await wxApi.getUserInfo(openid)
      this.setData({ userInfo: res.data })
    } catch (err) {
      console.error('加载用户信息失败', err)
    }
  },

  /**
   * 订阅消息
   */
  async handleSubscribe() {
    try {
      // 模板ID需要在微信公众平台配置
      const tmplIds = ['TEMPLATE_ID_1', 'TEMPLATE_ID_2']
      const result = await wxApi.requestSubscribeMessage(tmplIds)
      console.log('订阅结果', result)
      
      // 检查订阅状态
      for (const [templateId, status] of Object.entries(result)) {
        if (status === 'accept') {
          wx.showToast({ title: '订阅成功', icon: 'success' })
        } else if (status === 'reject') {
          wx.showToast({ title: '您已拒绝订阅', icon: 'none' })
        } else if (status === 'ban') {
          wx.showToast({ title: '订阅被封禁，请在设置中开启', icon: 'none' })
        }
      }
    } catch (err) {
      console.error('订阅失败', err)
    }
  }
})
