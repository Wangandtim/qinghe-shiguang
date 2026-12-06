Component({
  data: {
    selected: 0,
    list: [
      { path: '/pages/index/index', text: '首页', icon: 'house' },
      { path: '/pages/diet-record/diet-record/diet-record', text: '饮食日记', icon: 'notebook-pen' },
      { path: '/pages/recommend/recommend', text: '发现', icon: 'sprout' },
      { path: '/pages/bbs/bbs/bbs', text: '食友圈', icon: 'messages-square' },
      { path: '/pages/mine/mine/mine', text: '我的', icon: 'user-round' }
    ]
  },
  lifetimes: { attached() { this.syncSelected() } },
  pageLifetimes: { show() { this.syncSelected() } },
  methods: {
    syncSelected() {
      const pages = getCurrentPages()
      const current = pages[pages.length - 1]
      if (!current) return
      const selected = this.data.list.findIndex(item => item.path === '/' + current.route)
      if (selected >= 0) this.setData({ selected })
    },
    switchTab(event) {
      const index = Number(event.currentTarget.dataset.index)
      const item = this.data.list[index]
      if (!item || index === this.data.selected) return
      wx.switchTab({ url: item.path, success: () => this.setData({ selected: index }) })
    }
  }
})
