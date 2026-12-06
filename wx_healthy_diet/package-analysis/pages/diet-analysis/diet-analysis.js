const app = getApp();
import * as echarts from '../../components/ec-canvas/echarts';

let chart = null;
let chartData = null;

function initChart(canvas, width, height, dpr) {
  try {
    chart = echarts.init(canvas, null, {
      width: width,
      height: height,
      devicePixelRatio: dpr
    });
    canvas.setChart(chart);

    const option = {
      backgroundColor: '#fff',
      color: ['#3498db', '#4fb56c', '#f39c12', '#e74c3c'],
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['能量(千卡)', '碳水(克)', '蛋白质(克)', '脂肪(克)'],
        top: 10,
        textStyle: { fontSize: 12 }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '20%',
        containLabel: true
      },
      xAxis: [{
        type: 'category',
        data: [],
        axisLabel: {
          interval: 0,
          rotate: 30,
          fontSize: 10
        }
      }],
      yAxis: [{
        type: 'value',
        splitLine: {
          lineStyle: { type: 'dashed' }
        }
      }],
      series: [{
        name: '能量(千卡)',
        type: 'bar',
        data: []
      }, {
        name: '碳水(克)',
        type: 'bar',
        data: []
      }, {
        name: '蛋白质(克)',
        type: 'bar',
        data: []
      }, {
        name: '脂肪(克)',
        type: 'bar',
        data: []
      }]
    };
    
    chart.setOption(option);
    console.log('图表初始化成功');

    if (chartData) {
      chart.setOption(chartData);
    }

    return chart;
  } catch (error) {
    console.error('图表初始化失败:', error);
    return null;
  }
}

Page({
  data: {
    foodList: [],
    analysisData: {
      totalCalories: 0,
      totalCarbs: 0,
      totalProtein: 0,
      totalFat: 0,
      averageCalories: 0,
      averageCarbs: 0,
      averageProtein: 0,
      averageFat: 0,
      daysCount: 0,
      overDays: 0
    },
    targetCalories: 1500,
    targetCarbs: 210,
    targetProtein: 76,
    targetFat: 42,
    nutritionEc: {
      onInit: initChart,
      lazyLoad: false
    }
  },

  onLoad() {
    this.getRecordList();
  },

  onReady() {
    // 页面准备完成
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
          this.setData({ foodList: res.data.rows });
          this.calculateAnalysis(res.data.rows);
          this.setupChartData(res.data.rows);
        }
      }
    });
  },

  calculateAnalysis(records) {
    // 按日期分组
    let dailyStats = {};
    records.forEach(record => {
      const date = record.createTime.split(' ')[0];
      if (!dailyStats[date]) {
        dailyStats[date] = {
          calories: 0,
          carbs: 0,
          protein: 0,
          fat: 0
        };
      }
      
      const weight = parseInt(record.foodZl);
      const ratio = weight / 100;
      
      dailyStats[date].calories += parseFloat(record.foodNl) * ratio;
      dailyStats[date].carbs += record.foodTs * ratio;
      dailyStats[date].protein += record.foodDbz * ratio;
      dailyStats[date].fat += record.foodZf * ratio;
    });

    // 计算总计和平均值
    const days = Object.keys(dailyStats);
    let total = {
      calories: 0,
      carbs: 0,
      protein: 0,
      fat: 0,
      overDays: 0
    };

    days.forEach(date => {
      total.calories += dailyStats[date].calories;
      total.carbs += dailyStats[date].carbs;
      total.protein += dailyStats[date].protein;
      total.fat += dailyStats[date].fat;

      if (dailyStats[date].calories > this.data.targetCalories) {
        total.overDays++;
      }
    });

    const daysCount = days.length;
    
    this.setData({
      analysisData: {
        totalCalories: Math.round(total.calories),
        totalCarbs: Math.round(total.carbs),
        totalProtein: Math.round(total.protein),
        totalFat: Math.round(total.fat),
        averageCalories: Math.round(total.calories / daysCount),
        averageCarbs: Math.round(total.carbs / daysCount),
        averageProtein: Math.round(total.protein / daysCount),
        averageFat: Math.round(total.fat / daysCount),
        daysCount: daysCount,
        overDays: total.overDays
      }
    });
  },

  setupChartData(records) {
    try {
      let dailyData = {};
      records.forEach(record => {
        const date = record.createTime.split(' ')[0];
        if (!dailyData[date]) {
          dailyData[date] = {
            calories: 0,
            carbs: 0,
            protein: 0,
            fat: 0
          };
        }
        
        const weight = parseInt(record.foodZl);
        const ratio = weight / 100;
        
        dailyData[date].calories += parseFloat(record.foodNl) * ratio;
        dailyData[date].carbs += record.foodTs * ratio;
        dailyData[date].protein += record.foodDbz * ratio;
        dailyData[date].fat += record.foodZf * ratio;
      });

      const dates = Object.keys(dailyData).sort();
      const option = {
        xAxis: [{
          data: dates
        }],
        series: [{
          name: '能量(千卡)',
          type: 'bar',
          data: dates.map(date => Math.round(dailyData[date].calories))
        }, {
          name: '碳水(克)',
          type: 'bar',
          data: dates.map(date => Math.round(dailyData[date].carbs))
        }, {
          name: '蛋白质(克)',
          type: 'bar',
          data: dates.map(date => Math.round(dailyData[date].protein))
        }, {
          name: '脂肪(克)',
          type: 'bar',
          data: dates.map(date => Math.round(dailyData[date].fat))
        }]
      };

      chartData = option;

      if (chart) {
        chart.setOption(option);
        console.log('图表数据已更新', dates);
      } else {
        console.log('图表未初始化，数据已保存');
      }
    } catch (error) {
      console.error('设置图表数据时出错:', error);
    }
  }
}); 