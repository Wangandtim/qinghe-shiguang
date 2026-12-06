# 今日三餐推荐

> 范围：菜品页「今日三餐 · 为你搭配」、个人信息页资料补齐、后端 `/wxapi/meal/*`。
> 本文只描述本次新增的三餐模块；不涉及原有菜品接口、健康标签、推荐算法、文章检索和 `wx_diet_plan`。

## 1. 身份与数据边界

- 当前用 `userNk`（微信昵称）关联 `wx_userinfo`，属于**演示级身份**，不是鉴权。
- 后续接入 token/userId 后，应把 `userNk` 替换为服务端可信用户标识；本次不新增鉴权。
- 不修改 `wx_dish`、`wx_food` 数据结构；菜品图片直接使用已有 `dish_pic`，不新增小程序包内图片。
- `wx_diet_plan` 是旧表，本模块不复用、不修改。

## 2. 资料字段（007 迁移）

`scripts/sql/007-user-profile-v2.sql` 为 `wx_userinfo` 新增：

| 字段 | 类型 | 说明 |
|---|---|---|
| `activity_level` | varchar(16) | sedentary/light/moderate/active/very_active |
| `fitness_goal` | varchar(16) | lose/maintain/gain |
| `diet_preferences` | varchar(255) | 逗号分隔：vegetarian,no_seafood,no_beef,no_pork,no_egg_dairy,no_peanut_nut |

- 迁移标记：`user_profile_v2`。
- 脚本逐列检查 `information_schema`，重复执行不报错；接入 `scripts/migrate-material.js`。
- 现有 `青禾体验同学`（男，1996-01-01，172cm/60kg）的活动量/目标通过个人信息页/接口显式补齐后用于本地验收；迁移脚本本身不硬改用户资料。
- **目标体重字段未纳入 MVP**，避免用户填写后不影响计算；后续如需要，应明确作为减脂速率参考并单独设计。

活动量选项（页面必须显式选择，不设默认值）：

| code | 文案 | 系数 |
|---|---|---|
| sedentary | 久坐（几乎不运动） | 1.2 |
| light | 轻度（每周1-3次） | 1.375 |
| moderate | 中度（每周3-5次） | 1.55 |
| active | 高强度（每周6-7次） | 1.725 |
| very_active | 极高强度（每天2次训练/重体力劳动） | 1.9 |

目标选项：减脂（lose）/ 维持（maintain）/ 增肌（gain）。

忌口 code：

| code | 页面文案 | 过滤关键词（按 `dish_ingredients`） |
|---|---|---|
| vegetarian | 素食 | 猪/牛羊/羊/鸭/鹅/鱼/虾/蟹/贝/排骨/五花/肉丝/肉末/鸡胸/鸡腿/鸡翅/鸡爪/鸡丁/鸡肉/鸡块/培根/火腿/香肠等；**不排除鸡蛋/奶类** |
| no_seafood | 不吃海鲜 | 鱼/虾/蟹/贝/蛤蜊/鱿鱼/海参/鲈鱼/草鱼/鲫鱼/鲤鱼/鲢鱼/鳙鱼/鳜鱼/黄鳝/扇贝/河蟹/基围虾/虾仁；海带/紫菜保留 |
| no_beef | 不吃牛肉 | 牛腩/牛肉/牛里脊/牛排/牛腱（不匹配牛奶） |
| no_pork | 不吃猪肉 | 猪/排骨/五花/猪蹄/猪肝/猪里脊/猪瘦肉/猪小排 |
| no_egg_dairy | 不吃蛋奶 | 蛋/牛奶/酸奶/奶酪/黄油/炼乳/奶粉 |
| no_peanut_nut | 不吃花生坚果 | 花生/核桃/杏仁/腰果/榛子/芝麻/南瓜子/葵花子/板栗/开心果/松子 |

> 注意：忌口过滤按配料字面命中；`花生油` 会命中 `no_peanut_nut`，这是有意遵循“命中即排除”的保守策略。角色判断会忽略烹调油，避免把 `蒜蓉西兰花`（含花生油）误判成蛋白菜。

### 2.1 008 晚餐 6 道 + 午餐 2 道

`scripts/sql/008-dinner-and-lunch-fiber.sql`，标记 `dinner_dishes_v1` / `lunch_fiber_v1`，只插入 8 行，不改现有 51 道。

