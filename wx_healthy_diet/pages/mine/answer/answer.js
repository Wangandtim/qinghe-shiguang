// pages/ip/ip.js
const app = getApp()
Page({

  /**
   * 页面的初始数据
   */
  data: {
    answerList: [],
    currentQuestionIndex: 0, // 当前题目索引
    selectedOption: '', // 用户选中的选项
    answerExplanation: '', // 解析文本
    showExplanation: false, // 是否显示解析
    question: null
  },
  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.getAnswerList()
  },

  getAnswerList() {
    wx.request({
      url: app.globalData.domain + '/wxapi/answer/list',
      method: 'GET',
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          console.log(res.data.rows)
          this.setData({
            answerList: res.data.rows
          })
          console.log(this.data.answerList)
          this.setData({
            question: this.data.answerList[this.data.currentQuestionIndex],
          });
          console.log(this.data.question)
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

  selectOption: function (e) {
    this.setData({
      selectedOption: e.currentTarget.dataset.option,
      answerExplanation: '', // 选择选项时清空解析文本
      showExplanation: false, // 隐藏解析
    });
  },

  submitAnswer: function () {
    const currentQuestion = this.data.answerList[this.data.currentQuestionIndex];
    if (this.data.selectedOption === null || this.data.selectedOption === '') {
      wx.showToast({
        title: '请选择选项作答',
      });
      return
    }

    if (this.data.selectedOption === currentQuestion.answerRight) {
      wx.showToast({
        title: '答对了',
      });
      this.setData({
        answerExplanation: '', // 答对了不需要显示解析
        showExplanation: false,
      });
    } else {
      wx.showToast({
        title: '答错了',
      });
      this.setData({
        answerExplanation: currentQuestion.answerJs, // 显示解析文本
        showExplanation: true, // 显示解析
      });
    }
  },

  prevQuestion: function () {
    if (this.data.currentQuestionIndex === 0) {
      wx.showToast({
        title: '第一个问题了',
      });
    } else {
      this.setData({
        currentQuestionIndex: this.data.currentQuestionIndex - 1,
        question: this.data.answerList[this.data.currentQuestionIndex - 1],
        selectedOption: '',
        answerExplanation: '', // 切换题目时清空解析文本
        showExplanation: false, // 隐藏解析
      });
    }
  },

  nextQuestion: function () {
    if (this.data.currentQuestionIndex === this.data.answerList.length - 1) {
      wx.showToast({
        title: '最后一个问题了',
      });
    } else {
      this.setData({
        currentQuestionIndex: this.data.currentQuestionIndex + 1,
        question: this.data.answerList[this.data.currentQuestionIndex + 1],
        selectedOption: '',
        answerExplanation: '', // 切换题目时清空解析文本
        showExplanation: false, // 隐藏解析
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