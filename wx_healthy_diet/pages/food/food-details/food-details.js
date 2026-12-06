// pages/reservation/reservation.js
const app = getApp()
Page({
  /**
   * 页面的初始数据
   */
  data: {
    domain: app.globalData.domain,
    foodId: null,
    foodDbz: null,
    foodGi: null,
    foodGl: null,
    foodName: null,
    foodNl: null,
    foodPic: null,
    foodQw: null,
    foodSpType: null,
    foodTjType: null,
    foodTs: null,
    foodType: null,
    foodZf: null,
    foodZl: null,
    createTime: null,
    similarFoods: []
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(e) {
    var that = this;
    this.setData({
      foodId: e.id
    })
    this.getSInfo()
  },

  getSInfo() {
    wx.request({
      url: app.globalData.domain + '/wxapi/food/list',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: {
        foodId: this.data.foodId
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200 && res.data.rows && res.data.rows.length) {
          this.setData({
            foodDbz: res.data.rows[0].foodDbz,
            foodGi: res.data.rows[0].foodGi,
            foodGl: res.data.rows[0].foodGl,
            foodName: res.data.rows[0].foodName,
            foodNl: res.data.rows[0].foodNl,
            foodPic: res.data.rows[0].foodPic,
            foodQw: res.data.rows[0].foodQw,
            foodSpType: res.data.rows[0].foodSpType,
            foodTjType: res.data.rows[0].foodTjType,
            foodTs: res.data.rows[0].foodTs,
            foodType: res.data.rows[0].foodType,
            foodZf: res.data.rows[0].foodZf,
            foodZl: res.data.rows[0].foodZl,
            createTime: res.data.rows[0].createTime
          })
          this.loadSimilarFoods()
        }
      }
    });
  },

  loadSimilarFoods() {
    if (!this.data.foodId) return
    wx.request({
      url: app.globalData.domain + '/wxapi/recommend/similar/' + this.data.foodId,
      method: 'GET',
      data: { limit: 6 },
      success: res => {
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200) return
        const items = (res.data.data || []).map(item => Object.assign({}, item, {
          picUrl: item.foodPic ? app.globalData.domain + item.foodPic : '/static/brand/qinghe.png'
        }))
        this.setData({ similarFoods: items })
      }
    });
  },

  onSubmit: function () {
    const nickname = wx.getStorageSync("nickName")
    if (!nickname || nickname.trim() === "") {
      wx.showToast({
        title: '请先登录',
      });
      return
    }
    wx.request({
      url: app.globalData.domain + '/wxapi/coll',
      method: 'POST',
      header: {
        "content-type": "application/json",
      },
      data: {
        foodId: this.data.foodId,
        foodPic: this.data.foodPic,
        foodName: this.data.foodName,
        foodNl: this.data.foodNl,
        pr: nickname
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          wx.showToast({
            title: '收藏成功',
          });
        } else {
          wx.showToast({
            title: '收藏失败请重试',
          });
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '收藏失败请重试',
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
    this.getSInfo()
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