| # | 菜名 | 餐次 | 基础份 | kcal | 克数 | 蛋白/脂肪/碳水/纤维 | 图片 |
|---|---|---|---|---|---|---|---|
| 52 | 黑椒香煎鸡胸 | 晚餐 | 鸡胸肉80g、橄榄油10g、黑胡椒2g | 184 | 92g | 20.0 / 11.6 / 0.8 / 0 | food 9 鸡胸肉 |
| 53 | 虾仁蒸蛋 | 晚餐 | 虾仁55g、鸡蛋55g、芝麻油8g | 258 | 118g | 18.8 / 13.3 / 16.7 / 0 | food 182 虾仁 |
| 54 | 藜麦糙米饭 | 晚餐 | 藜麦60g、糙米20g、水 | 300 | 170g | 5.0 / 1.0 / 70.0 / 3.5 | food 89 藜麦 |
| 55 | 黑米杂粮饭 | 晚餐 | 黑米60g、糙米20g、水 | 290 | 165g | 4.5 / 1.0 / 67.5 / 2.5 | food 85 黑米 |
| 56 | 陈醋拌木耳 | 晚餐 | 木耳200g、陈醋10g、芝麻油5g | 150 | 215g | 4.5 / 9.5 / 12.0 / 6.5 | food 123 木耳 |
| 57 | 白灼芥蓝 | 晚餐 | 芥蓝250g、芝麻油9g、蒜5g | 141 | 264g | 7.5 / 9.0 / 10.0 / 8.75 | food 103 芥蓝 |
| 60 | 白灼菠菜 | 午餐 | 菠菜200g、芝麻油5g | 101 | 205g | 6.0 / 5.0 / 8.0 / 4.0 | food 14 菠菜 |
| 61 | 白灼西兰花 | 午餐 | 西兰花200g、芝麻油5g | 99 | 205g | 8.0 / 5.0 / 8.0 / 6.0 | food 8 西兰花 |

- 每道菜 `gram/kcal/蛋白/脂肪/碳水/纤维` 均来自基础份，`dish_nl/dbz/zf/ts/qw` 由整份反算 per100g；单测 `DinnerDishDataTest` 断言 `总 kcal ≈ weight × nl/100`、宏量素同理。
- 52 的图 369×368，72rpx 缩略图够用，详情页大图可能偏糊；55 的图 342KB，仅后端 upload，不进包。
- 所有图片均为现有 `wx_food` 文件，当前 51 道 `dish_pic` 未使用；不新增小程序包图片。

## 3. 营养计算

### 3.1 BMR / TDEE

Mifflin-St Jeor：

```text
男：BMR = 10×体重kg + 6.25×身高cm − 5×年龄 + 5
女：BMR = 10×体重kg + 6.25×身高cm − 5×年龄 − 161
TDEE = BMR × 活动系数
```

### 3.2 目标热量

| 目标 | 规则 |
|---|---|
| lose | `TDEE − min(500, TDEE×20%)`，且不低于 `max(BMR, 男1500/女1200)` |
| maintain | TDEE |
| gain | TDEE + 250（200–300 区间取中值） |
| BMI<18.5 且选择减脂 | 强制按 maintain 计算，note 提示 |
| BMI≥28 且选择减脂 | 允许减脂，note 提示“请结合医生建议”，不做医疗承诺 |

BMI 分级：<18.5 偏瘦；18.5–23.9 正常；24–27.9 超重；≥28 肥胖。

### 3.3 宏量素与纤维

| 项目 | 规则 |
|---|---|
| 蛋白质 | lose/gain 1.6g/kg，maintain 1.2g/kg；上限 2.0g/kg |
| 脂肪 | 目标热量 27%（25–30% 取中值） |
| 碳水 | `(目标热量 − 4×蛋白 − 9×脂肪) ÷ 4` |
| 纤维 | 男 30g / 女 25g |

高体重/低热量导致碳水为负时：脂肪降到 20%，蛋白质受剩余热量限制，再反算碳水。

### 3.4 取整顺序（必须按此顺序）

1. 热量取整到 10kcal；
2. 蛋白质、脂肪取整到 1g；
3. 用剩余热量反算碳水：`round((kcal − 4P − 9F)/4)`；
4. 单测断言 `|4P + 9F + 4C − kcal| ≤ 10`。

