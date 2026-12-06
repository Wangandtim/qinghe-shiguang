const app = getApp()
Page({
  data: {
    foodList: [],
    groupedStats: [], // 按日期分组的统计数据
    targetCalories: 1500,
    targetCarbs: 210,
    targetProtein: 76,
    targetFat: 42,
    startDate: '',
    endDate: '',
    showDatePicker: false,
    currentDateType: '' // 'start' 或 'end'
  },

  onLoad() {
    // 设置默认日期范围为最近7天
    const end = new Date();
    const start = new Date();
    start.setDate(start.getDate() - 6);
    
    this.setData({
      startDate: this.formatDate(start),
      endDate: this.formatDate(end)
    });
    
    this.getRecordList();
  },

  // 格式化日期
  formatDate(date) {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  // 显示日期选择器
  showDatePicker(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({
      showDatePicker: true,
      currentDateType: type
    });
  },

  // 日期选择器确认
  onDatePickerConfirm(e) {
    const date = this.formatDate(new Date(e.detail.value));
    if (this.data.currentDateType === 'start') {
      this.setData({ startDate: date });
    } else {
      this.setData({ endDate: date });
    }
    this.setData({ showDatePicker: false });
    this.getRecordList();
  },

  // 日期选择器取消
  onDatePickerCancel() {
    this.setData({ showDatePicker: false });
  },

  getRecordList() {
    const nickname = wx.getStorageSync("nickName");
    if (!nickname) return;

    wx.request({
      url: app.globalData.domain + '/wxapi/record/wxAllList',
      method: 'GET',
      header: {
        "content-type": "application/x-www-form-urlencoded",
      },
      data: { pr: nickname },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          // 筛选日期范围内的数据
          const filteredRecords = res.data.rows.filter(record => {
            const recordDate = record.createTime.split(' ')[0];
            return recordDate >= this.data.startDate && 
                   recordDate <= this.data.endDate;
          });
          
          this.setData({ foodList: filteredRecords });
          this.calculateDailyStats(filteredRecords);
        }
      }
    });
  },

  calculateDailyStats(records) {
    // 按日期分组
    let groups = {};
    records.forEach(record => {
      const date = record.createTime.split(' ')[0];
      if (!groups[date]) {
        groups[date] = [];
      }
      groups[date].push(record);
    });

    // 计算每天的营养数据
    let groupedStats = Object.keys(groups).map(date => {
      const dayRecords = groups[date];
      let calories = 0, carbs = 0, protein = 0, fat = 0;

      dayRecords.forEach(record => {
        const weight = parseInt(record.foodZl);
        const ratio = weight / 100;
        
        calories += parseFloat(record.foodNl) * ratio;
        carbs += record.foodTs * ratio;
        protein += record.foodDbz * ratio;
        fat += record.foodZf * ratio;
      });

      // 计算百分比
      const caloriesPercent = Math.round((calories / this.data.targetCalories) * 100);
      const carbsPercent = Math.round((carbs / this.data.targetCarbs) * 100);
      const proteinPercent = Math.round((protein / this.data.targetProtein) * 100);
      const fatPercent = Math.round((fat / this.data.targetFat) * 100);

      // 判断是否超标
      const isCaloriesOver = calories > this.data.targetCalories;
      const isCarbsOver = carbs > this.data.targetCarbs;
      const isProteinOver = protein > this.data.targetProtein;
      const isFatOver = fat > this.data.targetFat;

      return {
        date,
        stats: {
          calories: Math.round(calories),
          carbs: Math.round(carbs),
          protein: Math.round(protein),
          fat: Math.round(fat),
          caloriesPercent,
          carbsPercent,
          proteinPercent,
          fatPercent,
          isCaloriesOver,
          isCarbsOver,
          isProteinOver,
          isFatOver
        }
      };
    });

    // 按日期降序排序
    groupedStats.sort((a, b) => new Date(b.date) - new Date(a.date));

    this.setData({ groupedStats });
  }
}) 