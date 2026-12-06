const app = getApp()
Page({

  /**
   * 页面的初始数据
   */
  data: {
    userSg: null,
    userTz: null,
    answerExplanation: '', // 解析文本
    showExplanation: false, // 是否显示解析
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {

  },

  bindinfoTelInput: function (e) {
    this.setData({
      userSg: e.detail.value
    });
    console.log(this.data.userSg)
  },

  bindinfoFixedLineTelInput: function (e) {
    this.setData({
      userTz: e.detail.value
    });
    console.log(this.data.userTz)
  },

  onAppointment: function() {
    const { userSg, userTz } = this.data;
    if (!userSg || !userTz) {
      wx.showToast({
        title: '请填写完整的身高和体重信息',
        icon: 'none',
        duration: 2000
      });
      return;
    }
  
    const heightInMeters = userSg / 100; 
    const bmi = userTz / (heightInMeters * heightInMeters);

    let explanation = `您的BMI为${bmi.toFixed(2)}`;
    if (bmi < 18.5) {
      explanation += '这表示您的体重低于正常范围。';
    } else if (bmi >= 18.5 && bmi <= 24.9) {
      explanation += '这表示您的体重在正常范围。';
    } else if (bmi >= 25 && bmi <= 29.9) {
      explanation += '这表示您的体重高于正常范围，属于过重。';
    } else {
      explanation += '这表示您的体重远高于正常范围，属于肥胖。';
    }
  
    this.setData({
      answerExplanation: explanation,
      showExplanation: true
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