示例用户（男，30 岁，172cm/60kg，中度活动，维持）：

```text
BMR = 10×60 + 6.25×172 − 5×30 + 5 = 1530
TDEE = 1530 × 1.55 = 2371.5 → 目标 2370
蛋白 = 1.2×60 = 72g → 288kcal
脂肪 = 2370×27% ÷ 9 = 71.1 → 71g → 639kcal
碳水 = (2370 − 288 − 639) ÷ 4 = 360.75 → 361g
校验：4×72 + 9×71 + 4×361 = 2371，误差 1kcal
目标：2370kcal / 蛋白 72g / 脂肪 71g / 碳水 361g / 纤维 30g
```

### 3.5 三餐分配

| 餐次 | 占比 | 时间 |
|---|---|---|
| 早餐 | 28% | 07:00–09:00 |
| 午餐 | 40% | 11:30–13:30 |
| 晚餐 | 32% | 17:30–19:30 |

- 早餐/午餐取整到 10kcal；晚餐 = 总目标 − 早餐 − 午餐，保证三餐合计 100%。
- 每餐目标宏量素按同比例拆分，晚餐用剩余值兜底。

## 4. 选餐算法

### 4.1 角色标签

每道菜按菜名 + 配料打三类轻量标签（一道菜可多标签）：

| 角色 | 关键词示例 |
|---|---|
| 主食重 | 粥/饭/面/馒头/包子/饼/玉米/红薯/山药/燕麦/小米/米粉/粉丝/荞麦/挂面/小麦粉/马铃薯/土豆/芋头/紫薯/藜麦/全麦/面包 |
| 蛋白丰富 | 蛋/奶/酸奶/豆浆/豆腐/豆干/千张/腐竹/肉/鱼/虾/蟹/贝/蛤蜊/鱿鱼/海参/鸡/鸭/鹅/牛/羊/猪/排骨/五花/火腿/培根/香肠/坚果/花生/核桃/杏仁/腰果/榛子/芝麻 |
| 果蔬 | 蔬菜/菜/瓜/茄/椒/菇/菌/木耳/海带/紫菜/萝卜/白菜/菠菜/西兰花/豆角/芹菜/韭菜/洋葱/番茄/苹果/香蕉/草莓/水果/沙拉/胡萝卜/冬瓜/南瓜/苦瓜/秋葵/莲藕/竹笋/芦笋/生菜/黄瓜/青椒/茄子 |

> 角色判断会先移除烹调油（花生油/芝麻油/橄榄油/菜籽油/玉米油/大豆油/葵花籽油/黄油），避免蔬菜因花生油被误判为蛋白菜。

组合约束：

- 早餐：至少 1 个主食重，至少 1 个蛋白丰富或果蔬，且不能两个都是主食重；
- 午餐/晚餐：至少 1 个蛋白丰富，至少 1 个主食重或果蔬，且不能两个都是主食重或两个都是蛋白丰富；
- 同分时惩罚“两菜同烹饪方式”（两个炒菜/两个粥）。

### 4.2 候选与组合

| 餐次 | 主池 | 配池 | 组合 |
|---|---|---|---|
| 早餐 | 早餐 10 道 | 早餐 10 道 | 2–3 道：1 主食 + 蛋白/果蔬 |
| 午餐 | 午餐 32 道（30+2 高纤） | 午餐 32 道 | 优先 3 道：1 主食 + 1 蛋白 + 1 蔬菜 |
| 晚餐 | 晚餐 11 道（5+6） | 晚餐 11 道 + 加餐 6 道 | 优先 3 道：1 主食 + 1 蛋白 + 1 蔬菜 |

- 每道菜允许 **0.6–1.2 份**，步进 0.05；`grams/kcal/蛋白/脂肪/碳水/纤维` 全部按份量重算，API 返回实际克数和 `portion`。
- 加餐项在晚餐卡片上标记为“配菜”，不作为晚餐主菜。
- 晚餐不再固定提示；仅当实际 `<650kcal` 时写“晚餐实际低于650kcal，建议补充晚餐菜”。
- 严格角色规则无可行组合时启用 A1：午餐/晚餐允许最多 2 个蛋白菜，重新做全天优化，页面不额外提示。
- 不拿午餐菜冒充晚餐。

### 4.3 评分与全天优化

每餐先按原评分生成 top10：

