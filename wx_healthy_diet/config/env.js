// 接口域名统一在这里配置：本地开发指向本机，发布前把 PROD_DOMAIN 换成已备案的 HTTPS 域名。
var LOCAL_DOMAIN = 'http://127.0.0.1:8090'
var PROD_DOMAIN = ''

function resolveDomain() {
  var envVersion = 'develop'
  try {
    var account = wx.getAccountInfoSync && wx.getAccountInfoSync()
    envVersion = (account && account.miniProgram && account.miniProgram.envVersion) || 'develop'
  } catch (error) {
    envVersion = 'develop'
  }
  if (envVersion !== 'release') return LOCAL_DOMAIN
  if (!PROD_DOMAIN) {
    console.error('[config] 未配置生产域名：请把 config/env.js 的 PROD_DOMAIN 改为 HTTPS 域名后再发布')
    return LOCAL_DOMAIN
  }
  return PROD_DOMAIN
}

module.exports = {
  domain: resolveDomain()
}
