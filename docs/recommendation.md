# 推荐与分页说明

本文档记录「为你推荐 / 猜你喜欢 / 相似食物」的规则、特征权重、冷启动策略、分页约定和对外接口。推荐全部在服务端用规则 + 向量计算完成，不引入模型训练、不使用外部推荐服务。

## 1. 数据与迁移

- 新增表 `wx_user_like`，用于记录食材/菜品喜欢：

  | 字段 | 说明 |
  | --- | --- |
  | `id` | 自增主键 |
  | `user_nk` | 用户昵称（小程序当前登录标识） |
  | `item_type` | `food` 或 `dish` |
  | `item_id` | 对应食材/菜品 id |
  | `create_time` | 喜欢时间 |

- 唯一键 `uk_like (user_nk, item_type, item_id)`，同一用户重复喜欢不会产生重复行。
- 迁移脚本 `scripts/sql/009-user-like.sql`，使用 `CREATE TABLE IF NOT EXISTS`，并在 `sys_migration` 写入标记 `user_like_v1`，可重复执行。
- `wx_coll` 结构不变，食材收藏继续走旧接口；菜品喜欢只写 `wx_user_like`，不影响旧收藏页。
- 迁移脚本 `scripts/sql/010-milk-food.sql` 把重复的「纯牛奶」并入「牛奶（全脂）」，引用迁到 `food_id=4`，标记 `milk_food_v1`；前端 `utils/food-search-alias.js` 兼容「纯牛奶 / 牛乳 / 全脂牛奶」旧叫法。

## 2. 接口

| 方法 | 路径 | 参数 | 说明 |
| --- | --- | --- | --- |
| POST | `/wxapi/like/toggle` | `userNk`、`type=dish|food`、`id` | 切换喜欢，返回 `liked=true/false` |
| GET | `/wxapi/like/status` | `userNk`、`type=dish|food`、`id` | 查询是否已喜欢 |
| GET | `/wxapi/like/list` | `userNk`、`type=dish|food`、`pageNum`、`pageSize` | 喜欢列表，按 `create_time desc, id desc` |
| GET | `/wxapi/recommend/dishes/{dishId}` | `limit`（默认 6）、`userNk`（可选） | 相似菜品，排除自身与已喜欢 |
| GET | `/wxapi/recommend/dishes/for-you` | `userNk`、`pageNum`、`pageSize` | 菜品个性化推荐 |
| GET | `/wxapi/recommend/foods/for-you` | `userNk`、`pageNum`、`pageSize` | 食材个性化推荐 |
| GET | `/wxapi/recommend/similar/{foodId}` | `limit` | 原有食材相似推荐（前端已接入） |
| GET | `/wxapi/food/list` | `minNl`、`maxNl`、`pageNum`、`pageSize` | 按热量区间筛选食物（可选参数，返回结构不变） |

`for-you` 接口返回在原有 `TableDataInfo` 基础上增加 `personalized` 布尔字段：

```json
{
  "code": 200,
  "msg": "查询成功",
  "rows": [],
  "total": 0,
  "personalized": true
}
```

`personalized=true` 表示结果来自用户喜欢/收藏/记录；`false` 表示冷启动结果。前端只有 `personalized=true` 且 `rows` 非空时才渲染「为你推荐」区块。

## 3. 菜品相似度特征

`/wxapi/recommend/dishes/{dishId}` 对候选菜品逐项打分，权重合计 1.0：

| 特征 | 权重 | 计算方式 |
| --- | --- | --- |
| 餐次 `mealType` | 0.25 | 相同得 1，否则 0 |
| 烹饪方式 `cookingMethod` | 0.10 | 相同得 1，否则 0 |
| 标签 `dishTags` | 0.25 | 逗号/顿号拆分后做 Jaccard |
| 营养向量 | 0.25 | 5 维 min-max 归一化后的距离相似度 |
| 配料 `dishIngredients` | 0.15 | 去掉数量与单位后做 Jaccard |

- 标签 Jaccard：`|交集| / |并集|`，任一集合为空时记 0。
- 配料预处理：按 `, ， 、` 拆分，去掉末尾的数量、单位（克、千克、毫升、个、片、勺等），再计算 Jaccard。
- 营养向量维度：能量、蛋白质、脂肪、碳水、纤维。
- 归一化：对全部候选菜品按维度做 min-max；若某维最大值等于最小值，该维记 0。
- 距离相似度：`max(0, 1 - sqrt(mean((a_i - b_i)^2)))`，结果落在 0–1。
- 最终得分 = `0.25*同餐次 + 0.10*同做法 + 0.25*标签Jaccard + 0.25*营养相似度 + 0.15*配料Jaccard`。
- 排序固定为 `score desc, dishId asc`，同一份数据每次请求顺序稳定。
- `dishId` 不存在时返回空列表；结果排除当前菜品，传入 `userNk` 时同时排除该用户已喜欢的菜品。

