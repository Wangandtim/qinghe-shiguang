const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    foodList: [],
    type: null,
    filterKey: '',
    filterValue: '',
    pageNum: 1,
    pageSize: 10,
    total: 0,
    finished: false,
    loading: false,
    loadingMore: false,
    error: ''
  },

  onLoad(options) {
    this.setPageContent(options.type)
  },

  setPageContent(typeValue) {
    const config = resolveType(typeValue)
    this.setData({
      type: config.label,
      filterKey: config.key,
      filterValue: config.value
    })
    this.loadPage(true)
  },

  loadPage(reset) {
    if (!reset && (this.data.loading || this.data.loadingMore)) return
    if (!reset && this.data.finished) return
    const seq = reset ? (this.requestSeq || 0) + 1 : (this.requestSeq || 1)
    if (reset) this.requestSeq = seq
    const nextPage = reset ? 1 : this.data.pageNum + 1
    const params = {
      pageNum: nextPage,
      pageSize: this.data.pageSize
    }
    if (this.data.filterKey && this.data.filterValue) {
      params[this.data.filterKey] = this.data.filterValue
    }
    this.setData(reset
      ? { loading: true, loadingMore: false, error: '', foodList: [], pageNum: 1, finished: false }
      : { loadingMore: true, error: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/food/list',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: params,
      success: res => {
        if (seq !== this.requestSeq) return
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200) {
          this.setData({ error: '加载失败，点击重试' })
          return
        }
        const rows = res.data.rows || []
        const total = Number(res.data.total || 0)
        const merged = mergeUnique(reset ? [] : this.data.foodList, rows, 'foodId')
        this.setData({
          foodList: merged,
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
    this.loadPage(!this.data.foodList.length)
  },

  onReachBottom() {
    if (!this.data.finished && !this.data.loading && !this.data.loadingMore) {
      this.loadPage(false)
    }
  },

  onPullDownRefresh() {
    this.loadPage(true)
    wx.stopPullDownRefresh()
  }
})

function resolveType(typeValue) {
  const foodTypes = {
    1: { label: '主食', value: '1' },
    2: { label: '蔬菜', value: '2' },
    3: { label: '水果', value: '5' },
    4: { label: '奶类', value: '4' },
    5: { label: '肉类', value: '3' }
  }
  const cookTypes = {
    6: { label: '蒸食', value: '1' },
    7: { label: '炒食', value: '2' },
    8: { label: '炖食', value: '3' },
    9: { label: '煎食', value: '4' },
    10: { label: '烤食', value: '5' }
  }
  if (foodTypes[typeValue]) {
    return { label: foodTypes[typeValue].label, key: 'foodType', value: foodTypes[typeValue].value }
  }
  if (cookTypes[typeValue]) {
    return { label: cookTypes[typeValue].label, key: 'foodSpType', value: cookTypes[typeValue].value }
  }
  return { label: '食物列表', key: '', value: '' }
}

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
