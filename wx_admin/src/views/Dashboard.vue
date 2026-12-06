<template>
  <div v-loading="loading" class="health-dashboard">
    <header class="dashboard-heading">
      <div><div class="eyebrow">QINGHE SHIGUANG · 青禾食光</div><h1>让每一餐，都更有营养。</h1><p>从食物到日常记录，在这里看见健康饮食的点滴。</p></div>
      <div class="heading-tools"><span class="date-label"><i class="el-icon-date" /> {{ todayLabel }}</span><el-button icon="el-icon-refresh" circle aria-label="刷新数据" @click="loadData" /></div>
    </header>
    <el-alert v-if="loadError" title="部分数据加载失败，请刷新重试。" type="warning" :closable="false" show-icon />
    <section class="welcome-banner">
      <div class="welcome-copy"><span class="banner-kicker">GOOD FOOD, GOOD MOOD</span><h2>好好吃饭，<br>从了解食物开始。</h2><p>管理食物档案、记录饮食日常，<br>把健康的选择带给每一位同学。</p><router-link to="/sws/food" class="banner-link">探索食物档案 <i class="el-icon-right" /></router-link></div>
      <div class="banner-photo"><img :src="heroImage" alt="新鲜食材与营养餐食" /><span class="photo-caption">一日三餐 / 用心对待</span></div>
    </section>
    <section class="metric-grid">
      <router-link v-for="metric in metrics" :key="metric.label" :to="metric.path" class="metric-card"><div><span class="metric-label">{{ metric.label }}</span><strong>{{ metric.value.toLocaleString() }}<small>{{ metric.unit }}</small></strong><span class="metric-note">{{ metric.note }}</span></div><span class="metric-icon" :class="metric.tone"><i :class="metric.icon" /></span></router-link>
    </section>
    <section class="overview-grid">
      <div class="surface"><div class="panel-heading"><div><span class="eyebrow">DIET ACTIVITY</span><h3>饮食记录趋势</h3></div><span class="quiet-tag">最近 7 个记录日</span></div><div v-if="!records.length" class="chart-empty">还没有饮食记录，新的记录将在这里呈现</div><div v-else ref="activityChart" class="activity-chart" /></div>
      <div class="surface"><div class="panel-heading"><div><span class="eyebrow">FOOD LIBRARY</span><h3>食物分类分布</h3></div><span class="quiet-tag">{{ foods.length }} 道食物</span></div><div ref="categoryChart" class="category-chart" /></div>
    </section>
    <section class="bottom-grid">
      <div class="surface"><div class="panel-heading"><div><span class="eyebrow">FRESH IN THE LIBRARY</span><h3>食物档案，一目了然</h3></div><router-link to="/sws/food" class="text-link">查看全部 <i class="el-icon-right" /></router-link></div><div v-if="!featuredFoods.length" class="chart-empty">暂无食物档案</div><div class="food-preview-grid"><router-link v-for="food in featuredFoods" :key="food.foodId" to="/sws/food" class="food-preview"><img :src="imageUrl(food.foodPic)" :alt="food.foodName" loading="lazy" /><div><span class="food-category">{{ typeLabels[food.foodType] || '其他食物' }}</span><h4>{{ food.foodName }}</h4><p><b>{{ food.foodNl || 0 }}</b> 千卡 <span>/ 100克</span></p></div></router-link></div></div>
      <div class="surface shortcuts"><div class="panel-heading"><div><span class="eyebrow">QUICK ACCESS</span><h3>常用管理</h3></div></div><router-link v-for="item in shortcuts" :key="item.path" :to="item.path" class="shortcut-item"><span class="shortcut-icon"><i :class="item.icon" /></span><div><strong>{{ item.title }}</strong><span>{{ item.description }}</span></div><i class="el-icon-arrow-right" /></router-link><div class="workspace-note"><i class="el-icon-circle-check" /> 此页展示系统实时数据</div></div>
    </section>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'
import heroImage from '@/assets/images/login-background.jpg'