```text
score = 0.45×kcalDev + 0.25×proteinDev + 0.15×fatDev
      + 0.10×carbDev + 0.05×fiberDev
      + 范围惩罚 + 同烹饪方式惩罚 + 2道菜惩罚
```

- 热量/蛋白/脂肪/碳水超出 ±15%、纤维低于 80% 时加范围惩罚，避免选出“热量对了但宏量素离谱”的组合；
- 份量搜索：先 0.2 步进粗搜，取每组最优；对每餐 top50 组合再做 0.05 步进细搜；最终每餐 top10。
- 全天遍历 `10×10×10=1000`：
  1. 优先 `全天热量 ±10%` 且 `纤维 ≥80%`；
  2. 其次蛋白/脂肪/碳水 ±15%；
  3. 加权分数 `0.35×kcalDev + 0.20×fiberDev + 0.15×proteinDev + 0.15×fatDev + 0.15×carbDev`；
  4. 禁止跨餐重复菜品。
- 达不到时选最接近，API `note` 写“受餐品库限制，实际与目标存在偏差”；前端每日合计同时用橙色/红色展示。
- 忌口过滤和全天不重复是硬约束，不因降级而违反。

### 4.4 稳定性与换一换

- 种子：`hash(userNk + date + nonce)`；同用户、同日期、同 nonce 稳定；换 nonce 从 top5 中重选。
- `daily` 的“换一套”传新 nonce，替换三餐。
- `swap` 的“换一换”传 `mealType + nonce + excludeDishIds + keepDishIds + keepPortions`：
  - `excludeDishIds` 避免换回当前菜；
  - `keepDishIds/keepPortions` 固定另外两餐的菜品和份量；
  - 后端用固定两餐 + 目标餐 top10 重算全天最优，只返回单餐，前端合并并重算每日合计。

### 4.5 资料缺失

必填：性别、生日、身高、体重、活动量、目标。

缺失时返回：

```json
{
  "profileComplete": false,
  "missingFields": ["activityLevel", "fitnessGoal"],
  "targets": null,
  "meals": []
}
```

- 不做默认活动量/目标猜测，不生成假餐单；
- 前端菜品页只在 `profileComplete=true && meals.length===3` 时显示三餐块；否则不显示任何引导、占位或骨架；
- 引导只放在“我的 → 个人信息”页面顶部一行小字。

## 5. 接口

### 5.1 `GET /wxapi/meal/daily`

参数：

| 参数 | 必填 | 说明 |
|---|---|---|
| `userNk` | 是 | 用户昵称，中文必须 URL 编码 |
| `date` | 否 | `yyyy-MM-dd`；不传默认 Asia/Shanghai 当天；格式错误返回 400 |
| `nonce` | 否 | 换一套用；最长 64 字符 |

示例（2026-11 实测，60kg 男维持）：

```http
GET /wxapi/meal/daily?userNk=%E9%9D%92%E7%A6%BE%E9%A4%90%E5%8D%95%E9%AA%8C%E6%94%B6&date=2026-11-04&nonce=
```

```json
{
  "code": 200,
  "data": {
    "profileComplete": true,
    "missingFields": [],
    "profile": {
      "nickName": "青禾餐单验收",
      "sex": "男",
      "age": 30,
      "height": 172.0,
      "weight": 60.0,
      "bmi": 20.3,
      "bmiLevel": "正常",
      "activityLabel": "中度（每周3-5次）",
      "goalLabel": "维持",
      "preferences": []
    },
    "targets": { "kcal": 2370, "protein": 72, "fat": 71, "carb": 361, "fiber": 30 },
    "meals": [
      {
        "mealType": "早餐", "label": "早餐", "time": "07:00-09:00", "targetKcal": 660,
        "dishes": [
          { "dishId": 5, "name": "番茄鸡蛋面", "portion": 1.0, "grams": 315.0, "kcal": 430 },
          { "dishId": 7, "name": "酸奶水果杯", "portion": 1.2, "grams": 300.0, "kcal": 230 }
        ],
        "actual": { "kcal": 660, "protein": 23.0, "fat": 14.9, "carb": 111.0, "fiber": 2.4 },
        "note": ""
      },
      {
        "mealType": "午餐", "label": "午餐", "time": "11:30-13:30", "targetKcal": 950,
        "dishes": [
          { "dishId": 17, "name": "回锅肉", "portion": 0.8 },
          { "dishId": 35, "name": "杂粮饭", "portion": 1.2 },
          { "dishId": 60, "name": "白灼菠菜", "portion": 1.2 }
        ],
        "actual": { "kcal": 916, "protein": 29.3, "fat": 31.4, "carb": 132.4, "fiber": 8.5 },
        "note": ""
      },
      {
        "mealType": "晚餐", "label": "晚餐", "time": "17:30-19:30", "targetKcal": 760,
        "dishes": [
          { "dishId": 55, "name": "黑米杂粮饭", "portion": 1.2, "grams": 198.0, "roleLabel": "主菜" },
          { "dishId": 48, "name": "坚果酸奶", "portion": 1.15, "grams": 190.0, "roleLabel": "配菜" },
          { "dishId": 57, "name": "白灼芥蓝", "portion": 1.1, "grams": 290.0, "roleLabel": "配菜" }
        ],
        "actual": { "kcal": 759, "protein": 21.2, "fat": 25.0, "carb": 117.8, "fiber": 14.1 },
        "note": ""
      }
    ],
    "note": "估算值，不构成医疗建议"
  }
}
```

