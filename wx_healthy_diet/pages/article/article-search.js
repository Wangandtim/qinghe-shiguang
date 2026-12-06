const app = getApp()
const config = require('../../config/health-article')
const localData = require('../../utils/health-article-data')

const RECENT_KEY = 'healthArticleRecentSearches'
const MAX_RECENT = 5
const SEARCH_COVERS = [
  '/static/health/grain.jpg',
  '/static/health/fiber.jpg',
  '/static/health/protein.jpg',
  '/static/health/walk.jpg',
  '/static/health/salt.jpg',
  '/static/health/breakfast.jpg',
  '/static/health/gut.jpg',
  '/static/health/water.jpg',
  '/static/health/sleep.jpg',
  '/static/health/alcohol.jpg',
  '/static/health/caffeine.jpg',
  '/static/health/nuts.jpg'
]

Page({
  data: {
    q: '',
    canSearch: false,
    loading: false,
    searched: false,
    items: [],
    recent: [],
    degraded: false,
    degradedMessage: '',
    error: '',
    localSelection: false,
    skeleton: [1, 2, 3],
    pageNum: 1,
    pageSize: config.searchPageSize,
    hasMore: false,
    loadingMore: false,
    loadMoreError: ''
  },

  onLoad() {
    this.loadRecent()
    // 首屏先展示编辑精选，避免检索区下方大片空白
    this.loadLocalSelection()
  },

  onReachBottom() {
    this.loadMore()
  },

  loadRecent() {
    const stored = wx.getStorageSync(RECENT_KEY)
    this.setData({
      recent: Array.isArray(stored) ? stored.slice(0, MAX_RECENT) : []
    })
  },

  onInput(event) {
    const q = event.detail.value
    const changed = q.trim() !== (this.activeQuery || '')
    const next = {
      q,
      canSearch: q.trim().length >= 2,
      error: ''
    }
    if (changed) {
      // 输入框内容变了但还没重新检索：先停掉旧结果的翻页，避免把旧查询的下一页拼到新输入上
      next.hasMore = false
      next.loadMoreError = ''
    }
    this.setData(next)
  },

  onRecent(event) {
    const q = event.currentTarget.dataset.q
    this.setData({ q, canSearch: q.length >= 2 }, () => this.search())
  },

  search() {
    if (this.data.loading) return
    const q = (this.data.q || '').trim()
    if (q.length < 2 || q.length > 60) {
      this.setData({ error: '检索词长度需在 2–60 个字符之间' })
      return
    }
    this.searchSeq = (this.searchSeq || 0) + 1
    const seq = this.searchSeq
    this.activeQuery = q
    this.addRecent(q)
    this.setData({
      loading: true,
      searched: true,
      items: [],
      degraded: false,
      degradedMessage: '',
      error: '',
      localSelection: false,
      pageNum: 1,
      hasMore: false,
      loadingMore: false,
      loadMoreError: ''
    })
    wx.request({
      url: app.globalData.domain + '/wxapi/article/search',
      method: 'GET',
      timeout: config.requestTimeout,
      data: {
        q,
        pageNum: 1,
        pageSize: this.data.pageSize
      },
      success: res => {
        if (seq !== this.searchSeq) return
        if (res.statusCode === 200 && res.data.code === 200 && res.data.data) {
          const result = res.data.data
          const rows = result.items || []
          this.setData({
            items: this.mergeItems([], rows),
            degraded: !!result.degraded,
            degradedMessage: result.message || '',
            hasMore: !result.degraded && this.resolveHasMore(result, rows.length),
            error: ''
          })
        } else {
          this.showError()
        }
      },
      fail: () => {
        if (seq === this.searchSeq) this.showError()
      },
      complete: () => {
        if (seq === this.searchSeq) this.setData({ loading: false })
      }
    })
  },

  loadMore() {
    if (
      this.data.loading ||
      this.data.loadingMore ||
      !this.data.hasMore ||
      this.data.degraded ||
      this.data.localSelection
    ) {
      return
    }
    const q = this.activeQuery || (this.data.q || '').trim()
    if (q.length < 2 || q.length > 60) return
    const seq = this.searchSeq
    const nextPage = this.data.pageNum + 1
    this.setData({ loadingMore: true, loadMoreError: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/article/search',
      method: 'GET',
      timeout: config.requestTimeout,
      data: {
        q,
        pageNum: nextPage,
        pageSize: this.data.pageSize
      },
      success: res => {
        if (seq !== this.searchSeq) return
        if (res.statusCode === 200 && res.data.code === 200 && res.data.data) {
          const result = res.data.data
          if (result.degraded) {
            this.setData({
              degraded: true,
              degradedMessage: result.message || '联网检索暂不可用，已展示本地精选',
              hasMore: false
            })
            return
          }
          const rows = result.items || []
          const items = this.mergeItems(this.data.items, rows)
          const added = items.length > this.data.items.length
          this.setData({
            items,
            pageNum: nextPage,
            hasMore: added && this.resolveHasMore(result, rows.length)
          })
        } else {
          this.setData({ loadMoreError: '加载更多失败，点击重试' })
        }
      },
      fail: () => {
        if (seq === this.searchSeq) {
          this.setData({ loadMoreError: '加载更多失败，点击重试' })
        }
      },
      complete: () => {
        if (seq === this.searchSeq) this.setData({ loadingMore: false })
      }
    })
  },

  resolveHasMore(result, rowCount) {
    if (typeof result.hasMore === 'boolean') return result.hasMore
    return rowCount >= this.data.pageSize
  },

  mergeItems(existing, rows) {
    const items = existing.slice()
    const seen = new Set(items.map(item => item.dedupeKey))
    for (const row of rows) {
      const dedupeKey = this.dedupeKey(row)
      if (!dedupeKey || seen.has(dedupeKey)) continue
      seen.add(dedupeKey)
      items.push(this.decorate(row, items.length, dedupeKey))
    }
    return items
  },

  dedupeKey(item) {
    return String(item.pmid || item.doi || item.title || '').trim()
  },

  decorate(item, index, dedupeKey) {
    const online = item.source === 'Europe PMC'
    const meta = [item.authors, item.journal, item.pubYear].filter(Boolean).join(' · ')
    const fallbackCover = SEARCH_COVERS[(index || 0) % SEARCH_COVERS.length]
    return Object.assign({}, item, {
      key: dedupeKey + '_' + (index || 0),
      dedupeKey,
      online,
      badge: online ? 'Europe PMC' : '本地精选',
      metaLine: meta,
      coverImage: item.coverImage || fallbackCover
    })
  },

  showError() {
    this.setData({
      items: this.localItems(),
      degraded: true,
      degradedMessage: '联网检索暂不可用，已展示本地精选',
      error: '',
      localSelection: true,
      hasMore: false,
      loadingMore: false,
      loadMoreError: ''
    })
  },

  loadLocalSelection() {
    this.setData({
      items: this.localItems(),
      degraded: false,
      degradedMessage: '',
      error: '',
      localSelection: true,
      hasMore: false,
      loadingMore: false,
      loadMoreError: ''
    })
  },

  localItems() {
    return localData.pick(0, 3).map((item, index) => {
      const searchItem = localData.toSearchItem(item)
      return this.decorate(searchItem, index, this.dedupeKey(searchItem))
    })
  },

  addRecent(q) {
    const recent = this.data.recent.filter(item => item !== q)
    recent.unshift(q)
    const next = recent.slice(0, MAX_RECENT)
    wx.setStorageSync(RECENT_KEY, next)
    this.setData({ recent: next })
  },

  openItem(event) {
    const index = Number(event.currentTarget.dataset.index)
    const item = this.data.items[index]
    if (!item) return
    const key = 'health_online_' + Date.now() + '_' + index
    wx.setStorageSync('healthArticleOnline:' + key, item)
    wx.navigateTo({
      url: '/pages/article/article-detail?online=1&key=' + encodeURIComponent(key)
    })
  }
})
