const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

global.wx = {
  getFileSystemManager() {
    return {
      readFileSync(filePath, encoding) {
        return fs.readFileSync(path.join(__dirname, '..', filePath.replace(/^\//, '')), encoding)
      }
    }
  }
}

function loadPage(file) {
  let page
  const requests = []
  const navigations = []
  const storage = new Map()
  const clipboard = []
  const toasts = []
  const config = require('../config/health-article')
  const localData = require('../utils/health-article-data')
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      request(options) { requests.push(options) },
      navigateTo(options) { navigations.push(options.url) },
      getStorageSync(key) { return storage.get(key) },
      setStorageSync(key, value) { storage.set(key, value) },
      setClipboardData(options) { clipboard.push(options.data); if (options.success) options.success() },
      showToast(options) { toasts.push(options.title) }
    },
    require(request) {
      if (request === '../../config/health-article') return config
      if (request === '../../utils/health-article-data') return localData
      throw new Error('unexpected require ' + request)
    },
    decodeURIComponent, encodeURIComponent, Date, console
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'pages', file + '.js'), 'utf8'), context)
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, navigations, storage, clipboard, toasts }
}

test('article detail loads an online item from storage', () => {
  const { page, storage } = loadPage('article/article-detail')
  storage.set('healthArticleOnline:key1', {
    title: 'Diet and health',
    authors: 'Zhang A et al.',
    journal: 'Lancet',
    pubYear: '2024',
    doi: '10.1000/xyz',
    pmid: '123',
    url: 'https://doi.org/10.1000/xyz',
    abstract: 'Short abstract.',
    source: 'Europe PMC'
  })
  page.onLoad({ online: '1', key: 'key1' })
  assert.equal(page.data.isOnline, true)
  assert.equal(page.data.article.title, 'Diet and health')
  assert.equal(page.data.article.abstract, 'Short abstract.')
})

test('article detail loads offline data and falls back to bundled JSON', () => {
  const { page, requests } = loadPage('article/article-detail')
  page.onLoad({ id: '13' })
  assert.equal(requests.length, 1)
  requests[0].success({ statusCode: 200, data: { code: 200, data: { articleId: 13, title: 'API 文章', content: 'API 正文' } } })
  requests[0].complete()
  assert.equal(page.data.article.title, 'API 文章')
  assert.equal(page.data.isOnline, false)

  const fallback = loadPage('article/article-detail')
  fallback.page.onLoad({ id: '13' })
  fallback.requests[0].fail({ errMsg: 'request:fail' })
  fallback.requests[0].complete()
  assert.equal(fallback.page.data.article.articleId, 13)
  assert.equal(fallback.page.data.isOnline, false)
  assert.equal(fallback.page.data.dateLabel, '2026-11-04')
})

test('article detail folds long online abstracts', () => {
  const { page, storage } = loadPage('article/article-detail')
  storage.set('healthArticleOnline:key2', {
    title: 'A long abstract',
    source: 'Europe PMC',
    journal: 'Lancet',
    abstract: 'A'.repeat(300),
    url: 'https://doi.org/10.1000/xyz'
  })
  page.onLoad({ online: '1', key: 'key2' })
  assert.equal(page.data.canCollapse, true)
  assert.equal(page.data.abstractExpanded, false)
  page.toggleAbstract()
  assert.equal(page.data.abstractExpanded, true)
})

test('article detail copies the source link and shows a toast', () => {
  const { page, clipboard, toasts } = loadPage('article/article-detail')
  page.data.article = { sourceUrl: 'https://www.cnsoc.org/' }
  page.copyLink()
  assert.equal(clipboard[0], 'https://www.cnsoc.org/')
  assert.equal(toasts[0], '链接已复制')
})