> 实测全天合计 **2335kcal / P73.5 / F71.3 / C361.2 / 纤维25.0**；热量−1.5%、蛋白+2.1%、脂肪+0.4%、碳水+0.1%，纤维为目标的83.3%，全部在验收区间；晚餐 759kcal。  
> 菜品营养字段（蛋白/脂肪/碳水/纤维/图片）在真实响应中完整返回；上例为紧凑展示。
### 5.2 `GET /wxapi/meal/swap`

参数：`userNk`、`date`、`mealType`（早餐/午餐/晚餐）、`nonce`、`excludeDishIds`、`keepDishIds`、`keepPortions`。

```http
GET /wxapi/meal/swap?userNk=%E9%9D%92%E7%A6%BE%E9%A4%90%E5%8D%95%E9%AA%8C%E6%94%B6&date=2026-11-04&mealType=%E5%8D%88%E9%A4%90&nonce=swapx&excludeDishIds=17,35,60&keepDishIds=5,7,55,48,57&keepPortions=1.0,1.2,1.2,1.15,1.1
```

```json
{
  "code": 200,
  "data": {
    "mealType": "午餐",
    "label": "午餐",
    "time": "11:30-13:30",
    "targetKcal": 950,
    "target": { "kcal": 950, "protein": 29, "fat": 28, "carb": 144, "fiber": 12 },
    "dishes": [
      { "dishId": 32, "name": "蛋炒饭", "portion": 1.2 },
      { "dishId": 27, "name": "干煸豆角", "portion": 1.05 },
      { "dishId": 61, "name": "白灼西兰花", "portion": 1.15 }
    ],
    "actual": { "kcal": 699, "protein": 29.1, "fat": 32.0, "carb": 79.6, "fiber": 12.7 },
    "note": ""
  }
}
```

- `excludeDishIds` 避免换回当前菜；`keepDishIds/keepPortions` 固定另外两餐。
- 前端合并后 **必须重算每日合计**：该示例合并后 2118kcal / P73.3 / F71.9 / C308.4 / 纤维29.2；热量 −10.6% 会在每日合计区显示橙色偏差，不隐藏。
- 失败或返回空菜品时前端保留旧餐。
## 6. 页面行为

### 6.1 菜品页（收起态）

- 三餐块插入 `dish-list.wxml` 的 `page-subtitle` 之后、`filter-tabs` 之前，整块约 **482rpx**（375 下 241px，320 下 206px）；
- 只有 `profileComplete=true && meals.length===3` 渲染；没有 `meal-guide`、skeleton、占位 view、`min-height` 或 `margin-bottom`；
- 未登录 / 资料不全 / daily 失败：`mealPlan=null`，页面视觉与改造前一致（标题后直接接筛选 tab）；
- `onShow` 拉取 daily，与现有 `getDishList` 并行，不阻塞菜品列表；
- 收起态结构：
  - 标题行「今日三餐 · 为你搭配」+「换一套」；
  - 资料/汇总行：`172cm · 60kg · 30岁 · 中度 · 维持` + `2335/2370kcal`；
  - 3 行餐次，每行 96rpx：`早餐 660kcal`、最多 3 个菜名（超出显示 `等 N 道`）、`换一换 ›`；
  - 底部「查看完整搭配 →」；
