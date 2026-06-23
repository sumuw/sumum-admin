/**
 * 微信小程序首页示例
 * pages/index/index.js
 * 
 * 包含：订阅消息、生成小程序码等功能示例
 */

const wxApi = require('../../utils/wx-api')

Page({
  data: {
    openid: '',
    qrcodeUrl: ''
  },

  onLoad() {
    const openid = wx.getStorageSync('openid')
    this.setData({ openid })
  },

  /**
   * 订单支付成功后发送订阅消息
   */
  async handleOrderSuccess() {
    const openid = this.data.openid
    const templateId = 'TEMPLATE_ID_2' // 支付成功通知模板

    try {
      // 先引导用户订阅
      const subscribeResult = await wxApi.requestSubscribeMessage([templateId])
      
      if (subscribeResult[templateId] === 'accept') {
        // 用户同意订阅，发送消息
        await wxApi.sendSubscribeMessage(openid, templateId, {
          thing1: { value: '商品名称测试' },
          amount2: { value: '99.00元' },
          time3: { value: '2024-01-01 12:00:00' }
        }, '/pages/order/detail?id=123')
        
        wx.showToast({ title: '消息发送成功', icon: 'success' })
      }
    } catch (err) {
      console.error('发送订阅消息失败', err)
    }
  },

  /**
   * 生成小程序码
   */
  async handleGenerateQrcode() {
    try {
      const res = await wxApi.generateQrcode(
        'page=index&id=123',  // 场景值
        'pages/index/index',  // 页面路径
        430                   // 宽度
      )
      
      this.setData({
        qrcodeUrl: res.data.qrcodeUrl
      })
      
      wx.showToast({ title: '小程序码生成成功', icon: 'success' })
    } catch (err) {
      console.error('生成小程序码失败', err)
    }
  },

  /**
   * 保存小程序码到相册
   */
  handleSaveQrcode() {
    if (!this.data.qrcodeUrl) {
      wx.showToast({ title: '请先生成小程序码', icon: 'none' })
      return
    }

    wx.downloadFile({
      url: this.data.qrcodeUrl,
      success: (res) => {
        wx.saveImageToPhotosAlbum({
          filePath: res.tempFilePath,
          success: () => {
            wx.showToast({ title: '保存成功', icon: 'success' })
          },
          fail: (err) => {
            if (err.errMsg.indexOf('auth deny') !== -1) {
              wx.showModal({
                title: '提示',
                content: '需要您授权保存到相册',
                success: (modalRes) => {
                  if (modalRes.confirm) {
                    wx.openSetting()
                  }
                }
              })
            }
          }
        })
      }
    })
  },

  /**
   * 分享给朋友
   */
  onShareAppMessage() {
    return {
      title: '若依小程序',
      path: '/pages/index/index',
      imageUrl: this.data.qrcodeUrl || '/images/share.png'
    }
  },

  /**
   * 分享到朋友圈
   */
  onShareTimeline() {
    return {
      title: '若依小程序',
      query: 'from=timeline',
      imageUrl: this.data.qrcodeUrl || '/images/share.png'
    }
  }
})