test('article search requires two characters before searching and renders results', () => {
  const { page, requests } = loadPage('article/article-search')
  page.onInput({ detail: { value: 'a' } })
  assert.equal(page.data.canSearch, false)
  page.search()
  assert.equal(page.data.error, '检索词长度需在 2–60 个字符之间')
  assert.equal(requests.length, 0)

  page.onInput({ detail: { value: 'nutrition' } })
  assert.equal(page.data.canSearch, true)
  page.search()
  assert.equal(requests.length, 1)
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/article/search')
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        degraded: false,
        fromCache: false,
        items: [{ title: 'Diet and health', abstract: 'Short abstract.', source: 'Europe PMC' }]
      }
    }
  })
  requests[0].complete()
  assert.equal(page.data.items.length, 1)
  assert.equal(page.data.items[0].title, 'Diet and health')
  assert.equal(page.data.items[0].coverImage.indexOf('/static/health/') === 0, true)
})

test('article search falls back to local articles and shows a degraded banner when the request fails', () => {
  const { page, requests } = loadPage('article/article-search')
  page.setData({ q: 'nutrition' })
  page.search()
  requests[0].fail({ errMsg: 'request:fail' })
  requests[0].complete()
  assert.equal(page.data.items.length, 3)
  assert.equal(page.data.items[0].badge, '本地精选')
  assert.equal(page.data.error, '')
  assert.equal(page.data.degraded, true)
  assert.equal(page.data.degradedMessage, '联网检索暂不可用，已展示本地精选')
  assert.equal(page.data.localSelection, true)
})

test('article search shows an empty state when the API returns no items', () => {
  const { page, requests } = loadPage('article/article-search')
  page.setData({ q: 'nutrition' })
  page.search()
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { degraded: false, items: [] } }
  })
  requests[0].complete()
  assert.equal(page.data.items.length, 0)
  assert.equal(page.data.error, '')
  assert.equal(page.data.degraded, false)
})

test('article search shows a degraded banner and can switch to local selection', () => {
  const { page, requests } = loadPage('article/article-search')
  page.setData({ q: 'nutrition' })
  page.search()
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        degraded: true,
        message: '联网检索暂不可用，已展示本地精选',
        items: [{ title: '本地文章', source: '中国营养学会', abstract: '摘要' }]
      }
    }
  })
  requests[0].complete()
  assert.equal(page.data.degraded, true)
  assert.equal(page.data.degradedMessage, '联网检索暂不可用，已展示本地精选')
  assert.equal(page.data.items.length, 1)
  page.loadLocalSelection()
  assert.equal(page.data.items.length, 3)
  assert.equal(page.data.degraded, false)
})

test('article search shows curated articles on first load', () => {
  const { page } = loadPage('article/article-search')
  page.onLoad()
  assert.equal(page.data.searched, false)
  assert.equal(page.data.localSelection, true)
  assert.equal(page.data.items.length, 3)
  assert.equal(page.data.items[0].badge, '本地精选')
  assert.equal(page.data.items[0].title.length > 0, true)
  assert.equal(page.data.items[0].coverImage.indexOf('/static/health/') === 0, true)
})

test('article search keeps at most five recent queries', () => {
  const { page, storage } = loadPage('article/article-search')
  page.onLoad()
  for (const q of ['one', 'two', 'three', 'four', 'five', 'six', 'one']) {
    page.addRecent(q)
  }
  assert.equal(page.data.recent.length, 5)
  assert.equal(page.data.recent[0], 'one')
  assert.equal(page.data.recent[4], 'three')
  assert.equal(storage.get('healthArticleRecentSearches').length, 5)
})

test('article search paginates, appends, dedupes and stops when hasMore is false', () => {
  const { page, requests } = loadPage('article/article-search')
  page.setData({ q: 'nutrition' })
  page.search()
  const first = Array.from({ length: 10 }, (_, index) => ({
    pmid: String(index + 1),
    title: 'Title ' + index,
    abstract: 'Abstract ' + index,
    source: 'Europe PMC'
  }))
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { degraded: false, hasMore: true, items: first } }
  })
  requests[0].complete()
  assert.equal(page.data.items.length, 10)
  assert.equal(page.data.hasMore, true)

  page.onReachBottom()
  assert.equal(requests.length, 2)
  assert.equal(requests[1].data.pageNum, 2)
  assert.equal(requests[1].data.pageSize, 10)

  requests[1].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        degraded: false,
        hasMore: false,
        items: [
          { pmid: '1', title: 'Duplicate', abstract: 'dup', source: 'Europe PMC' },
          { pmid: '11', title: 'New item', abstract: 'new', source: 'Europe PMC' }
        ]
      }
    }
  })
  requests[1].complete()
  assert.equal(page.data.items.length, 11)
  assert.equal(page.data.items[10].title, 'New item')
  assert.equal(new Set(page.data.items.map(item => item.key)).size, 11)
  assert.equal(page.data.hasMore, false)

  page.onReachBottom()
  assert.equal(requests.length, 2)
})