- 整行/资料行/底部入口点击进 `meal-detail`；「换一换」「换一套」使用 `catchtap` 阻止冒泡；
- 收起态不再展示目标 chips、5 格每日合计、每餐 5 条营养条；
- swap 合并后重算每日合计与收起态行文案，不沿用旧 summary。

### 6.2 三餐详情页

- 新增 `pages/dish/meal-detail/meal-detail`，已注册 `app.json`；
- 入口：菜品页餐次行、资料行、「查看完整搭配」，传 `date + nonce`；
- 顶部返回 + 标题「今日三餐」；资料行 + 每日合计 5 项（热量/蛋白/脂肪/碳水/纤维，ok/warn/bad 状态色）；
- 三餐完整卡：菜品图、名称、实际 `grams`、`kcal`；每餐 5 项指标 + 自定义 `detail-bar`；每餐 `note`；点击菜品跳 `dish-details`；
- 单餐「换一换」、底部「换一套」；换完刷新每日合计；失败 toast，不白屏；
- daily/swap 成功后写 `app.globalData.mealPlanCache`，换餐后置 `mealPlanDirty=true`；菜品页 `onShow` 在 dirty 时使用缓存，否则重新拉 daily，保证返回后与详情页一致；
- 未登录 / 资料不全 / 请求失败：显示「重试」「去完善个人资料」「返回菜品列表」按钮，无白屏。


### 6.3 个人信息页

- 新增活动量 picker、目标 picker、忌口多选 chip；
- 活动量/目标必须显式选择，无默认值；
- 校验性别、生日（18–70）、身高（120–220cm）、体重（30–200kg）、活动量、目标；
- 保存 POST `/wxapi/userinfo/wxAdd`，成功 toast + 返回；
- 页面顶部一行小字提示“补齐活动量和目标后，菜品页会生成专属三餐”；
- 页面底部预留 padding，固定保存按钮不遮挡忌口 chip（375/320 截图已校验）；
- 菜品页不承担资料引导。

## 7. 数据缺口与后续

- 008 已补 6 道晚餐 + 2 道午餐高纤：晚餐从 5 道增至 11 道，午餐从 30 道增至 32 道。
- 晚餐 3 道 + 份量系数可落入 646–874kcal / P19.5–26.5 / F19.5–26.5 / C98.6–133 / 纤维≥8；实测 60kg 男维持晚餐 759kcal。
- 52 的图 369×368，72rpx 缩略图够用，详情页大图可能偏糊，接受；55 的图 342KB 只在后端 upload，不占包。
- 目标体重字段暂未纳入 MVP；后续如启用，应作为减脂速率参考，不直接改目标热量，并写清用途。
- 高蛋白用户启用 A1：严格规则无可行组合时允许午餐/晚餐 2 个蛋白菜，重新做全天优化，页面不额外提示。

## 8. 验收结果

- 后端 **80/80**、小程序 **70/70** 通过；新增 4 个收起态测试、2 个分包结构/路由测试、1 个新账号语义测试、1 个全量静态路由审计测试。
- 60kg 男维持：daily 合计 **2335kcal / P73.5 / F71.3 / C361.2 / 纤维25.0**；目标 2370/72/71/361/30；热量−1.5%、蛋白+2.1%、脂肪+0.4%、碳水+0.1%，全部在验收区间；纤维 83.3%（≥24g）；晚餐 759kcal。
- 多用户矩阵（实际 daily 合计）：
  - 45kg 女维持：1605 / 53.5 / 48.0 / 250.9 / 23.5；
  - 75kg 男减脂：2110 / 112.2 / 65.2 / 281.9 / 26.2；
  - 90kg 男减脂：2372 / 134.5 / 70.6 / 313.3 / 28.5；
  - BMI<18.5：1689 / 56.0 / 50.7 / 264.0 / 23.0，note 提示已按维持；
  - 增肌：2509 / 96.0 / 77.2 / 372.4 / 30.0。
