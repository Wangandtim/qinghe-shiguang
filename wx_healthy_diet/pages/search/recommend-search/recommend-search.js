const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    swList: [],
    searchValue: '',
    activeQuery: '',
    pageNum: 1,
    pageSize: 10,
    total: 0,
    finished: false,
    loading: false,
    loadingMore: false,
    error: '',
    searched: false
  },

  getSearchBoxValue(event) {
    this.data.searchValue = event.detail.value
  },

  onSearch() {
    const keyword = String(this.data.searchValue || '').trim()
    const value = Number(keyword)
    if (!keyword || !isFinite(value) || value <= 0) {
      wx.showToast({ title: '请输入有效热量值', icon: 'none' })
      return
    }
    this.setData({ activeQuery: String(Math.round(value)), searched: true })
    this.loadPage(true)
  },

  loadPage(reset) {
    if (!this.data.activeQuery) return
    if (!reset && (this.data.loading || this.data.loadingMore)) return
    if (!reset && this.data.finished) return
    const seq = reset ? (this.requestSeq || 0) + 1 : (this.requestSeq || 1)
    if (reset) this.requestSeq = seq
    const nextPage = reset ? 1 : this.data.pageNum + 1
    const target = Number(this.data.activeQuery)
    const delta = Math.max(30, Math.round(target * 0.1))
    this.setData(reset
      ? { loading: true, loadingMore: false, error: '', swList: [], pageNum: 1, finished: false }
      : { loadingMore: true, error: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/food/list',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        minNl: Math.max(0, target - delta),
        maxNl: target + delta,
        pageNum: nextPage,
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
        const merged = mergeUnique(reset ? [] : this.data.swList, rows, 'foodId')
        this.setData({
          swList: merged,
          total,
          pageNum: nextPage,
          finished: merged.length >= total || rows.length < this.data.pageSize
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

  retryLoad() {
    if (!this.data.error) return
    this.loadPage(!this.data.swList.length)
  },

  onReachBottom() {
    if (this.data.activeQuery && !this.data.finished && !this.data.loading && !this.data.loadingMore) {
      this.loadPage(false)
    }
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
