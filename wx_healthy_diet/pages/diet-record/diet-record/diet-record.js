const app = getApp()
Page({
  data: {
    domain: app.globalData.domain,
    foodList: [],
    groupedFoodList: [],
    isLogin: false,
    hasToday: false,
    totalCalories: 0,
    totalCarbs: 0,
    totalProtein: 0,
    totalFat: 0,
    targetCalories: 1500,
    targetCarbs: 210,
    targetProtein: 76,
    targetFat: 42
  },

  onLoad(options) {
    this.checkLogin();
  },

  onShow() {
    if (wx.hideTabBar) wx.hideTabBar({ animation: false })
    if (typeof this.getTabBar === 'function') {
      const bar = this.getTabBar() || (this.selectComponent && this.selectComponent('qinghe-tab-bar'))
      if (bar) bar.setData({ selected: 1 })
    }
    this.checkLogin();
  },

  checkLogin() {
    const nickname = wx.getStorageSync("nickName");
    if (!nickname || nickname.trim() === "") {
      this.setData({ isLogin: false, foodList: [], groupedFoodList: [] });
      this.calculateLatestNutrition([]);
      return false;
    }
    this.setData({ isLogin: true });
    this.getRcList();
    return true;
  },

  getRcList() {
    if (!this.data.isLogin) return;
    
    const nickname = wx.getStorageSync("nickName");
    wx.request({
      url: app.globalData.domain + '/wxapi/record/wxAllList',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: {
        pr: nickname
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          const foodList = res.data.rows || [];
          this.setData({ foodList });
          this.groupFoodListByDate(foodList);
          this.calculateLatestNutrition(foodList);
        }
      }
    });
  },

  groupFoodListByDate: function(foodList) {
    let groups = {};
    foodList.forEach(item => {
      const date = (item.createTime || '').slice(0, 10);
      if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) return;
      if (!groups[date]) {
        groups[date] = [];
      }
      groups[date].push(item);
    });
  
    let groupedFoodList = Object.keys(groups).map(date => {
      return {
        date: date,
        foods: groups[date]
      };
    });
  
    groupedFoodList.sort((a, b) => new Date(b.date) - new Date(a.date));
  
    this.setData({
      groupedFoodList: groupedFoodList
    });
  },

  deletePost: function (event) {
    var that = this;
    const recordId = event.currentTarget.dataset.recordid;
    wx.showModal({
      title: '确认删除',
      content: '删除数据无法恢复',
      confirmText: '确定删除',
      cancelText: '取消删除',
      success: function (res) {
        if (res.confirm) {
          wx.request({
            url: `${app.globalData.domain}/wxapi/record/${recordId}`,
            header: {
              "content-type": "application/x-www-form-urlencoded",
            },
            method: 'Delete',
            success: (res) => {
              if (res.statusCode === 200 && res.data.code === 200) {
                const updatedFoodList = that.data.foodList.filter(item => item.recordId !== recordId);
                
                if (updatedFoodList.length === 0) {
                  that.setData({
                    foodList: [],
                    groupedFoodList: [],
                    totalCalories: 0,
                    totalCarbs: 0,
                    totalProtein: 0,
                    totalFat: 0,
                    caloriesPercent: 0,
                    carbsPercent: 0,
                    proteinPercent: 0,
                    fatPercent: 0,
                    isCaloriesOver: false,
                    isCarbsOver: false,
                    isProteinOver: false,
                    isFatOver: false,
                    hasToday: false
                  });
                } else {
                  that.setData({ foodList: updatedFoodList }, () => {
                    that.groupFoodListByDate(updatedFoodList);
                    that.calculateLatestNutrition(updatedFoodList);
                  });
                }
                
                wx.showToast({
                  title: '删除成功',
                });
              } else {
                wx.showToast({
                  title: '系统异常',
                  icon: 'error'
                });
              }
            },
            fail: (err) => {
              wx.showToast({
                title: '系统异常',
                icon: 'error'
              });
            }
          });
        }
      }
    });
  },

  switchTojl: function () {
    wx.navigateTo({
      url: '/pages/diet-record/diet-record-add/diet-record-add',
    });
  },

  calculateLatestNutrition(records) {
    if (!records || records.length === 0) {
      this.setData({
        hasToday: false,
        totalCalories: 0,
        totalCarbs: 0,
        totalProtein: 0,
        totalFat: 0,
        caloriesPercent: 0,
        carbsPercent: 0,
        proteinPercent: 0,
        fatPercent: 0,
        isCaloriesOver: false,
        isCarbsOver: false,
        isProteinOver: false,
        isFatOver: false
      });
      return;
    }

    // 获取今天的日期
    const now = new Date();
    const today = [now.getFullYear(), String(now.getMonth() + 1).padStart(2, '0'), String(now.getDate()).padStart(2, '0')].join('-');
    
    // 先尝试获取今天的记录
    let targetRecords = records.filter(record => 
      (record.createTime || '').startsWith(today)
    );

    // 如果今天没有记录，获取最近一天的记录
    if (targetRecords.length === 0) {
      // 获取所有不同的日期并排序
      const dates = [...new Set(records.map(record => (record.createTime || '').slice(0, 10)).filter(date => /^\d{4}-\d{2}-\d{2}$/.test(date)))];
      dates.sort((a, b) => new Date(b) - new Date(a));
      
      // 如果有日期，获取最近一天的记录
      if (dates.length > 0) {
        const latestDate = dates[0];
        targetRecords = records.filter(record => 
          (record.createTime || '').startsWith(latestDate)
        );
      }
    }

    this.setData({
      hasToday: targetRecords.some(record => (record.createTime || '').startsWith(today))
    });

    // 如果没有任何记录，显示0
    if (targetRecords.length === 0) {
      this.setData({
        totalCalories: 0,
        totalCarbs: 0,
        totalProtein: 0,
        totalFat: 0,
        caloriesPercent: 0,
        carbsPercent: 0,
        proteinPercent: 0,
        fatPercent: 0,
        isCaloriesOver: false,
        isCarbsOver: false,
        isProteinOver: false,
        isFatOver: false
      });
      return;
    }

    let calories = 0, carbs = 0, protein = 0, fat = 0;
    
    targetRecords.forEach(record => {
      const weight = Math.max(0, parseFloat(record.foodZl) || 0);
      const ratio = weight / 100;
      
      calories += (parseFloat(record.foodNl) || 0) * ratio;
      carbs += (Number(record.foodTs) || 0) * ratio;
      protein += (Number(record.foodDbz) || 0) * ratio;
      fat += (Number(record.foodZf) || 0) * ratio;
    });

    const caloriesPercent = Math.round((calories / this.data.targetCalories) * 100);
    const carbsPercent = Math.round((carbs / this.data.targetCarbs) * 100);
    const proteinPercent = Math.round((protein / this.data.targetProtein) * 100);
    const fatPercent = Math.round((fat / this.data.targetFat) * 100);

    const isCaloriesOver = calories > this.data.targetCalories;
    const isCarbsOver = carbs > this.data.targetCarbs;
    const isProteinOver = protein > this.data.targetProtein;
    const isFatOver = fat > this.data.targetFat;

    this.setData({
      totalCalories: Math.round(calories),
      totalCarbs: Math.round(carbs),
      totalProtein: Math.round(protein),
      totalFat: Math.round(fat),
      caloriesPercent,
      carbsPercent,
      proteinPercent,
      fatPercent,
      isCaloriesOver,
      isCarbsOver,
      isProteinOver,
      isFatOver
    });
  },

  goToStatistics() {
    wx.navigateTo({
      url: '/package-analysis/pages/diet-analysis/diet-analysis'
    });
  },

  goToStatisticsPage() {
    wx.navigateTo({
      url: '/pages/diet-record/diet-statistics/diet-statistics'
    });
  }
})
