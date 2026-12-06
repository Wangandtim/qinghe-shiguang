// 代码包内 JSON 在真机上无法稳定通过 FileSystemManager 读取，离线兜底改为内置 JS 模块。
let local = []
try {
  local = require('./health-articles-seed')
} catch (error) {
  local = []
}
if (!Array.isArray(local) || !local.length) {
  // 次级兜底：个别工具链仍能读取代码包文件时再尝试一次。
  try {
    if (typeof wx !== 'undefined' && wx.getFileSystemManager) {
      local = JSON.parse(wx.getFileSystemManager().readFileSync('/static/data/health-articles.json', 'utf8'))
    }
  } catch (error) {
    local = []
  }
}
if (!Array.isArray(local)) {
  local = []
}

function list() {
  return local
}

function pick(offset, limit) {
  if (!local.length) return []
  const start = ((offset || 0) % local.length + local.length) % local.length
  const result = []
  for (let i = 0; i < limit; i++) {
    result.push(local[(start + i) % local.length])
  }
  return result
}

function findById(id, title) {
  const safeTitle = decode(title)
  return local.find(item => String(item.articleId) === String(id)) ||
    local.find(item => String(item.sort) === String(id)) ||
    (safeTitle ? local.find(item => item.title === safeTitle) : null) ||
    null
}

// 历史兜底：新数据以数据库/种子里的 item.coverImage 为准，这里只兼容旧版 API 或旧库。
const ARTICLE_COVERS = {
  13: '/static/health/grain.jpg',
  14: '/static/health/fiber.jpg',
  15: '/static/health/protein.jpg',
  16: '/static/health/walk.jpg',
  17: '/static/health/salt.jpg',
  18: '/static/health/breakfast.jpg',
  19: '/static/health/gut.jpg',
  20: '/static/health/water.jpg',
  21: '/static/health/sleep.jpg',
  22: '/static/health/alcohol.jpg',
  23: '/static/health/caffeine.jpg',
  24: '/static/health/nuts.jpg'
}

const CATEGORY_COVERS = {
  控糖: '/static/health/grain.jpg',
  高纤: '/static/health/fiber.jpg',
  蛋白: '/static/health/protein.jpg',
  减脂: '/static/health/walk.jpg',
  控盐: '/static/health/salt.jpg',
  早餐: '/static/health/breakfast.jpg',
  肠道: '/static/health/gut.jpg',
  补水: '/static/health/water.jpg',
  体重: '/static/health/sleep.jpg',
  睡眠: '/static/health/sleep.jpg',
  酒精: '/static/health/alcohol.jpg',
  咖啡因: '/static/health/caffeine.jpg',
  坚果: '/static/health/nuts.jpg'
}

function coverFor(item) {
  const cover = String(item.coverImage || '').trim()
  if (cover && cover !== 'NULL') return cover
  return ARTICLE_COVERS[item.articleId] || CATEGORY_COVERS[item.category] || '/static/health/fiber.jpg'
}

function summaryLine(value) {
  const text = String(value || '').replace(/\s+/g, ' ').trim()
  return text.length > 70 ? text.slice(0, 70) + '…' : text
}

function toCard(item) {
  return {
    articleId: item.articleId,
    title: item.title,
    summary: summaryLine(item.summary),
    coverImage: coverFor(item),
    sourceName: item.sourceName,
    tagLine: tagLine(item.tags, item.category)
  }
}

function toSearchItem(item) {
  return {
    title: item.title,
    authors: '青禾食光',
    journal: '离线精选',
    pubYear: '',
    doi: '',
    pmid: '',
    url: item.sourceUrl,
    abstract: item.summary,
    source: item.sourceName,
    coverImage: coverFor(item)
  }
}

function tagLine(tags, category) {
  const values = String(tags || '').split(',').map(value => value.trim()).filter(Boolean)
  return values.length ? values.slice(0, 2).join(' · ') : (category || '')
}

function decode(value) {
  if (!value) return ''
  try {
    return decodeURIComponent(value)
  } catch (error) {
    return value
  }
}

module.exports = {
  list,
  pick,
  findById,
  toCard,
  toSearchItem
}
