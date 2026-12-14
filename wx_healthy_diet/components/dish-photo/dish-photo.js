const placeholder = '/static/brand/qinghe.png'

function photoUrl(value) {
  const source = String(value || '').trim()
  if (!source) return placeholder
  if (source.startsWith('/static/') || /^https?:\/\//i.test(source)) return source
  const domain = getApp().globalData.domain.replace(/\/$/, '')
  return domain + '/' + source.replace(/^\/+/, '')
}

Component({
  options: { virtualHost: true },
  externalClasses: ['photo-class'],

  properties: {
    source: { type: String, observer: 'setSource' },
    lazyLoad: { type: Boolean, value: true },
    preview: { type: Boolean, value: false },
    label: { type: String, value: '' }
  },

  data: { url: placeholder, isPlaceholder: true },

  methods: {
    setSource(value) {
      const url = photoUrl(value)
      this.setData({ url, isPlaceholder: url === placeholder })
    },

    usePlaceholder(event) {
      if (!this.data.isPlaceholder && event.currentTarget.dataset.url === this.data.url) {
        this.setData({ url: placeholder, isPlaceholder: true })
      }
    },

    previewPhoto() {
      if (this.data.preview && !this.data.isPlaceholder) {
        wx.previewImage({ current: this.data.url, urls: [this.data.url] })
      }
    }
  }
})
