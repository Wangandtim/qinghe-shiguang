// 食物搜索别名归一：库内主名变更后，旧叫法仍能命中。
const FOOD_ALIASES = {
  纯牛奶: '牛奶',
  牛乳: '牛奶',
  全脂牛奶: '牛奶'
}

function normalizeFoodKeyword(value) {
  const keyword = String(value || '').trim()
  return FOOD_ALIASES[keyword] || keyword
}

module.exports = {
  normalizeFoodKeyword
}
