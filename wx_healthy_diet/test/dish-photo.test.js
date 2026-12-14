const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const placeholder = '/static/brand/qinghe.png'

function loadPhoto() {
  let component
  const previews = []
  const file = path.join(__dirname, '../components/dish-photo/dish-photo.js')
  vm.runInNewContext(fs.readFileSync(file, 'utf8'), {
    Component(value) { component = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090/' } }),
    wx: { previewImage: value => previews.push(value) }
  })
  const photo = {
    ...component.methods,
    data: { ...component.data, preview: true },
    setData(value) { Object.assign(this.data, value) }
  }
  return { photo, previews }
}

test('dish photos resolve stored upload paths, absolute links and bundled images', () => {
  const { photo } = loadPhoto()
  for (const [source, expected] of [
    [' /profile/dish.jpg ', 'http://127.0.0.1:8090/profile/dish.jpg'],
    ['profile/dish.jpg', 'http://127.0.0.1:8090/profile/dish.jpg'],
    ['https://example.test/dish.jpg', 'https://example.test/dish.jpg'],
    ['/static/illustration.png', '/static/illustration.png'],
    [' ', placeholder]
  ]) {
    photo.setSource(source)
    assert.equal(photo.data.url, expected)
  }
})

test('dish photos show a placeholder on a failed load and can preview a replacement', () => {
  const { photo, previews } = loadPhoto()
  photo.setSource('/profile/missing.jpg')
  const missing = photo.data.url
  const loadError = url => ({ currentTarget: { dataset: { url } } })
  photo.usePlaceholder(loadError(missing))
  assert.equal(photo.data.url, placeholder)
  photo.previewPhoto()
  assert.equal(previews.length, 0)

  photo.setSource('/profile/replacement.jpg')
  photo.usePlaceholder(loadError(missing))
  photo.previewPhoto()
  assert.equal(previews.length, 1)
  assert.equal(previews[0].current, 'http://127.0.0.1:8090/profile/replacement.jpg')
})