test('editing the query before searching stops pagination and keeps the active query snapshot', () => {
  const { page, requests } = loadPage('article/article-search')
  page.setData({ q: 'nutrition' })
  page.search()
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        degraded: false,
        hasMore: true,
        items: Array.from({ length: 10 }, (_, index) => ({
          pmid: String(index + 1),
          title: 'Title ' + index,
          abstract: 'Abstract ' + index,
          source: 'Europe PMC'
        }))
      }
    }
  })
  requests[0].complete()
  page.onInput({ detail: { value: 'sleep' } })
  assert.equal(page.data.hasMore, false)
  page.onReachBottom()
  assert.equal(requests.length, 1)

  // 即使外部把 hasMore 重新置为 true，loadMore 也必须继续翻“上次真正检索过”的 nutrition
  page.setData({ hasMore: true })
  page.onReachBottom()
  assert.equal(requests.length, 2)
  assert.equal(requests[1].data.q, 'nutrition')
  assert.equal(requests[1].data.pageNum, 2)
})

test('article search load-more failure keeps the existing list and offers retry', () => {
  const { page, requests } = loadPage('article/article-search')
  page.setData({ q: 'nutrition' })
  page.search()
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        degraded: false,
        hasMore: true,
        items: [{ pmid: '1', title: 'First', abstract: 'a', source: 'Europe PMC' }]
      }
    }
  })
  requests[0].complete()
  page.onReachBottom()
  requests[1].fail({ errMsg: 'request:fail' })
  requests[1].complete()
  assert.equal(page.data.items.length, 1)
  assert.equal(page.data.error, '')
  assert.equal(page.data.loadMoreError, '加载更多失败，点击重试')
})

test('degraded search does not request another page', () => {
  const { page, requests } = loadPage('article/article-search')
  page.showError()
  assert.equal(page.data.degraded, true)
  assert.equal(page.data.hasMore, false)
  page.onReachBottom()
  assert.equal(requests.length, 0)
})

test('article detail falls back to seed when offline content is empty', () => {
  const { page, requests } = loadPage('article/article-detail')
  page.onLoad({ id: '13' })
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { articleId: 13, title: 'Empty content', content: '' } }
  })
  requests[0].complete()
  assert.equal(page.data.article.articleId, 13)
  assert.ok(page.data.article.content)
  assert.equal(page.data.isOnline, false)
})

test('online article without abstract shows an empty-abstract fallback', () => {
  const { page, storage } = loadPage('article/article-detail')
  storage.set('healthArticleOnline:noabs', {
    title: 'No abstract',
    source: 'Europe PMC',
    journal: 'Lancet',
    abstract: '',
    url: 'https://doi.org/10.1000/xyz'
  })
  page.onLoad({ online: '1', key: 'noabs' })
  assert.equal(page.data.hasAbstract, false)
  assert.equal(page.data.canCollapse, false)
  assert.equal(page.data.article.title, 'No abstract')
})

test('article detail copy without a source link shows a toast', () => {
  const { page, toasts } = loadPage('article/article-detail')
  page.data.article = {}
  page.copyLink()
  assert.equal(toasts[0], '该文章暂无来源链接')
})

test('article search stores the selected online item and opens the shared detail page', () => {
  const { page, storage, navigations } = loadPage('article/article-search')
  page.setData({
    items: [{
      title: 'Diet and health',
      authors: 'Zhang A et al.',
      journal: 'Lancet',
      pubYear: '2024',
      doi: '10.1000/xyz',
      pmid: '123',
      url: 'https://doi.org/10.1000/xyz',
      abstract: 'Short abstract.',
      source: 'Europe PMC'
    }]
  })
  page.openItem({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(storage.size, 1)
  assert.ok(navigations[0].startsWith('/pages/article/article-detail?online=1&key='))
})
