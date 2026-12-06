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

function loadComponent() {
  let component
  const requests = []
  const navigations = []
  const timers = new Map()
  let timerId = 0
  const config = require('../config/health-article')
  const localData = require('../utils/health-article-data')
  const context = {
    Component(value) { component = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      request(options) { requests.push(options) },
      navigateTo(options) { navigations.push(options.url) }
    },
    require(request) {
      if (request === '../../config/health-article') return config
      if (request === '../../utils/health-article-data') return localData
      throw new Error('unexpected require ' + request)
    },
    setTimeout(fn, ms) { const id = ++timerId; timers.set(id, { fn, ms }); return id },
    clearTimeout(id) { timers.delete(id) },
    Date, console, encodeURIComponent
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../components/health-brief/health-brief.js'), 'utf8'), context)
  const instance = {
    data: JSON.parse(JSON.stringify(component.data)),
    ...component.methods,
    setData(value, callback) { Object.assign(this.data, value); if (callback) callback() }
  }
  instance.attached = () => component.lifetimes.attached.call(instance)
  instance.detached = () => component.lifetimes.detached.call(instance)
  instance.pageHide = () => component.pageLifetimes.hide.call(instance)
  instance.pageShow = () => component.pageLifetimes.show.call(instance)
  function nextTimer() {
    let entry = null
    for (const candidate of timers.entries()) {
      if (!entry || candidate[1].ms < entry[1].ms) entry = candidate
    }
    assert.ok(entry, 'expected a pending timer')
    timers.delete(entry[0])
    entry[1].fn()
    return entry[1].ms
  }
  return { instance, requests, navigations, timers, nextTimer }
}

function card(id, title, source, tags, summary) {
  return {
    articleId: id,
    title,
    sourceName: source,
    tags,
    summary
  }
}

test('health brief renders long local cards immediately and fetches the brief API', () => {
  const { instance, requests, nextTimer } = loadComponent()
  instance.attached()
  assert.equal(instance.data.enabled, true)
  assert.equal(instance.data.articles.length, 3)
  assert.equal(instance.data.fallback, true)
  assert.equal(instance.data.entering, true)
  assert.ok(instance.data.articles[0].summary)
  assert.ok(instance.data.articles[0].coverImage.indexOf('/static/health/') === 0)
  const localCover = instance.prepare([{ ...card(13, '本地封面', 'WHO', '控糖', '简介'), category: '控糖', coverImage: '/static/health/grain.jpg' }])[0]
  const serverCover = instance.prepare([{ ...card(99, '管理端封面', 'WHO', '控糖', '简介'), category: '控糖', coverImage: '/profile/upload/cover.jpg' }])[0]
  assert.equal(localCover.coverImage, '/static/health/grain.jpg')
  assert.equal(serverCover.coverImage, 'http://127.0.0.1:8090/profile/upload/cover.jpg')
  assert.equal(requests.length, 2)
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/article/brief')
  assert.equal(requests[0].data.limit, 3)
  assert.ok(requests[0].data.nonce)
  assert.equal(requests[1].url, 'http://127.0.0.1:8090/wxapi/article/config')
  assert.equal(nextTimer(), 40)
  assert.equal(instance.data.entering, false)
})

test('brief API swap slides out then cascades the new cards in', () => {
  const { instance, requests, nextTimer } = loadComponent()
  instance.attached()
  nextTimer()
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      data: [
        card(101, '控糖文章', 'WHO', '控糖,通用', '先吃菜再吃主食'),
        card(102, '纤维文章', '中国营养学会', '高纤,通用', '循序渐进增加纤维'),
        card(103, '蛋白文章', '膳食指南', '蛋白,通用', '三餐都要有蛋白')
      ]
    }
  })
  requests[0].complete()
  assert.equal(instance.data.leaving, true)
  assert.equal(instance.data.animating, true)
  assert.ok(instance.data.articles[0].title !== '控糖文章')
  assert.equal(nextTimer(), 900)
  assert.equal(instance.data.articles[0].title, '控糖文章')
  assert.equal(instance.data.articles[0].tagLine, '控糖 · 通用')
  assert.equal(instance.data.articles[0].summary, '先吃菜再吃主食')
  assert.equal(instance.data.fallback, false)
  assert.equal(instance.data.leaving, false)
  assert.equal(instance.data.entering, true)
  assert.equal(nextTimer(), 40)
  assert.equal(instance.data.entering, false)
  assert.equal(nextTimer(), 920)
  assert.equal(instance.data.animating, false)
})