## 4. 个性化与冷启动

### 4.1 菜品 `for-you`

1. 取用户 `wx_user_like(type=dish)` 的喜欢菜品作为种子。
2. 对每个候选菜品，计算它与每个种子的相似度并取平均，按 `score desc, dishId asc` 排序。
3. 排除已喜欢菜品。
4. 多样性重排（MMR 变体）：
   - 按页选择，每个候选的调整分 = `基础相似度 - 0.30 × 当前页同 mealType 已选数量`；
   - 同一 `mealType` 每页最多 2 个，先按调整分选满，再用剩余高分菜品补足页大小；
   - 每页首屏 3 个推荐中至少放入 1 个蛋白/蔬菜类菜品（优先看 `高蛋白` 标签，再看配料中的肉、蛋、奶、豆、蔬菜关键词）；不足时把最靠前的蛋白/蔬菜菜提到首位。
5. 每页使用 `pageNum/pageSize` 在内存中切片，`personalized=true`。
6. 用户没有喜欢的菜品时进入冷启动：
   - 按 `fitness_goal` 选择偏好标签：
     - 减脂（`lose` / 含「减」）：低热量、低脂、高纤维
     - 增肌（`gain` / 含「增」）：高蛋白、低脂
     - 维持或其他：低脂、高蛋白、高纤维
   - 得分 = `0.7 * 标签命中率 + 0.3 * 低热量分`，低热量分按全部菜品能量 min-max 归一化后取反。
   - 再按早餐、午餐、晚餐、加餐做轮转取样，避免同一餐次连续堆积。
   - 同样保证首屏 3 个里至少有 1 个蛋白/蔬菜类。
   - `personalized=false`，分页规则相同。

### 4.2 食材 `for-you`

1. 汇总用户 `wx_coll` 收藏与 `wx_record` 记录中的食材作为种子。
2. 复用原有食材相似度：对每个种子累加候选食材相似度作为得分，排除历史食材，按 `score desc, foodId asc` 排序。
3. 多样性重排（MMR 变体）：
   - 按页选择，每个候选的调整分 = `基础相似度 - 0.30 × 当前页同 foodType 已选数量`；
   - 同一 `foodType` 每页最多 2 个；不足页大小时用剩余高分食材补足；
   - 首屏 3 个推荐中至少放入 1 个蛋白/蔬菜类食材（`foodType` 为 2/3/4/6/7/8），不足时把最靠前的此类食材提到首位。
4. 有种子时 `personalized=true`。
5. 无种子时复用与菜品相同的目标标签 + 低热量冷启动，并按食材类型轮转，同样执行同类型单页上限和首屏蛋白/蔬菜保障，`personalized=false`。

## 5. 分页约定

- 列表页统一字段：`pageNum`、`pageSize`（10 或 20）、`total`、`finished`、`loading`、`loadingMore`、`error`。
- 首屏拉第 1 页；`onReachBottom` 拉下一页并追加，按唯一 id 去重。
- 发现页默认「分页浏览」：每页 10 条，显示上一页、下一页、当前页码和页码跳转；可一键切换为「滚动加载」。
- 分页切换只替换当前页内容，保留当前健康标签、个性化推荐区和页面其他状态；切换失败保留旧页并允许重试；切页后回到列表顶部，避免用户再滚到底部。
- 分页模式下 `onReachBottom` 不再触发加载；滚动模式下恢复追加加载。
- 切换分类、标签、搜索词时重置 `pageNum=1`、清空列表、`finished=false`。
- 使用请求序号防止旧请求覆盖新列表；失败保留旧列表并允许同页重试。
- 后端 `/wxapi/food/list`、`/wxapi/dish/list`、`/wxapi/record`、`/wxapi/coll/list` 使用 PageHelper 的 `startPage()`，返回结构不变。
- 「按热量找食物」不再依赖空的 `wx_tj`，改为请求 `/wxapi/food/list` 并传入 `minNl/maxNl`；目标热量上下浮动 10%（最小 ±30 kcal），接口仍按 `pageNum/pageSize` 分页。
- `for-you` 与 `dishes/{dishId}` 为内存分页/截断，分页参数与页面一致；`pageNum` 超出范围返回空 `rows`，`total` 仍为总数。

