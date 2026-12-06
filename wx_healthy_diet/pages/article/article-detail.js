const app = getApp()
const config = require('../../config/health-article')
const localData = require('../../utils/health-article-data')

Page({
  data: {
    article: null,
    isOnline: false,
    loading: false,
    error: '',
    kicker: '',
    dateLabel: '',
    canCollapse: false,
    abstractExpanded: false,
    hasAbstract: true,
    disclaimer: '仅科普，不构成医疗建议；如有健康问题请咨询医生。'
  },

  onLoad(options) {
    this.articleId = options.id || ''
    this.articleTitle = options.title || ''
    if (options.online === '1' && options.key) {
      this.loadOnline(options.key)
      return
    }
    this.loadOffline(this.articleId, this.articleTitle)
  },

  loadOnline(key) {
    const item = wx.getStorageSync('healthArticleOnline:' + decodeURIComponent(key))
    if (!item || !item.title) {
      this.setData({ error: '检索题录已失效，请返回重新检索' })
      return
    }
    const abstract = item.abstract || ''
    this.setData({
      article: item,
      isOnline: true,
      kicker: item.source === 'Europe PMC' ? '期刊题录 · Europe PMC' : '本地精选',
      dateLabel: '',
      canCollapse: abstract.length > 180,
      abstractExpanded: false,
      hasAbstract: abstract.trim().length > 0,
      error: '',
      loading: false
    })
  },

  loadOffline(id, title) {
    if (!id) {
      this.setData({ error: '缺少文章参数' })
      return
    }
    this.setData({ loading: true, error: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/article/' + id,
      method: 'GET',
      timeout: config.requestTimeout,
      success: res => {
        if (res.statusCode === 200 && res.data.code === 200 && res.data.data &&
            String(res.data.data.content || '').trim()) {
          const article = res.data.data
          this.setData({
            article,
            isOnline: false,
            kicker: '离线精选',
            dateLabel: formatDate(article.publishDate || article.createTime),
            canCollapse: false,
            abstractExpanded: true,
            hasAbstract: true,
            error: ''
          })
        } else {
          this.useLocal(id, title)
        }
      },
      fail: () => this.useLocal(id, title),
      complete: () => this.setData({ loading: false })
    })
  },

  useLocal(id, title) {
    const item = localData.findById(id, title)
    if (item) {
      this.setData({
        article: item,
        isOnline: false,
        kicker: '离线精选',
        dateLabel: formatDate(item.publishDate || item.createTime),
        canCollapse: false,
        abstractExpanded: true,
        hasAbstract: true,
        error: ''
      })
    } else {
      this.setData({ article: null, error: '文章暂不可用，请稍后重试' })
    }
  },

  copyLink() {
    const article = this.data.article
    if (!article) return
    const url = this.data.isOnline ? (article.url || article.sourceUrl) : article.sourceUrl
    if (!url) {
      wx.showToast({ title: '该文章暂无来源链接', icon: 'none' })
      return
    }
    wx.setClipboardData({
      data: url,
      success: () => wx.showToast({ title: '链接已复制', icon: 'none' }),
      fail: () => wx.showToast({ title: '复制失败，请长按链接手动复制', icon: 'none' })
    })
  },

  toggleAbstract() {
    this.setData({ abstractExpanded: !this.data.abstractExpanded })
  },

  retry() {
    if (this.data.isOnline) {
      this.setData({ error: '请返回检索页重新选择文章' })
      return
    }
    this.loadOffline(this.articleId, this.articleTitle)
  }
})

function formatDate(value) {
  if (!value) return ''
  if (typeof value === 'number') {
    const date = new Date(value)
    if (!isNaN(date.getTime())) {
      return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
    }
  }
  const text = String(value)
  const matched = text.match(/\d{4}-\d{2}-\d{2}/)
  if (matched) return matched[0]
  const parsed = new Date(text)
  if (!isNaN(parsed.getTime())) {
    return `${parsed.getFullYear()}-${pad(parsed.getMonth() + 1)}-${pad(parsed.getDate())}`
  }
  return text
}

function pad(value) {
  return value < 10 ? '0' + value : String(value)
}
