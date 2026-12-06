const app = getApp()
const config = require('../../config/health-article')
const localData = require('../../utils/health-article-data')

// 退场与进场都使用 380ms 动画；三条卡片分别延迟 0 / 250 / 500ms。
const EXIT_MS = 900
const ENTER_GAP_MS = 40
const ENTER_MS = 920

Component({
  data: {
    domain: app.globalData.domain,
    enabled: config.enabled,
    articles: [],
    legacyMode: false,
    legacyArticles: [],
    searchEnabled: true,
    loading: false,
    fallback: true,
    leaving: false,
    entering: false,
    animating: false
  },

  lifetimes: {
    attached() {
      this.pageVisible = true
      this.refreshSeq = 0
      this.localOffset = 0
      this.clearTimers()
      if (!config.enabled) {
        this.loadLegacy()
        return
      }
      const initial = this.prepare(localData.pick(0, config.briefLimit))
      this.setData({ articles: initial, fallback: true, entering: true }, () => {
        this.enterTimer = setTimeout(() => this.setData({ entering: false }), ENTER_GAP_MS)
      })
      this.loadArticles()
      this.loadConfig()
      this.startAutoRefresh()
    },
    detached() {
      this.stopAutoRefresh()
      this.clearTimers()
    }
  },

  pageLifetimes: {
    hide() {
      this.pageVisible = false
      this.stopAutoRefresh()
    },
    show() {
      this.pageVisible = true
      this.startAutoRefresh()
    }
  },

  methods: {
    clearTimers() {
      if (this.exitTimer) {
        clearTimeout(this.exitTimer)
        this.exitTimer = null
      }
      if (this.enterTimer) {
        clearTimeout(this.enterTimer)
        this.enterTimer = null
      }
      if (this.finishTimer) {
        clearTimeout(this.finishTimer)
        this.finishTimer = null
      }
    },

    startAutoRefresh() {
      this.stopAutoRefresh()
      if (!this.pageVisible || this.data.legacyMode || !this.data.enabled) return
      this.autoTimer = setTimeout(() => {
        this.autoTimer = null
        if (!this.data.loading && !this.data.animating) {
          this.loadArticles(true)
        }
        this.startAutoRefresh()
      }, config.autoRefreshMs)
    },

    stopAutoRefresh() {
      if (this.autoTimer) {
        clearTimeout(this.autoTimer)
        this.autoTimer = null
      }
    },

    prepare(items) {
      return items.slice(0, config.briefLimit).map(item => {
        const card = localData.toCard(item)
        const cover = String(card.coverImage || '')
        if (cover.indexOf('/static/') !== 0 && !/^https?:\/\//.test(cover)) {
          card.coverImage = cover.charAt(0) === '/' ? this.data.domain + cover : this.data.domain + '/' + cover
        }
        return card
      })
    },

    loadConfig() {
      wx.request({
        url: this.data.domain + '/wxapi/article/config',
        method: 'GET',
        timeout: config.requestTimeout,
        success: res => {
          if (res.statusCode === 200 && res.data.code === 200 && res.data.data) {
            const switches = res.data.data
            this.setData({ searchEnabled: switches.searchEnabled !== false })
            if (switches.briefEnabled === false) {
              this.loadLegacy()
            }
          }
        },
        fail: () => {}
      })
    },

    loadLegacy() {
      this.stopAutoRefresh()
      this.clearTimers()
      this.setData({
        legacyMode: true,
        legacyArticles: [],
        articles: [],
        searchEnabled: false,
        leaving: false,
        entering: false,
        animating: false
      })
      wx.request({
        url: this.data.domain + '/wxapi/infomation/list',
        method: 'GET',
        timeout: config.requestTimeout,
        data: { pageNum: 1, pageSize: 3 },
        success: res => {
          if (res.statusCode === 200 && res.data.code === 200 && Array.isArray(res.data.rows)) {
            this.setData({ legacyArticles: res.data.rows.slice(0, 3) })
          }
        },
        fail: () => {}
      })
    },

    loadArticles(refresh) {
      if (this.data.loading) return
      this.refreshSeq += 1
      const nonce = `${Date.now()}_${this.refreshSeq}`
      this.setData({ loading: true })
      wx.request({
        url: app.globalData.domain + '/wxapi/article/brief',
        method: 'GET',
        timeout: config.requestTimeout,
        data: {
          limit: config.briefLimit,
          nonce,
          tag: ''
        },
        success: res => {
          const items = res.statusCode === 200 && res.data.code === 200 && Array.isArray(res.data.data)
            ? res.data.data
            : []
          if (items.length) {
            this.swapArticles(this.prepare(items), false)
          } else {
            this.useLocal(refresh)
          }
        },
        fail: () => this.useLocal(refresh),
        complete: () => this.setData({ loading: false })
      })
    },

    useLocal(advance) {
      if (advance) {
        this.localOffset += config.briefLimit
      }
      this.swapArticles(this.prepare(localData.pick(this.localOffset, config.briefLimit)), true)
    },

    swapArticles(items, fallback) {
      if (!items.length) return
      const visible = items.slice(0, config.briefLimit)
      if (!this.data.articles.length) {
        this.setData({ articles: visible, fallback, entering: true, animating: true }, () => {
          this.enterTimer = setTimeout(() => {
            this.setData({ entering: false })
            this.finishAnimation()
          }, ENTER_GAP_MS)
        })
        return
      }
      if (this.enterTimer) {
        clearTimeout(this.enterTimer)
        this.enterTimer = null
      }
      this.setData({ leaving: true, entering: false, animating: true })
      this.exitTimer = setTimeout(() => {
        this.exitTimer = null
        this.setData({ articles: visible, fallback, leaving: false, entering: true }, () => {
          this.enterTimer = setTimeout(() => {
            this.enterTimer = null
            this.setData({ entering: false })
            this.finishAnimation()
          }, ENTER_GAP_MS)
        })
      }, EXIT_MS)
    },

    finishAnimation() {
      if (this.finishTimer) clearTimeout(this.finishTimer)
      this.finishTimer = setTimeout(() => {
        this.finishTimer = null
        this.setData({ animating: false })
      }, ENTER_MS)
    },

    onRefresh() {
      if (this.data.loading || this.data.animating) return
      if (this.data.legacyMode) {
        this.loadLegacy()
        return
      }
      this.startAutoRefresh()
      this.loadArticles(true)
    },

    onSearch() {
      if (!this.data.searchEnabled) return
      wx.navigateTo({ url: '/pages/article/article-search' })
    },

    onOpen(event) {
      if (this.data.leaving) return
      const index = Number(event.currentTarget.dataset.index)
      const item = this.data.articles[index]
      if (!item) return
      wx.navigateTo({
        url: '/pages/article/article-detail?id=' + item.articleId +
          '&title=' + encodeURIComponent(item.title || '')
      })
    }
  }
})