## 6. 前端呈现约束

- 「为你推荐」只放在发现页列表之后、footer 之前，首屏不渲染；用户上拉到底后才显示，避免挤压首屏网格。
- 发现页分页栏放在食物列表之后、「为你推荐」之前，包含「分页 / 滚动」分段切换、上一页/下一页、页码提示和跳转输入；桌面端与移动端均使用同一套点击/输入事件。
- 菜品列表底部增加「为你推荐 · 菜品」，接 `/wxapi/recommend/dishes/for-you`，同样只在 `personalized=true` 且有数据时渲染、上拉到底后显示；点击卡片进入菜品详情，「换一批」只轮换本地 3 张卡片。
- 仅当 `personalized=true` 且存在数据时渲染；未登录、无喜欢/记录、接口失败、空结果均不渲染，不保留占位或空标题。
- 每次展示 3 张紧凑横滑卡片，标题右侧「换一批」在本地轮换批次，不重新请求列表，也不重置上方分页。
- 菜品详情「猜你喜欢」使用同一套卡片样式，每批 3 个，可循环换批。
- 收藏页提供「食材 / 菜品」双 tab，分别调用 `/wxapi/coll/list` 与 `/wxapi/like/list`，独立分页。
- 所有新增区块沿用现有 health 卡片风格，不新增图片、不新增依赖。

## 7. 验收记录

- 后端测试：93/93 通过（含 like toggle/status、菜品相似度、个性化/冷启动、多样性重排、食材分页）。
- 小程序测试：94/94 通过（含分页、喜欢切换、猜你喜欢换批、相似食物、双 tab、推荐区显隐、菜品列表推荐、热量区间搜索、分页导航）。
- 发现页分页导航验证：
  - page1 → page2 内容替换且每页固定 10 条；
  - 第 1 页上一页无效，最后一页下一页无效；
  - 页码跳转 5 成功，非法页码 99/0 不发起请求并提示范围；
  - 分页失败保留旧页列表，重试仍请求目标页；
  - 滚动模式 `onReachBottom` 追加到 20 条，切回分页模式重置到第 1 页；
  - 切换健康标签后重置到第 1 页并保留分页模式。
- API 验证：
  - 菜品/食材 `page1`、`page2` 无重复 id；
  - 喜欢一道菜后 `dishes/for-you` 返回 `personalized=true` 且包含相似菜；
  - 取消喜欢后恢复 `personalized=false` 冷启动；
  - 相似菜品结果排除自身；
  - 个性化/冷启动首屏 3 个推荐中同一 `foodType`/`mealType` 不超过 2 个，且至少包含 1 个蛋白/蔬菜类；
  - `/wxapi/food/list?minNl=450&maxNl=550` 返回的食物能量全部落在区间内，按 `pageNum/pageSize` 正常分页。

## 8. 验收截图

目录：`docs/qa/recommendation/`

| 文件 | 说明 |
| --- | --- |
| `recommend-first-375.png` / `recommend-first-320.png` | 发现页首屏，无「为你推荐」 |
| `recommend-bottom-375.png` / `recommend-bottom-320.png` | 上拉到底部后出现「为你推荐」 |
| `recommend-pager-375.png` / `recommend-pager-320.png` | 发现页分页导航第 1 页 |
| `recommend-pager-page2-375.png` | 发现页分页导航第 2 页 |
| `food-list-first-375.png` / `food-list-first-320.png` | 食材列表第 1 页 |
| `food-list-more-375.png` / `food-list-more-320.png` | 食材列表加载更多后 |
| `dish-details-375.png` / `dish-details-320.png` | 菜品详情喜欢按钮 |
| `dish-details-guess-375.png` / `dish-details-guess-320.png` | 菜品详情「猜你喜欢」 |
| `dish-list-for-you-375.png` / `dish-list-for-you-320.png` | 菜品列表底部「为你推荐 · 菜品」 |
| `recommend-search-375.png` / `recommend-search-320.png` | 按热量找食物（热量区间结果） |
| `collection-food-375.png` / `collection-food-320.png` | 收藏页食材 tab |
| `collection-dish-375.png` / `collection-dish-320.png` | 收藏页菜品 tab |

Console 清单：`docs/qa/recommendation/console-audit.txt`
