const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    activeTab: 'food',
    foodList: [],
    dishList: [],
    pageNum: 1,
    pageSize: 10,
    total: 0,
    finished: false,
    loading: false,
    loadingMore: false,
    error: ''
  },

  onLoad() {
    this.loadList(true)
  },

  switchTab(event) {
    const tab = event.currentTarget.dataset.tab
    if (!tab || tab === this.data.activeTab) return
    this.setData({
      activeTab: tab,
      foodList: [],
      dishList: [],
      pageNum: 1,
      total: 0,
      finished: false,
      error: ''
    })
    this.loadList(true)
  },

  loadList(reset) {
    if (!reset && (this.data.loading || this.data.loadingMore)) return
    if (!reset && this.data.finished) return
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) {
      this.setData({ foodList: [], dishList: [], finished: true, error: '登录后可查看收藏' })
      return
    }
    const isFood = this.data.activeTab === 'food'
    const seq = reset ? (this.requestSeq || 0) + 1 : (this.requestSeq || 1)
    if (reset) this.requestSeq = seq
    const nextPage = reset ? 1 : this.data.pageNum + 1
    this.setData(reset
      ? { loading: true, loadingMore: false, error: '', foodList: [], dishList: [], pageNum: 1, finished: false }
      : { loadingMore: true, error: '' })
    wx.request({
      url: app.globalData.domain + (isFood ? '/wxapi/coll/list' : '/wxapi/like/list'),
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: isFood
        ? { pr: nickName, pageNum: nextPage, pageSize: this.data.pageSize }
        : { userNk: nickName, type: 'dish', pageNum: nextPage, pageSize: this.data.pageSize },
      success: res => {
        if (seq !== this.requestSeq) return
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200) {
          this.setData({ error: '加载失败，点击重试' })
          return
        }
        const rows = res.data.rows || []
        const total = Number(res.data.total || 0)
        const key = isFood ? 'foodId' : 'dishId'
        const listKey = isFood ? 'foodList' : 'dishList'
        const previous = reset ? [] : this.data[listKey]
        const merged = mergeUnique(previous, rows, key)
        const update = {
          total,
          pageNum: nextPage,
          finished: merged.length >= total || rows.length < this.data.pageSize
        }
        update[listKey] = merged
        this.setData(update)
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
    this.loadList(true)
  },

  deletePost(event) {
    const collId = event.currentTarget.dataset.collId
    if (!collId) return
    this.confirmDelete('删除后无法恢复', () => {
      wx.request({
        url: app.globalData.domain + '/wxapi/coll/' + collId,
        header: {
          'content-type': 'application/x-www-form-urlencoded'
        },
        method: 'DELETE',
        success: response => {
          if (response.statusCode === 200 && response.data.code === 200) {
            wx.showToast({ title: '删除成功' })
            this.loadList(true)
          } else {
            wx.showToast({ title: '系统异常', icon: 'none' })
          }
        },
        fail: () => wx.showToast({ title: '系统异常', icon: 'none' })
      })
    })
  },

  deleteDish(event) {
    const dishId = event.currentTarget.dataset.dishId
    const nickName = wx.getStorageSync('nickName')
    if (!dishId || !nickName) return
    this.confirmDelete('取消喜欢后可重新添加', () => {
      wx.request({
        url: app.globalData.domain + '/wxapi/like/toggle',
        method: 'POST',
        data: { userNk: nickName, type: 'dish', id: dishId },
        success: response => {
          if (response.statusCode === 200 && response.data.code === 200 && response.data.liked === false) {
            wx.showToast({ title: '已取消喜欢' })
            this.loadList(true)
          } else {
            wx.showToast({ title: '系统异常', icon: 'none' })
          }
        },
        fail: () => wx.showToast({ title: '系统异常', icon: 'none' })
      })
    })
  },

  confirmDelete(content, action) {
    wx.showModal({
      title: '确认操作',
      content,
      confirmText: '确认',
      cancelText: '取消',
      success: res => {
        if (res.confirm) action()
      }
    })
  },

  onReachBottom() {
    if (!this.data.finished && !this.data.loading && !this.data.loadingMore) {
      this.loadList(false)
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
