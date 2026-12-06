const app = getApp()
Page({

  /**
   * 页面的初始数据
   */
  data: {
    domain: app.globalData.domain,
    currentTab: 0,
    TzList: [],
    infoType: 0,
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.getTzList(this.data.currentTab)
  },


  switchTojl: function () {
    wx.navigateTo({
      url: '/pages/bbs/post/post/post',
    });
  },

  swichNav: function (e) {
    var current = e.currentTarget.dataset.current;
    console.log("点击了第" + current + "个tab");
    this.setData({
      currentTab: current
    });
    this.getTzList(this.data.currentTab)
  },

  getTzList(infoType) {
    wx.request({
      url: app.globalData.domain + '/wxapi/post/list',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: {
        infoType: infoType,
        infoStatus: 1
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
    if (wx.hideTabBar) wx.hideTabBar({ animation: false })
    if (typeof this.getTabBar === 'function') {
      const bar = this.getTabBar() || (this.selectComponent && this.selectComponent('qinghe-tab-bar'))
      if (bar) bar.setData({ selected: 3 })
    }
    this.getTzList(this.data.currentTab)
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
    this.getTzList(this.data.currentTab)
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