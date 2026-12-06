const app = getApp()
const alias = require('../../../utils/food-search-alias')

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
    const raw = String(this.data.searchValue || '').trim()
    const keyword = alias.normalizeFoodKeyword(raw)
    if (!keyword) {
      wx.showToast({ title: '请输入搜索关键字', icon: 'none' })
      return
    }
    this.setData({ activeQuery: keyword, searched: true })
    this.loadPage(true)
  },

  loadPage(reset) {
    if (!this.data.activeQuery) return
    if (!reset && (this.data.loading || this.data.loadingMore)) return
    if (!reset && this.data.finished) return
    const seq = reset ? (this.requestSeq || 0) + 1 : (this.requestSeq || 1)
    if (reset) this.requestSeq = seq
    const nextPage = reset ? 1 : this.data.pageNum + 1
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
        foodName: this.data.activeQuery,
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