export default {
  name: 'HealthDashboard',
  data() {
    return {
      heroImage, loading: false, loadError: false, foods: [], records: [], userTotal: 0, postTotal: 0,
      typeLabels: { 1: '主食谷物', 2: '蔬菜', 3: '肉禽蛋类', 4: '奶类', 5: '水果', 6: '豆类' },
      shortcuts: [
        { title: '饮食记录', description: '查看每一餐的日常记录', path: '/jhhg/record', icon: 'el-icon-notebook-2' },
        { title: '饮食计划', description: '管理用户的三餐安排', path: '/jhhg/plan', icon: 'el-icon-date' },
        { title: '健康资讯', description: '让饮食知识更容易被看见', path: '/zix/infomation', icon: 'el-icon-reading' }
      ]
    }
  },
  computed: {
    todayLabel() { return new Date().toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }) },
    featuredFoods() { return this.foods.filter(food => food.foodPic).slice(0, 4) },
    metrics() {
      return [
        { label: '食物档案', value: this.foods.length, unit: '道', note: '从食材了解每一份营养', icon: 'el-icon-food', tone: 'green', path: '/sws/food' },
        { label: '饮食记录', value: this.records.length, unit: '条', note: '日常饮食，有迹可循', icon: 'el-icon-notebook-2', tone: 'orange', path: '/jhhg/record' },
        { label: '微信用户', value: this.userTotal, unit: '位', note: '陪伴每一个健康的小习惯', icon: 'el-icon-user', tone: 'blue', path: '/usr/user' },
        { label: '社区动态', value: this.postTotal, unit: '篇', note: '分享每一份好好生活', icon: 'el-icon-chat-dot-round', tone: 'purple', path: '/bbs/post' }
      ]
    }
  },
  mounted() { this.charts = []; this.loadData(); window.addEventListener('resize', this.resizeCharts) },
  activated() { this.$nextTick(this.resizeCharts) },
  beforeDestroy() { window.removeEventListener('resize', this.resizeCharts); this.charts.forEach(chart => chart.dispose()) },
  methods: {
    imageUrl(value) { return value && /^https?:\/\//.test(value) ? value : process.env.VUE_APP_BASE_API + (value || '') },
    async loadData() {
      if (this.loading) return
      this.loading = true
      this.loadError = false
      const endpoints = ['/wxapi/food/wxAllList', '/wxapi/record/wxAllList', '/wxapi/user/list', '/wxapi/post/list']
      const results = await Promise.all(endpoints.map(url => request({ url, method: 'get' }).catch(() => { this.loadError = true; return null })))
      if (results[0]) this.foods = results[0].rows || []
      if (results[1]) this.records = results[1].rows || []
      if (results[2]) this.userTotal = results[2].total || 0
      if (results[3]) this.postTotal = results[3].total || 0
      this.loading = false
      this.$nextTick(this.drawCharts)
    },
    resizeCharts() { (this.charts || []).forEach(chart => chart.resize()) },
    drawCharts() {
      this.charts.forEach(chart => chart.dispose())
      this.charts = []
      const font = { fontFamily: 'Microsoft YaHei, sans-serif', color: '#77857b' }
      const days = {}
      this.records.forEach(record => { const day = (record.createTime || '').slice(0, 10); if (day) days[day] = (days[day] || 0) + 1 })
      const dates = Object.keys(days).sort().slice(-7)
      if (this.$refs.activityChart) {
        const activity = echarts.init(this.$refs.activityChart)
        activity.setOption({ textStyle: font, grid: { top: 30, right: 20, bottom: 30, left: 35 }, tooltip: { trigger: 'axis', valueFormatter: value => value + ' 条记录' }, xAxis: { type: 'category', data: dates.map(date => date.slice(5)), boundaryGap: false, axisLine: { lineStyle: { color: '#e8eee8' } }, axisTick: { show: false }, axisLabel: { color: '#7d8b81', margin: 15 } }, yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#8c978e' }, splitLine: { lineStyle: { color: '#edf1ec', type: 'dashed' } } }, series: [{ type: 'line', smooth: 0.35, data: dates.map(date => days[date]), symbol: 'circle', symbolSize: 8, itemStyle: { color: '#2c7655', borderWidth: 3, borderColor: '#fff' }, lineStyle: { width: 3, color: '#2c7655' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#d5e9da' }, { offset: 1, color: '#f9fbf8' }]) } }] })
        this.charts.push(activity)
      }
      if (this.$refs.categoryChart) {
        const counts = {}
        this.foods.forEach(food => { const name = this.typeLabels[food.foodType] || '其他'; counts[name] = (counts[name] || 0) + 1 })
        const category = echarts.init(this.$refs.categoryChart)
        category.setOption({ textStyle: font, color: ['#2b7152', '#83a98c', '#c9d8a9', '#e8ba7b', '#b48a71', '#9baab1'], tooltip: { trigger: 'item', formatter: '{b}：{c} 道（{d}%）' }, legend: { bottom: 2, itemWidth: 9, itemHeight: 9, icon: 'circle', textStyle: { color: '#708074', fontSize: 11 } }, series: [{ type: 'pie', radius: ['48%', '69%'], center: ['50%', '43%'], label: { show: false }, itemStyle: { borderColor: '#fff', borderWidth: 4, borderRadius: 5 }, data: Object.keys(counts).map(name => ({ name, value: counts[name] })) }] })
        this.charts.push(category)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.health-dashboard { max-width: 1680px; padding: 32px 36px 40px; margin: auto; color: #213d2f; }
.dashboard-heading, .heading-tools, .panel-heading { display: flex; justify-content: space-between; align-items: center; gap: 16px; }
.eyebrow { font-size: 10px; letter-spacing: 1.8px; font-weight: 600; color: #789180; }
h1 { font-size: 28px; font-weight: 600; margin: 12px 0; letter-spacing: -0.6px; } .dashboard-heading p { color: #829085; font-size: 13px; margin: 0; } .date-label { font-size: 12px; color: #738277; white-space: nowrap; } .date-label i { margin-right: 6px; }
.welcome-banner { display: grid; grid-template-columns: 1fr 1fr; margin: 28px 0 22px; min-height: 258px; border-radius: 20px; overflow: hidden; background: #e9efe1; }
.welcome-copy { padding: 32px 38px; } .banner-kicker { color: #65836a; font-size: 10px; letter-spacing: 2px; } .welcome-copy h2 { font-size: 29px; line-height: 1.5; margin: 14px 0 10px; font-weight: 600; } .welcome-copy p { font-size: 12px; color: #6e816e; line-height: 1.8; margin-bottom: 18px; } .banner-link { display: inline-flex; align-items: center; gap: 25px; border-radius: 9px; background: #2b6549; color: white; padding: 11px 17px; font-size: 12px; }
.banner-photo { position: relative; min-height: 260px; } .banner-photo img { width: 100%; height: 100%; object-fit: cover; position: absolute; } .photo-caption { position: absolute; right: 20px; bottom: 20px; color: white; background: rgba(21, 47, 28, .5); padding: 7px 13px; border-radius: 30px; font-size: 11px; }
.metric-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 18px; margin-bottom: 22px; } .metric-card { background: #fff; border: 1px solid #e8ede5; border-radius: 14px; padding: 22px; display: flex; justify-content: space-between; transition: border-color .2s, transform .2s; } .metric-card:hover { border-color: #9eba9e; transform: translateY(-2px); } .metric-label { font-size: 12px; color: #7d8b80; } .metric-card strong { display: block; font-size: 30px; font-weight: 600; margin: 14px 0 10px; font-variant-numeric: tabular-nums; } .metric-card small { font-size: 11px; font-weight: 400; margin-left: 7px; color: #929e93; } .metric-note { font-size: 10px; color: #96a095; } .metric-icon { width: 38px; height: 38px; border-radius: 12px; display: grid; place-items: center; font-size: 19px; } .green { background: #edf5e9; color: #46815b; } .orange { background: #fdf0df; color: #ba8c4b; } .blue { background: #edf2f3; color: #688e9b; } .purple { background: #f4eff5; color: #a07f9f; }
.overview-grid, .bottom-grid { display: grid; grid-template-columns: 1.65fr 1fr; gap: 22px; margin-bottom: 22px; } .surface { border: 1px solid #e8ede5; background: #fff; border-radius: 16px; padding: 24px; min-width: 0; } .panel-heading h3 { font-size: 17px; margin: 8px 0 0; font-weight: 600; } .quiet-tag { background: #f5f7f1; border: 1px solid #e9eee4; color: #7e8e79; padding: 6px 9px; border-radius: 6px; font-size: 10px; } .activity-chart, .category-chart { height: 245px; margin-top: 12px; } .chart-empty { height: 245px; display: grid; place-items: center; color: #8e9b8c; font-size: 12px; }
.text-link { font-size: 11px; color: #6e886b; } .food-preview-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-top: 24px; } .food-preview { overflow: hidden; border: 1px solid #eaf0e7; border-radius: 10px; } .food-preview img { width: 100%; height: 118px; object-fit: cover; } .food-preview > div { padding: 12px; } .food-category { font-size: 9px; color: #869781; } .food-preview h4 { font-size: 14px; margin: 8px 0; } .food-preview p { font-size: 9px; color: #8e998a; margin: 0; } .food-preview b { font-size: 16px; color: #51744d; } .food-preview p span { color: #a4aca1; }
.shortcut-item { display: flex; align-items: center; gap: 12px; padding: 17px 0; border-bottom: 1px solid #f0f3ed; } .shortcut-item:last-of-type { border: 0; } .shortcut-icon { width: 38px; height: 38px; display: grid; place-items: center; background: #f4f7ef; color: #7d9671; border-radius: 10px; font-size: 18px; } .shortcut-item div { flex: 1; } .shortcut-item strong { display: block; font-size: 12px; font-weight: 500; } .shortcut-item div span { font-size: 10px; color: #9aa392; display: block; margin-top: 5px; } .shortcut-item > i { font-size: 11px; color: #a4afa0; } .workspace-note { margin-top: 10px; padding: 12px; border-radius: 7px; background: #f6f8f1; color: #829578; font-size: 10px; }
@media (min-width: 1450px) { .welcome-banner { min-height: 290px; } .food-preview img { height: 150px; } }
@media (max-width: 1100px) { .health-dashboard { padding: 24px; } .metric-grid { grid-template-columns: repeat(2, 1fr); } .food-preview-grid { grid-template-columns: repeat(2, 1fr); } .bottom-grid { grid-template-columns: 1fr 1fr; } .date-label { display: none; } }
@media (max-width: 720px) { .health-dashboard { padding: 18px; } h1 { font-size: 22px; } .welcome-banner, .overview-grid, .bottom-grid { grid-template-columns: 1fr; } .banner-photo { min-height: 200px; } .metric-grid { gap: 10px; } .metric-card { padding: 16px; } .metric-note { display: none; } .food-preview-grid { grid-template-columns: repeat(2, 1fr); } }
</style>
