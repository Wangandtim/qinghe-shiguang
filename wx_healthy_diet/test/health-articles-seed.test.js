const assert = require('node:assert/strict')
const { test } = require('node:test')

test('bundled health article seed is complete and safe to render offline', () => {
  const seed = require('../utils/health-articles-seed')
  assert.ok(Array.isArray(seed))
  assert.ok(seed.length >= 12)
  for (const item of seed) {
    assert.ok(item.articleId, 'missing articleId')
    assert.ok(item.title && item.title.length <= 200, 'bad title')
    assert.ok(item.summary && item.summary.length <= 500, 'bad summary')
    assert.ok(item.content && item.content.length > 100, 'bad content')
    assert.ok(item.sourceName && item.sourceUrl, 'missing source')
    assert.ok(item.sourceUrl.startsWith('http'), 'bad source url')
    assert.ok(item.coverImage && item.coverImage.startsWith('/static/health/'), 'missing cover')
  }
  const ids = seed.map(item => item.articleId)
  assert.equal(new Set(ids).size, ids.length, 'duplicate article ids')
})

test('local article helper works without FileSystemManager', () => {
  delete global.wx
  delete require.cache[require.resolve('../utils/health-article-data')]
  const localData = require('../utils/health-article-data')
  assert.equal(localData.list().length, 12)
  const cards = localData.pick(0, 3).map(localData.toCard)
  assert.equal(cards.length, 3)
  assert.ok(cards[0].title)
  assert.ok(cards[0].tagLine)
  assert.ok(cards[0].summary)
  assert.ok(cards[0].coverImage.startsWith('/static/health/'))
  assert.ok(localData.findById(cards[0].articleId, cards[0].title))
  const mapped = localData.toCard({ articleId: 99, title: '新增文章', summary: '简介', category: '补水', tags: '补水' })
  assert.equal(mapped.coverImage, '/static/health/water.jpg')
  const databaseCover = localData.toCard({
    articleId: 13,
    title: '旧 ID 新封面',
    summary: '简介',
    category: '高纤',
    tags: '高纤',
    coverImage: '/static/health/custom.jpg'
  })
  assert.equal(databaseCover.coverImage, '/static/health/custom.jpg')
})