test('brief failure and empty response keep the local fallback and rotate it', () => {
  const { instance, requests, nextTimer } = loadComponent()
  instance.attached()
  nextTimer()
  requests[0].fail({ errMsg: 'request:fail' })
  requests[0].complete()
  assert.equal(instance.data.articles.length, 3)
  assert.equal(instance.data.fallback, true)
  assert.equal(instance.data.leaving, true)
  assert.equal(nextTimer(), 900)
  assert.equal(nextTimer(), 40)
  assert.equal(nextTimer(), 920)
  const before = instance.data.articles.map(item => item.articleId).join(',')

  instance.onRefresh()
  assert.notEqual(requests[2].data.nonce, requests[0].data.nonce)
  requests[2].success({ statusCode: 200, data: { code: 200, data: [] } })
  requests[2].complete()
  assert.equal(instance.data.fallback, true)
  assert.equal(nextTimer(), 900)
  assert.notEqual(instance.data.articles.map(item => item.articleId).join(','), before)
  assert.equal(instance.data.entering, true)
  assert.equal(nextTimer(), 40)
  assert.equal(nextTimer(), 920)
  assert.equal(instance.data.animating, false)
})

test('backend brief switch off falls back to the original information list', () => {
  const { instance, requests, timers } = loadComponent()
  instance.attached()
  requests[1].success({
    statusCode: 200,
    data: { code: 200, data: { briefEnabled: false, searchEnabled: false } }
  })
  assert.equal(instance.data.legacyMode, true)
  assert.equal(instance.data.searchEnabled, false)
  assert.equal(instance.data.articles.length, 0)
  assert.equal(timers.size, 0)
  assert.equal(requests[2].url, 'http://127.0.0.1:8090/wxapi/infomation/list')
  requests[2].success({
    statusCode: 200,
    data: { code: 200, rows: [{ recordId: 59 }, { recordId: 60 }, { recordId: 61 }] }
  })
  assert.equal(instance.data.legacyArticles.length, 3)
})

test('search switch off hides the journal entry', () => {
  const { instance, requests, navigations } = loadComponent()
  instance.attached()
  requests[1].success({
    statusCode: 200,
    data: { code: 200, data: { briefEnabled: true, searchEnabled: false } }
  })
  assert.equal(instance.data.searchEnabled, false)
  instance.onSearch()
  assert.equal(navigations.length, 0)
})

test('cards are not tappable while sliding and navigate after the animation', () => {
  const { instance, navigations, requests, nextTimer } = loadComponent()
  instance.attached()
  nextTimer()
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: [card(8, '测试文章', 'WHO', '通用', '一段简介')] }
  })
  requests[0].complete()
  instance.onOpen({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(navigations.length, 0)
  nextTimer()
  nextTimer()
  nextTimer()
  instance.onOpen({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(navigations[0], '/pages/article/article-detail?id=8&title=' + encodeURIComponent('测试文章'))
  instance.onSearch()
  assert.equal(navigations[1], '/pages/article/article-search')
})

test('cards stay tappable during entering but are locked while leaving', () => {
  const { instance, navigations, requests, nextTimer } = loadComponent()
  instance.attached()
  instance.onOpen({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(navigations.length, 1)
  nextTimer()
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: [card(8, '测试文章', 'WHO', '通用', '一段简介')] }
  })
  requests[0].complete()
  assert.equal(instance.data.leaving, true)
  instance.onOpen({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(navigations.length, 1)
  assert.equal(nextTimer(), 900)
  assert.equal(instance.data.leaving, false)
  assert.equal(instance.data.entering, true)
  instance.onOpen({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(navigations.length, 2)
  assert.equal(navigations[1], '/pages/article/article-detail?id=8&title=' + encodeURIComponent('测试文章'))
})

test('auto refresh reuses the staggered swap and reschedules itself', () => {
  const { instance, requests, nextTimer } = loadComponent()
  instance.attached()
  nextTimer()
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      data: [
        card(1, '首屏文章一', 'WHO', '通用', '简介一'),
        card(2, '首屏文章二', '中国营养学会', '高纤', '简介二'),
        card(3, '首屏文章三', '膳食指南', '蛋白', '简介三')
      ]
    }
  })
  requests[0].complete()
  nextTimer()
  nextTimer()
  nextTimer()
  assert.equal(instance.data.animating, false)

  assert.equal(nextTimer(), 30000)
  assert.equal(requests[2].url, 'http://127.0.0.1:8090/wxapi/article/brief')
  assert.notEqual(requests[2].data.nonce, requests[0].data.nonce)
  assert.equal(instance.data.loading, true)
  requests[2].success({
    statusCode: 200,
    data: { code: 200, data: [card(9, '自动刷新文章', 'WHO', '通用', '自动刷新简介')] }
  })
  requests[2].complete()
  assert.equal(instance.data.leaving, true)
  assert.equal(nextTimer(), 900)
  assert.equal(instance.data.articles[0].title, '自动刷新文章')
  assert.equal(instance.data.entering, true)
  nextTimer()
  nextTimer()
  assert.equal(instance.data.animating, false)
  assert.equal(nextTimer(), 30000)
})

test('page hide pauses auto refresh and detach clears all timers', () => {
  const { instance, timers } = loadComponent()
  instance.attached()
  assert.equal(timers.size, 2)
  instance.pageHide()
  assert.equal(timers.size, 1)
  instance.pageShow()
  assert.equal(timers.size, 2)
  instance.detached()
  assert.equal(timers.size, 0)
})