- 同 nonce 稳定；换 nonce 至少一餐变化；swap 只返回单餐，`excludeDishIds` 不换回当前菜，`keepDishIds/keepPortions` 固定另外两餐。
- 回归：低脂 122、高蛋白 61、高纤维 29、低GI 45；dish total 51 + 8 新菜 = 59。
- 收起态高度（浏览器等比渲染实测）：375 下 `.meal-plan` **241px（482rpx）**，320 下 **205.6px（482rpx）**；`filter-tabs` 起点 375=403px / 320=350px，菜品网格起点 375=457px / 320=397px，均在前 1–2 屏；375/320 `scrollWidth == clientWidth`。
- 分包：`package-analysis` 普通分包，`pages/diet-analysis` + `components/ec-canvas`；主包 **974,514 字节（0.929MB）≤1.0MB**，分包 **1,039,674 字节（0.992MB）≤1.1MB**，总 2,014,188 字节；主包已无 `components/ec-canvas`，ec-canvas 只在分包内一份。
- DevTools 现场状态栏 **Errors 0、Warnings 124、问题面板 0**；124 为历史累计，新增会话捕获 3 条 warning 均来自现有 ec-canvas：`wx.getSystemInfoSync deprecated`、`开发者强制使用旧canvas`、`建议基础库≥2.9.0`；另有 HTTP 图片 warning（本地 http 后端）。本次分包移动、新账号、路由修改、测试代码新增 **0 个 warning/error**。
- 原有 51 道 `wx_dish` 数据未改；008 新增 8 道后 `/wxapi/dish/list` total 为 59（预期数据增长），food 四个 healthTag 仍为 122/61/29/45。

## 9. 截图

- 菜品页收起态：`docs/qa/daily-meal/compact-375.png`、`docs/qa/daily-meal/compact-320.png`
- 三餐详情页：`docs/qa/daily-meal/meal-detail-375.png`（DevTools 真机模拟器）、`docs/qa/daily-meal/meal-detail-320.png`（本地等比渲染）
- 空态（无餐单块、无占位）：`docs/qa/daily-meal/compact-empty-375.png`（DevTools）、`docs/qa/daily-meal/compact-empty-320.png`（本地等比）
- dish-details 缺参（改造前 / 改造后）：`docs/qa/daily-meal/dish-details-missing-id-before-375.png`、`docs/qa/daily-meal/dish-details-missing-fixed-375.png`
- 发现页白屏（修复前 / 修复后）：`docs/qa/daily-meal/recommend-white-before-375.png`、`docs/qa/daily-meal/recommend-fixed-375.png`
- 个人信息页（新字段 + 保存按钮不遮挡）：`docs/qa/daily-meal/personal-information-375.png`、`docs/qa/daily-meal/personal-information-320.png`
- 分包饮食分析页：`docs/qa/daily-meal/analysis-375.png`（DevTools，真实分包图表）、`docs/qa/daily-meal/analysis-320.png`（本地等比渲染，同一 echarts 配置/数据）
- 新账号语义：`docs/qa/daily-meal/new-account-empty-375.png`（无 wx_userinfo）、`docs/qa/daily-meal/new-account-null-profile-375.png`（three fields NULL）、`docs/qa/daily-meal/new-account-complete-375.png`（补齐后三餐态）
- 主包回归：`docs/qa/daily-meal/home-after-subpackage-375.png`、`docs/qa/daily-meal/discover-after-subpackage-375.png`
- Console/问题面板导出：`docs/qa/daily-meal/console-audit.txt`（Errors 0 / 问题 0 / 124 历史 warning 逐条解释）
- 收起态/详情页/分析页 320 截图为本地等比渲染的**布局校验截图**；375 详情页、空态、分析页、新账号和主包回归为 DevTools 模拟器截图，已如实标注。320 下 `scrollWidth == clientWidth`，无横向滚动和裁切。

## 10. 白屏复现路径与修复结果

| # | 路径 | 路由 / 页面栈 | 白屏现象 | Console | Network |
|---|---|---|---|---|---|
| 4 | 底部「发现」tab | `pages/recommend/recommend`，栈只有该页 | 整页全白，无按钮 | `Page "pages/recommend/recommend" has not been registered yet.`；上游 `module 'components/ec-canvas/echarts.js' is not defined`、`wx-canvas.js is not defined` | 页面 JS 未注册，未发出 `/wxapi/food/list` |
| 3 | dish-details 缺 `id` | `pages/dish/dish-list/dish-list` → `pages/dish/dish-details/dish-details` | 大面积白底，仅“缺少餐品参数”，无按钮 | 无 | 无 `/wxapi/dish/{id}` 请求 |
| 1 | 发现 →「今天吃什么」→ dish-list | `pages/dish/dish-list/dish-list` | 正常，非白屏 | 仅 HTTP 图片 warning | `/wxapi/dish/list`、`/wxapi/meal/daily` 正常 |
| 2 | dish-list 三餐行 → 详情 | 改造前无 meal-detail 路由 | 点卡片空白区无反应；点具体菜品行进 `dish-details?id=xx` | 无 | 无 |

