# 健康小文章模块

## 1. 离线文章

离线文章以内置数据为主：

- `wx_healthy_diet/utils/health-articles-seed.js` 为第一数据源，`health-article-data.js` 使用 `require` 引入，不依赖代码包文件读取 API；
- `wx_healthy_diet/static/data/health-articles.json` 仅作次级兜底；
- 后端 `wx_health_article` 表提供离线文章分页与详情接口；
- 封面以数据库/种子中的 `coverImage` 为准：`scripts/sql/006-health-article-covers.sql` 按标题为 12 篇种子文章补齐 `cover_image`，迁移标记为 `health_article_cover_v1`；
- JSON 与 seed 均已写入 `/static/health/*.jpg`；`health-article-data.js` 的 `ARTICLE_COVERS` 仅作旧版 API/旧库的历史兜底。

离线内容为科普整理，正文末尾不再重复免责声明；统一由页面底部展示：

> 仅科普，不构成医疗建议。

## 2. 联网检索

后端 `com.ruoyi.jkys.article` 通过 Europe PMC REST 检索题录：

- 只取标题、作者、期刊、年份、DOI、PMID、摘要节选、来源；
- 强制 `SRC:MED`、`PUB_TYPE:"Journal Article"`、`HAS_ABSTRACT:Y`；
- 摘要截断到 500 字，不抓取全文、不存储全文、不访问付费内容；
- 原文链接优先 DOI，其次 Europe PMC 题录页；
- 不新增 Maven 依赖，不写死任何密钥。

中文检索通过 `HealthArticleQueryTranslator` 映射为「中文 OR 英文同义词」分组，保持相关度排序，不使用引用数排序。

## 3. 代理与配置

`wx_serve/ruoyi-admin/src/main/resources/application.yml`：

```yaml
health:
  article:
    brief:
      enabled: true
    search:
      enabled: true
      proxy: ${HEALTH_ARTICLE_SEARCH_PROXY:}
      timeout-ms: 4000
```

- `HEALTH_ARTICLE_SEARCH_PROXY` 为空时直连；
- 可选代理地址只通过环境变量注入，不写入仓库；
- 外部检索失败返回 HTTP 200 + `degraded=true`，前端展示本地精选；
- `brief.enabled=false` 时首页回退原资讯列表；`search.enabled=false` 时隐藏「搜期刊」入口。

## 4. 首页速览

- 组件：`wx_healthy_diet/components/health-brief/`；
- 3 张纵向长条卡片，左图右文：长边恢复为内容区全宽（682rpx），厚度压缩到 184rpx；图片固定 240rpx 宽，`aspectFill` 等比裁切、不拉伸变形，卡片纯白、32rpx 圆角、柔和弥散阴影，无粗边框；
- 标题 26rpx / 700，简介 20rpx / 400 `#7d8779`；来源与标签 19rpx / `#6b7966`（白底对比度 4.61:1，略深于需求示例 `#6f7d6a` 以保证 ≥4.5:1）；
- 文字区 `padding: 12rpx 14rpx`、`gap: 3rpx`，184rpx 卡高下保留约 4.6rpx 垂直余量；来源、分隔点和标签单行完整显示；
- 免责声明 19rpx / `#8f9789`；
- 卡片随首页自然滚动，不做组件内嵌套滚动，底部导航层级不变；
- 「换一批」触发级联动画：旧卡 0 / 250 / 500ms 依次向左滑出并淡出，新卡从右侧依次滑入，缓动 `cubic-bezier(0.25, 1, 0.5, 1)`；
- 自刷新间隔 30 秒，复用同一套级联动画；手动「换一批」会重置计时，页面隐藏时暂停，重新显示后恢复；
- 点击卡片按压缩小到 `scale(0.98)`，松手恢复；「换一批」有轻微上浮 hover；
- 点击跳转只在退场 `leaving` 阶段锁定；首屏进场、换批进场及退场结束后的 `entering` 阶段均可点击；
- 配图位于 `wx_healthy_diet/static/health/`：补水、控盐使用素材库图片，其余为同风格生成图，文件名与路径不变；
- 12 张图统一压缩为 280×280、JPEG quality 57、4:2:0、去除元数据，总量 109,681 字节（约 107.1KB）；实测 320×320 / quality 78 总量约 193KB，无法满足 ≤110KB，故在显示尺寸 240×184rpx 下选择更小尺寸；
- 主包（排除 `test`、`node_modules`）为 1,975,073 字节（约 1.88MiB，P1 样式改动后实测）；
- 接口失败或为空时读取 seed/静态 JSON，不弹错误提示。

## 5. 搜索与详情

- 搜索页支持分页加载、去重、加载更多、空态、降级、错误态；
- 首屏默认展示 3 条本地「编辑精选」，采用左图右文卡片，避免检索区下方大片空白；发起搜索后隐藏，接口失败时继续使用本地精选兜底；
- 分页去重键：`pmid → doi → title`；
- 搜索卡片与详情卡统一为纯白、28rpx 圆角、无 1rpx 边框、`0 10rpx 32rpx rgba(41, 56, 32, 0.07)` 柔和阴影；详情卡水平边距 34rpx，与搜索/首页内容区同宽 682rpx，320px 下阴影不越过视口；
- 降级横幅保留功能，圆角 20rpx、无边框、弱阴影；最近搜索 chip 保留胶囊圆角，描边改为 `#edf0e7`；
- `loadMore` 使用 `activeQuery` 快照；输入框改动但未重新检索时 `hasMore=false`，不翻旧结果；
- 详情页离线展示正文、来源、日期；在线展示题录、摘要、DOI/PMID；
- 来源链接通过 `wx.setClipboardData` 复制，不使用 `web-view` 加载全文。

## 6. 开关

小程序端：`wx_healthy_diet/config/health-article.js` 的 `enabled`。
后端端：`health.article.brief.enabled`、`health.article.search.enabled`。

## 7. 本轮 P1 验收（含 P0 基线）

- 主包（排除 `test`、`node_modules`）1,975,073 字节（P1 样式改动后实测）；`static/health` 12 张图 109,681 字节，均保留原文件名；
- 184rpx 卡高下，375px / 320px 标题 2 行、简介 2 行、meta 单行完整、无裁切；首页截图见 `docs/qa/health-article/layout-check-home-375.png`、`docs/qa/health-article/layout-check-home-320.png`；
- 搜索/详情截图见 `docs/qa/health-article/layout-check-search-375.png`、`layout-check-search-320.png`、`layout-check-detail-375.png`、`layout-check-detail-320.png`；320px 下均无横向滚动、卡片文字不裁切、阴影未被视口裁切；
- 搜索页首屏「编辑精选」截图：`docs/qa/health-article/article-search-curated-375.png`；
- 上述 375px / 320px 截图（首页、搜索、详情）均为本地等比渲染的**布局校验截图，非 DevTools 实机截图**：DevTools 375px 首页可渲染，但搜索/详情导航后页面空白（`routeDone with a webviewId ... is not found`），因此不写成真机验收；
- 006 迁移已执行：`wx_health_article` 12/12 行 `cover_image` 非空，`health_article_cover_v1` 标记存在，重复执行无报错；
- `/wxapi/article/brief` 返回 3/3 `coverImage` 非空；临时修改数据库封面后接口立即返回新路径，已恢复原值；
- `health-articles.json` 与 `health-articles-seed.js` 的 12 条封面均已同步；
- 小程序测试 48/48，后端测试 52/52。
