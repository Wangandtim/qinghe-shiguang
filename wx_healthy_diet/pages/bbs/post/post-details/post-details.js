const app = getApp()
Page({

  /**
   * 页面的初始数据
   */
  data: {
    domain: app.globalData.domain,
    infoId: '',
    infoImage: '',
    infoContent: '',
    infoFbr: '',
    infoPic: '',
    createTime: '',
    infoStatus:null,

    pjlist: [],
    pjConten: '',
    pjPTx: '',
    pjPerson: ''
  },

  /**
   * 生命周期函数--监听页面加载
   */


  onLoad: function (e) {
    var that = this;
    this.setData({
      infoId: e.id
    })
    this.getinfo()
    this.getpjList()
  },

  getinfo() {
    wx.request({
      url: app.globalData.domain + '/wxapi/post/list',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: {
        infoId: this.data.infoId
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          console.log(res.data.rows);
          this.setData({
            infoImage: res.data.rows[0].infoImage,
            infoContent: res.data.rows[0].infoContent,
            infoFbr: res.data.rows[0].infoFbr,
            infoPic: res.data.rows[0].infoPic,
            createTime: res.data.rows[0].createTime,
            infoStatus:res.data.rows[0].infoStatus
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

  getpjList() {
    wx.request({
      url: app.globalData.domain + '/wxapi/comment/list',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: {
        postId: this.data.infoId
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          console.log(res)
          this.setData({
            pjlist: res.data.rows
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

  bindNameInput: function (e) {
    this.setData({
      'pjConten': e.detail.value
    });
  },

  addpj: function () {
    const nickname = wx.getStorageSync("nickName")
    const avatarUrl = wx.getStorageSync("avatarUrl")

    if (!nickname || nickname.trim() === "") {
      wx.showToast({
        title: '请先登录',  
      });
      return
    }

    if (this.data.pjConten) {
      wx.request({
        url: app.globalData.domain + '/wxapi/comment',
        header: {
          "content-type": "application/json",
        },
        method: 'POST',
        data: {
          pjContent: this.data.pjConten,
          postId: this.data.infoId,
          pjPTx: avatarUrl,
          pjPerson: nickname
        },
        success: (res) => {
          console.log(res)
          if (res.statusCode === 200 && res.data.code === 200) {
            wx.showToast({
              title: '评论成功',
            });
            this.getpjList();
          } else {
            wx.showToast({
              title: '系统异常',
            });
          }
        },
        fail: (error) => {
          wx.showToast({
            title: '系统异常',
          });
        }
      });
    } else {
      wx.showToast({
        title: '您没有填写评价',
      });
    }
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
    this.getpjList()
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