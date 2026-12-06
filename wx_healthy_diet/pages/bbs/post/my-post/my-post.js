const app = getApp()
Page({
  /**
   * 页面的初始数据
   */
  data: {
    domain: app.globalData.domain,
    currentTab: 0,
    TzList: []
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.getTzList(this.data.currentTab)
  },

  swichNav: function (e) {
    var current = e.currentTarget.dataset.current;
    console.log("点击了第" + current + "个tab");
    this.setData({
      currentTab: current
    });
    this.getTzList(this.data.currentTab)
  },

  deletePost: function (event) {
    var that = this;
    const infoId = event.currentTarget.dataset.infoid;
    console.log(infoId)
    wx.showModal({
      title: '确认删除',
      content: '删除数据后无法恢复',
      confirmText: '确认删除',
      cancelText: '取消删除',
      success: function (res) {
        if (res.confirm) {
          wx.request({
            url: `${app.globalData.domain}/wxapi/post/${infoId}`,
            header: {
              "content-type": "application/x-www-form-urlencoded",
            },
            method: 'Delete',
            success: (res) => {
              if (res.statusCode === 200 && res.data.code === 200) {
                wx.showToast({
                  title: '删除成功',
                });
                that.getTzList(that.data.currentTab)
              } else {
                wx.showToast({
                  title: '系统异常',
                });
              }
            },
            fail: (err) => {
              wx.showToast({
                title: '系统异常',
              });
            }
          });
        } else if (res.cancel) {
          wx.showToast({
            title: '已取消',
          });
        }
      }
    });
  },

  getTzList(infoStatus) {
    const nickname = wx.getStorageSync("nickName")
    wx.request({
      url: app.globalData.domain + '/wxapi/post/list',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: {
        infoFbr: nickname,
        infoStatus: infoStatus
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          console.log('帖子', res.data.rows)
          this.setData({
            TzList: res.data.rows
          })
        } else {

          // 请求成功但服务器返回数据不正确
          console.error('获取数据失败', res.data);
        }
      },
      fail: (err) => {
        // 请求失败
        console.error('请求数据失败', err);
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