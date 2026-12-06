const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    currentTab: 0,
    healthTabs: [
      { label: '轻盈低脂', tag: '低脂' },
      { label: '蛋白补给', tag: '高蛋白' },
      { label: '高纤选择', tag: '高纤维' },
      { label: '控糖参考', tag: '低GI' }
    ],
    foodList: [],
    pageNum: 1,
    pageSize: 10,
    total: 0,
    finished: false,
    loading: false,
    loadingMore: false,
    error: '',
    pageMode: 'page',
    pageCount: 1,
    pageInput: '',
    pendingPage: 1,
    forYouList: [],
    forYouBatch: [],
    forYouIndex: 0,
    forYouBatchCount: 0,
    forYouVisible: false
  },

  onLoad() {
    this.loadPage(true)
    this.loadForYou()
  },

  swichNav(event) {
    const current = Number(event.currentTarget.dataset.current)
    if (current === this.data.currentTab) return
    this.setData({ currentTab: current, forYouVisible: false, pageInput: '' })
    this.loadPage(true)
  },

  loadPage(reset) {
    if (this.data.pageMode === 'page') {
      this.loadPageAt(1, false)
      return
    }
    if (!reset && (this.data.loading || this.data.loadingMore)) return
    if (!reset && this.data.finished) return
    const nextPage = reset ? 1 : this.data.pageNum + 1
    this.requestPage(nextPage, reset, false)
  },

  loadPageAt(target, preserve) {
    const page = Math.max(1, Number(target) || 1)
    const cap = Math.max(1, this.data.pageCount || 1)
    const next = Math.min(page, cap)
    if (this.data.loading && next === this.data.pageNum) return
    this.requestPage(next, true, preserve !== false)
  },

  requestPage(target, replace, preserve) {
    const tab = this.data.healthTabs[this.data.currentTab] || this.data.healthTabs[0]
    const seq = replace ? (this.requestSeq || 0) + 1 : (this.requestSeq || 1)
    if (replace) this.requestSeq = seq
    this.setData(replace
      ? {
        loading: true,
        loadingMore: false,
        error: '',
        pageInput: '',
        pendingPage: target,
        foodList: preserve ? this.data.foodList : [],
        pageNum: preserve ? this.data.pageNum : target,
        total: preserve ? this.data.total : 0,
        pageCount: preserve ? this.data.pageCount : 1,
        finished: preserve ? this.data.finished : false
      }
      : { loadingMore: true, error: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/food/list',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        healthTag: tab.tag,
        pageNum: target,
        pageSize: this.data.pageSize
      },
      success: res => {
        if (seq !== this.requestSeq) return
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200) {
          this.setData({ error: '加载失败，点击重试' })
          return
        }
        const rows = res.data.rows || []
        const total = Number(res.data.total || 0)
        const pageCount = Math.max(1, Math.ceil(total / this.data.pageSize))
        const merged = mergeUnique(replace ? [] : this.data.foodList, rows, 'foodId')
        const finished = this.data.pageMode === 'page'
          ? target >= pageCount || total === 0
          : merged.length >= total || rows.length < this.data.pageSize
        this.setData({
          foodList: merged,
          total,
          pageNum: target,
          pageCount,
          pendingPage: target,
          finished
        })
      },
      fail: () => {
        if (seq !== this.requestSeq) return
        this.setData({ error: '加载失败，点击重试' })
      },
      complete: () => {
        if (seq !== this.requestSeq) return
        this.setData({ loading: false, loadingMore: false })
      }
    })
  },

  goPrev() {
    if (this.data.pageMode !== 'page' || this.data.loading || this.data.pageNum <= 1) return
    this.goPage(this.data.pageNum - 1)
  },

  goNext() {
    if (this.data.pageMode !== 'page' || this.data.loading || this.data.pageNum >= this.data.pageCount) return
    this.goPage(this.data.pageNum + 1)
  },

  onPageInput(event) {
    this.setData({ pageInput: event.detail.value })
  },

  jumpPage() {
    this.goPage(this.data.pageInput)
  },

  goPage(target) {
    if (this.data.pageMode !== 'page') return
    const page = Number(target)
    if (!Number.isInteger(page) || page < 1 || page > this.data.pageCount) {
      wx.showToast({ title: '请输入 1-' + this.data.pageCount + ' 之间的页码', icon: 'none' })
      return
    }
    if (page === this.data.pageNum || this.data.loading) return
    this.loadPageAt(page, true)
    if (wx.pageScrollTo) wx.pageScrollTo({ scrollTop: 0, duration: 0 })
  },

  setMode(event) {
    const mode = event.currentTarget.dataset.mode
    if (!mode || mode === this.data.pageMode) return
    this.setData({ pageMode: mode, pageInput: '', forYouVisible: false })
    this.loadPage(true)
  },

  toggleMode() {
    this.setMode({
      currentTarget: { dataset: { mode: this.data.pageMode === 'page' ? 'scroll' : 'page' } }
    })
  },

  retryLoad() {
    if (!this.data.error) return
    if (this.data.pageMode === 'page') {
      this.loadPageAt(this.data.pendingPage, true)
      return
    }
    this.loadPage(!this.data.foodList.length)
  },

  loadForYou() {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) return
    wx.request({
      url: app.globalData.domain + '/wxapi/recommend/foods/for-you',
      method: 'GET',
      data: { userNk: nickName, pageNum: 1, pageSize: 9 },
      success: res => {
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200 || !res.data.personalized) {
          this.setData({ forYouList: [], forYouBatch: [], forYouBatchCount: 0 })
          return
        }
        const rows = res.data.rows || []
        if (!rows.length) {
          this.setData({ forYouList: [], forYouBatch: [], forYouBatchCount: 0 })
          return
        }
        this.setData({
          forYouList: rows,
          forYouIndex: 0,
          forYouBatchCount: Math.ceil(rows.length / 3),
          forYouBatch: rows.slice(0, 3)
        })
      },
      fail: () => this.setData({ forYouList: [], forYouBatch: [], forYouBatchCount: 0 })
    })
  },

  nextForYou() {
    if (!this.data.forYouList.length || this.data.forYouBatchCount <= 1) return
    const next = (this.data.forYouIndex + 1) % this.data.forYouBatchCount
    this.setData({
      forYouIndex: next,
      forYouBatch: this.data.forYouList.slice(next * 3, next * 3 + 3)
    })
  },

  onShow() {
    if (wx.hideTabBar) wx.hideTabBar({ animation: false })
    if (typeof this.getTabBar === 'function') {
      const bar = this.getTabBar() || (this.selectComponent && this.selectComponent('qinghe-tab-bar'))
      if (bar) bar.setData({ selected: 2 })
    }
    // 从详情页/收藏操作返回时刷新个性化推荐，首次 onShow 不重复请求
    if (this.shownOnce) this.loadForYou()
    this.shownOnce = true
  },

  onReachBottom() {
    if (!this.data.forYouVisible) {
      this.setData({ forYouVisible: true })
    }
    if (this.data.pageMode !== 'scroll') return
    if (!this.data.finished && !this.data.loading && !this.data.loadingMore) {
      this.loadPage(false)
    }
  },

  onPullDownRefresh() {
    this.setData({ forYouVisible: false })
    if (this.data.pageMode === 'page') {
      this.loadPageAt(this.data.pageNum, true)
    } else {
      this.loadPage(true)
    }
    wx.stopPullDownRefresh()
  }
})

function mergeUnique(existing, rows, idKey) {
  const seen = new Set(existing.map(item => item[idKey]))
  const merged = existing.slice()
  rows.forEach(item => {
    if (seen.has(item[idKey])) return
    seen.add(item[idKey])
    merged.push(item)
  })
  return merged
}
