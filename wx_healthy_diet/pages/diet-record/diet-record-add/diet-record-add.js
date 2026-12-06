const app = getApp()
const alias = require('../../../utils/food-search-alias')

const QUICK_WEIGHTS = [100, 150, 200, 250]

Page({
  data: {
    domain: app.globalData.domain,
    swList: [],
    recentFoods: [],
    frequentFoods: [],
    recommendFoods: [],
    searchValue: '',
    searched: false,
    searching: false,
    suggestLoading: false,
    searchError: '',
    showInput: false,
    selectedFood: null,
    foodWeight: '100',
    quickWeights: QUICK_WEIGHTS,
    inputFocus: false
  },

  onLoad() {
    this.recordRaw = []
    this.recommendRaw = []
    this.loadSuggestions()
  },

  onUnload() {
    if (this.searchTimer) clearTimeout(this.searchTimer)
  },

  loadSuggestions() {
    const nickName = wx.getStorageSync('nickName')
    this.suggestPending = nickName ? 2 : 1
    this.setData({ suggestLoading: true })
    this.loadRecommendFoods()
    if (nickName) {
      this.loadRecordFoods(nickName)
    } else {
      this.setData({ recentFoods: [], frequentFoods: [] })
    }
  },

  loadRecordFoods(nickName) {
    wx.request({
      url: app.globalData.domain + '/wxapi/record/wxAllList',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      // 只取最近 200 条用于“最近吃过/常吃”，避免记录越攒越多时整表拉取
      data: { pr: nickName, pageNum: 1, pageSize: 200 },
      success: res => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          const rows = res.data.rows || []
          this.recordRaw = rows
          this.buildRecordSuggestions(rows)
        }
        this.finishSuggestion()
      },
      fail: () => this.finishSuggestion()
    })
  },

  loadRecommendFoods() {
    wx.request({
      url: app.globalData.domain + '/wxapi/food/list',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: { pageNum: 1, pageSize: 8 },
      success: res => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          this.recommendRaw = res.data.rows || []
          this.applyRecommendFoods()
        }
        this.finishSuggestion()
      },
      fail: () => this.finishSuggestion()
    })
  },

  finishSuggestion() {
    this.suggestPending = Math.max(0, (this.suggestPending || 1) - 1)
    if (this.suggestPending === 0) {
      this.setData({ suggestLoading: false })
    }
  },

  buildRecordSuggestions(rows) {
    const foodKey = item => String(item.foodId || item.foodName || '')
    const recent = []
    const seen = new Set()
    // 接口按时间倒序返回，从头往后取即为最近吃过
    for (let index = 0; index < rows.length && recent.length < 4; index += 1) {
      const item = rows[index]
      const key = foodKey(item)
      if (!key || seen.has(key)) continue
      seen.add(key)
      recent.push(item)
    }

    const counts = {}
    const templates = {}
    rows.forEach(item => {
      const key = foodKey(item)
      if (!key) return
      counts[key] = (counts[key] || 0) + 1
      templates[key] = item
    })
    const frequent = Object.keys(counts)
      .filter(key => !seen.has(key))
      .sort((a, b) => counts[b] - counts[a])
      .slice(0, 4)
      .map(key => templates[key])

    this.setData({ recentFoods: recent, frequentFoods: frequent })
    this.applyRecommendFoods()
  },

  applyRecommendFoods() {
    const hidden = new Set(
      this.data.recentFoods.concat(this.data.frequentFoods).map(item => String(item.foodId || item.foodName || ''))
    )
    const recommend = this.recommendRaw
      .filter(item => !hidden.has(String(item.foodId || item.foodName || '')))
      .slice(0, 6)
    this.setData({ recommendFoods: recommend })
  },

  getSearchBoxValue(event) {
    const value = event.detail.value
    this.setData({ searchValue: value })
    if (this.searchTimer) clearTimeout(this.searchTimer)
    if (!value.trim()) {
      this.setData({ searched: false, searching: false, swList: [], searchError: '' })
      return
    }
    this.searchTimer = setTimeout(() => this.onSearch(), 350)
  },

  onSearch() {
    const raw = String(this.data.searchValue || '').trim()
    const keyword = alias.normalizeFoodKeyword(raw)
    if (!keyword) {
      wx.showToast({ title: '请输入食物名称', icon: 'none' })
      return
    }
    const seq = (this.searchSeq || 0) + 1
    this.searchSeq = seq
    this.setData({ searched: true, searching: true, swList: [], searchError: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/food/wxAllList',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: { foodName: keyword },
      success: res => {
        if (seq !== this.searchSeq) return
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          this.setData({ swList: res.data.rows || [] })
        } else {
          this.setData({ searchError: '搜索失败，请稍后重试' })
        }
      },
      fail: () => {
        if (seq === this.searchSeq) {
          this.setData({ searchError: '搜索失败，请稍后重试' })
        }
      },
      complete: () => {
        if (seq === this.searchSeq) this.setData({ searching: false })
      }
    })
  },

  openPortion(event) {
    const foodId = event.currentTarget.dataset.foodId
    const all = this.data.recentFoods
      .concat(this.data.frequentFoods)
      .concat(this.data.recommendFoods)
      .concat(this.data.swList)
    const selected = all.find(item =>
      String(item.foodId) === String(foodId) || (!item.foodId && item.foodName === foodId)
    )
    if (!selected) return
    this.setData({
      showInput: true,
      selectedFood: selected,
      foodWeight: '100',
      inputFocus: false
    })
  },

  selectWeight(event) {
    const weight = event.currentTarget.dataset.weight
    this.setData({ foodWeight: String(weight) })
  },

  getWeightInput(event) {
    this.setData({ foodWeight: event.detail.value })
  },

  onSubmit() {
    const selectedItem = this.data.selectedFood
    const weight = Number(this.data.foodWeight)
    const nickname = wx.getStorageSync('nickName')
    if (!nickname || nickname.trim() === '') {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    if (!selectedItem || !weight || weight <= 0) {
      wx.showToast({ title: '请输入有效重量', icon: 'none' })
      return
    }
    wx.request({
      url: app.globalData.domain + '/wxapi/record',
      method: 'POST',
      header: {
        'content-type': 'application/json'
      },
      data: {
        foodId: selectedItem.foodId,
        foodPic: selectedItem.foodPic,
        foodName: selectedItem.foodName,
        foodNl: selectedItem.foodNl,
        foodZl: weight + '克',
        foodDbz: selectedItem.foodDbz,
        foodZf: selectedItem.foodZf,
        foodTs: selectedItem.foodTs,
        foodQw: selectedItem.foodQw,
        foodGi: selectedItem.foodGi,
        foodGl: selectedItem.foodGl,
        foodType: selectedItem.foodType,
        foodSpType: selectedItem.foodSpType,
        foodTjType: selectedItem.foodTjType,
        pr: nickname
      },
      success: res => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          wx.showToast({ title: '已记录', icon: 'success' })
          this.rememberFood(selectedItem)
          this.setData({ showInput: false, selectedFood: null, foodWeight: '' })
        } else {
          wx.showToast({ title: '添加失败', icon: 'none' })
        }
      },
      fail: () => wx.showToast({ title: '添加失败', icon: 'none' })
    })
  },

  rememberFood(food) {
    const key = String(food.foodId || food.foodName || '')
    const recent = [food].concat(
      this.data.recentFoods.filter(item => String(item.foodId || item.foodName || '') !== key)
    ).slice(0, 4)
    const recommend = this.data.recommendFoods.filter(
      item => String(item.foodId || item.foodName || '') !== key
    )
    this.setData({ recentFoods: recent, recommendFoods: recommend })
  },

  hideModal() {
    this.setData({ showInput: false, selectedFood: null, foodWeight: '' })
  },

  onInputFocus() {
    this.setData({ inputFocus: true })
  },

  onInputBlur() {
    this.setData({ inputFocus: false })
  }
})
