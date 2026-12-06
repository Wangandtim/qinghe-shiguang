const app = getApp()
Page({

  /**
   * 页面的初始数据
   */
  data: {
    content: null,
    imageUrl: null,
    fileName: null,
    infoFbr: null,
    infoPic: null,
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {

  },

  bindContentInput: function (e) {
    this.setData({
      content: e.detail.value
    });
  },

  uploadFile: function () {
    wx.chooseImage({
      count: 1,
      success: (res) => {
        const filePath = res.tempFilePaths[0];
        wx.uploadFile({
          url: app.globalData.domain + '/common/upload',
          filePath: filePath,
          name: 'file',
          success: (res) => {
            const data = JSON.parse(res.data);
            console.log(data)
            if (data.code === 200) {
              console.log('上传成功后的回调数据', data);
              // 更新图片 URL，显示上传成功的图片
              this.setData({
                imageUrl: data.url,
                fileName: data.fileName
              });
              wx.showToast({
                title: '上传成功',
                icon: 'success',
                duration: 2000
              });
            } else {
              console.error('上传失败:', data);
              wx.showToast({
                title: '上传失败',
                icon: 'none',
                duration: 2000
              });
            }
          },
          fail: (error) => {
            console.error('上传失败:', error);
            wx.showToast({
              title: '上传失败',
              icon: 'none',
              duration: 2000
            });
          }
        });
      }
    })
  },

  onSubmit: function () {
    const nickname = wx.getStorageSync("nickName")
    const avatarUrl = wx.getStorageSync("avatarUrl")
    if (!nickname || nickname.trim() === "") {
      wx.showToast({
        title: '请先登录',
      });
      return
    }

    if (this.data.czContent === null) {
      wx.showToast({
        title: '请填写完整数据',
      });
      return
    }

    wx.request({
      url: app.globalData.domain + '/wxapi/post',
      method: 'POST',
      header: {
        "content-type": "application/json",
      },
      data: {
        infoContent: this.data.content,
        infoImage: this.data.fileName,
        infoFbr: nickname,
        infoPic: avatarUrl,
        infoStatus: 0
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          wx.showToast({
            title: '帖子审核中',
          });
          setTimeout(() => {
            wx.navigateBack({
              delta: 1
            });
          }, 1500);
        } else {
          wx.showToast({
            title: '发帖失败',
          });
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '发帖失败',
        });
      }
    });
  },


/**
 * 生命周期函数--监听页面初次渲染完成
 */
onReady() {

},

/**
 * 生命周期函数--监听页面显示
 */
onShow() {

},

/**
 * 生命周期函数--监听页面隐藏
 */
onHide() {

},

/**
 * 生命周期函数--监听页面卸载
 */
onUnload() {

},

/**
 * 页面相关事件处理函数--监听用户下拉动作
 */
onPullDownRefresh() {

},

/**
 * 页面上拉触底事件的处理函数
 */
onReachBottom() {

},

/**
 * 用户点击右上角分享
 */
onShareAppMessage() {

}
})