**根因与修复：**

1. `ec-canvas` 被 `packOptions.ignore` 排除，但 `diet-analysis` 实际 `import echarts` 并注册 `ec-canvas`；模拟器模块缺失导致 appservice 报错、`recommend` 页面未注册，整页白屏。
   - 修复：先恢复 `components/ec-canvas` 打包，发现页恢复；本轮再把 `diet-analysis + ec-canvas` 整体移入 `package-analysis` 普通分包，主包不再包含 ec-canvas，也不再需要 ignore。
2. 预览项目 `appid` 曾为 `touristappid`，DevTools 弹“更改 AppID 失败 touristappid”。
   - 修复：预览项目使用可用 AppID，`urlCheck=false`，HTTP 后端请求正常。
3. `dish-details` 缺参时按钮被 `wx:if="{{dishId}}"` 隐藏，`retry()` 直接 return。
   - 修复：任何缺参/失败/不存在都显示「返回菜品列表」；有 `dishId` 时额外显示「重新加载」；返回失败 fallback `redirectTo` 菜品列表。
4. 发现页「今天吃什么」文案 `51 道` → `59 道`。
5. `app.json` tabBar 与 `custom-tab-bar/index.js` 的 5 个路径逐项一致，未发现路径不一致；白屏不是 tabBar 路径导致。

> 若你遇到的白屏入口不在这两条路径，请继续提供具体入口截图，我再按实际路径排查，不靠猜改。

## 11. 分包、账号语义与路由审计

### 11.1 分包

- `app.json` 增加普通分包：
  ```json
  "subPackages": [{
    "root": "package-analysis",
    "pages": ["pages/diet-analysis/diet-analysis"]
  }]
  ```
- `diet-analysis.js` 改为 `../../components/ec-canvas/echarts`；
- `diet-analysis.json` 改为 `"ec-canvas": "../../components/ec-canvas/ec-canvas"`；
- 唯一入口 `diet-record.js goToStatistics` 改为 `/package-analysis/pages/diet-analysis/diet-analysis`；
- 主包删除旧 `pages/diet-record/diet-analysis` 与 `components/ec-canvas`；
- 不建独立分包，`cu-custom` 等全局组件继续可用；未默认配置 preloadRule。

### 11.2 新账号 NULL 语义

- `wx_userinfo` 表三字段默认 NULL；insert mapper 仅在三字段非 null 时写入，不存在 moderate/maintain 默认值。
- 临时验收账号 `wx_user`：`nickName=新账号验收`、`openId=accept-new-user-v1`；
- 第一步不建 `wx_userinfo`：daily `profileComplete=false`、`missingFields` 非空、`meals=[]`，菜品页无三餐块、无占位；
- 第二步插入 `wx_userinfo`，只填昵称/性别/生日/身高/体重，`activity_level/fitness_goal/diet_preferences` 全部 NULL：daily 仍 `profileComplete=false`；
- 第三步仅更新 `activity_level='moderate'`、`fitness_goal='maintain'`：daily 返回 3 餐，菜品页出现收起态三餐块；
- 验收后删除临时 `wx_userinfo` 与 `wx_user`，`user_id=6` 演示账号保持 172/60/1996/moderate/maintain 未动。

### 11.3 路由审计

- 扫描 `navigateTo`、`redirectTo`、`reLaunch`、`switchTab`、`<navigator url>` 共 20 条静态路由；
- 修复前唯一的未注册路由是 `/pages/ai-chat/ai-chat`，对应 `goToAIChat` 无 WXML 入口且页面文件不存在，已删除该方法；
- 修复后主包 + 分包注册路由 **0 条缺失**；自动化测试 `all static navigation routes are registered in main package or subpackages` 持续校验。

> 免责声明：以上为估算值，依据 Mifflin-St Jeor 公式与《中国居民膳食指南(2022)》思路，仅供参考，不构成医疗建议。

