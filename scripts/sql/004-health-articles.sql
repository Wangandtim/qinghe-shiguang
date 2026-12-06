-- 青禾食光 · 健康小文章（离线策展 + 期刊检索入口）
-- 幂等迁移：只创建新表、插入缺失的离线文章并写 health_articles_v1 标记。
-- 不修改 wx_infomation / wx_food / wx_dish 等既有业务表。
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `wx_health_article` (
  `article_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `summary` varchar(500) NOT NULL DEFAULT '' COMMENT '卡片摘要',
  `content` text COMMENT '正文（原创科普整理）',
  `category` varchar(32) DEFAULT NULL COMMENT '分类',
  `tags` varchar(128) DEFAULT NULL COMMENT '标签，逗号分隔',
  `source_name` varchar(100) DEFAULT NULL COMMENT '来源名称',
  `source_url` varchar(500) DEFAULT NULL COMMENT '权威来源链接',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图，可为空',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '0=启用 1=停用',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`article_id`),
  KEY `idx_health_article_status_sort` (`status`, `sort`, `article_id`),
  KEY `idx_health_article_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康科普离线文章';

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '控糖不等于不吃主食：看懂 GI 更实用',
  'GI 描述食物升高血糖的速度，但低 GI 不等于低热量，也不代表可以无限量吃。把一部分精制米面换成全谷物、豆类，搭配蛋白质和蔬菜，有助于让餐后血糖更平稳。控制总份量、少喝含糖饮料，往往比只盯 GI 数值更实际。',
  '血糖生成指数（GI）衡量食物中的碳水化合物升高血糖的速度。一般来说，精制米面、甜饮料升得快，全谷物、豆类、多数蔬菜升得慢。但 GI 只是一个维度：低 GI 食物如果吃得多，总能量和总碳水照样会超标；高 GI 食物也不是绝对不能碰，关键是份量和搭配。日常可以先做三件事：一是主食里加入燕麦、糙米、杂豆，逐步替代部分白米白面；二是每餐先吃蔬菜和蛋白质，再吃主食；三是少喝含糖饮料，甜点放在正餐后而不是空腹吃。需要提醒的是，糖尿病患者的饮食方案应个体化，不能仅凭 GI 表自行调整药物或饮食。',
  '控糖', '控糖,通用', '世界卫生组织（WHO）',
  'https://www.who.int/publications/i/item/9789241549028', NULL, 1, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='控糖不等于不吃主食：看懂 GI 更实用');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '膳食纤维不是越多越好：循序渐进更舒服',
  '膳食纤维有助于增加饱腹感、促进排便，也能为肠道菌群提供食物。但突然大量增加容易腹胀，建议从蔬菜、全谷物、豆类中循序渐进地增加，并配合足量饮水。纤维不是越多越好，胃肠功能较弱的人更要慢慢来。',
  '膳食纤维分为可溶性和不可溶性两类。可溶性纤维存在于燕麦、豆类、苹果等食物中，有助于延缓胃排空、改善血脂；不可溶性纤维多见于全谷物、蔬菜茎叶，能增加粪便体积、促进肠道蠕动。增加纤维时最容易被忽略的是饮水：纤维吸水后才会形成柔软的粪团，水喝得太少反而可能便秘。可以按每周多一点的节奏，把白米饭换成杂粮饭，把一部分零食换成水果和坚果，观察胃肠反应再调整。突然从很少吃到很多，容易出现腹胀、排气增多，这是肠道菌群在适应，不必勉强一次到位。',
  '高纤', '高纤,通用', '中国营养学会',
  'https://www.cnsoc.org/', NULL, 2, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='膳食纤维不是越多越好：循序渐进更舒服');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '优质蛋白要分散到三餐，而不是晚餐一次补齐',
  '蛋白质不只看总量，也要看来源和分配。鸡蛋、鱼虾、瘦肉、奶类、大豆制品都能提供优质蛋白。把蛋白质分散到三餐，比晚餐一次吃很多更有利于维持肌肉和饱腹感；同时别忽略主食和蔬菜，均衡搭配才是重点。',
  '优质蛋白通常指氨基酸组成更接近人体需要、吸收利用率较高的蛋白质。鸡蛋、奶类、鱼虾、禽肉、瘦肉和大豆制品都是常见来源。很多人早餐只吃粥和馒头，蛋白质很少，晚餐再集中吃肉，这样不利于全天肌肉蛋白合成，也容易让晚餐过于油腻。更实际的做法是：早餐加一个鸡蛋或一杯奶，午餐有一掌心大小的鱼禽肉，晚餐用豆腐、豆制品或少量瘦肉补足。需要控制脂肪的人可以优先选鱼虾、去皮禽肉、瘦牛肉和豆制品，少选加工肉制品。蛋白质也不是越多越好，肾功能异常者应遵医嘱调整。',
  '蛋白', '蛋白,通用', '中国居民膳食指南（2022）',
  'http://dg.cnsoc.org/', NULL, 3, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='优质蛋白要分散到三餐，而不是晚餐一次补齐');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '减脂的核心是能量缺口，但缺口不是越大越好',
  '减脂需要能量摄入低于消耗，但缺口过大容易带来饥饿、肌肉流失和报复性进食。更稳妥的做法是小幅、持续地减少能量，同时保证蛋白质、蔬菜和主食的质量，并用力量训练和步行增加消耗。体重变化要看趋势，不要被单日数字牵着走。',
  '能量缺口是指一段时间内摄入的能量少于消耗的能量。理论上，缺口存在，体重就会下降；但现实中，缺口太大时身体会用更强的饥饿感、降低活动量和分解肌肉来应对，反而难以坚持。一般可以从每天减少一小部分主食、少喝含糖饮料、减少油炸零食开始，同时保证每餐有蛋白质和蔬菜，避免只靠饿肚子。运动方面，步行、骑车、力量训练都可以增加消耗，力量训练还有助于保留肌肉。体重每天都会受水分、盐分和排便影响，建议看一周或一个月的趋势，而不是纠结单日涨跌。',
  '减脂', '减脂,通用', '世界卫生组织（WHO）',
  'https://www.who.int/news-room/fact-sheets/detail/healthy-diet', NULL, 4, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='减脂的核心是能量缺口，但缺口不是越大越好');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '隐形盐藏在哪里：先看配料表里的钠',
  '盐不只来自炒菜时的那一勺。酱油、蚝油、腌制品、加工肉、方便面和部分零食都含不少钠。看包装时优先看营养成分表里的钠，再决定吃多少。减盐可以从少放调味料、用香辛料提味、少喝汤底开始，味觉会慢慢适应。',
  '很多人觉得自己做饭放盐不多，但钠可能早已从调味品和加工食品里超量摄入。酱油、蚝油、豆瓣酱、鸡精、腌菜、火腿、香肠、方便面调料包和部分薯片，都是常见的隐形盐来源。看包装食品时，营养成分表里的钠比盐更直接：钠乘以约2.5才是盐的量。减盐不必一步到位，可以先从少放一勺酱油、用葱姜蒜和香辛料提味、少喝咸汤、把腌制品改成新鲜食材开始。味觉对咸味的偏好会随摄入减少而慢慢下降，几周后往往更能尝出食物本味。',
  '控盐', '控盐,通用', '世界卫生组织（WHO）',
  'https://www.who.int/news-room/fact-sheets/detail/salt-reduction', NULL, 5, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='隐形盐藏在哪里：先看配料表里的钠');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '早餐不必复杂：一份主食、一份蛋白、一点蔬果',
  '好的早餐不需要摆盘精致，也不必追求所谓超级食物。一份主食提供能量，一份鸡蛋、奶或豆制品提供蛋白质，再加一点蔬果，就是很实用的组合。如果早上时间紧，可以前一晚准备好，避免用甜饮料和零食代替早餐。',
  '早餐的意义在于补充一夜消耗后的能量和营养，也帮助建立稳定的进食节奏。一份日常早餐可以这样搭配：主食选全麦面包、燕麦、杂粮粥或包子；蛋白质选鸡蛋、牛奶、无糖豆浆或豆腐脑；再配一小份水果或蔬菜。这样既有碳水，也有蛋白质和膳食纤维，比只喝一杯甜饮料更耐饿。时间紧张时，可以前一晚煮好鸡蛋、切好水果、分装燕麦，早上几分钟就能完成。需要提醒的是，早餐不是吃得越多越健康，油条、煎饼、含糖糕点吃多了同样会增加能量负担。',
  '早餐', '早餐,通用', '中国居民膳食指南（2022）',
  'http://dg.cnsoc.org/', NULL, 6, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='早餐不必复杂：一份主食、一份蛋白、一点蔬果');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '肠道菌群喜欢什么：多样化植物性食物',
  '肠道菌群的组成受饮食影响很大。蔬菜、水果、全谷物、豆类和坚果提供的膳食纤维与植物化学物，有助于维持多样化的菌群。与其迷信某一种益生菌饮品，不如先把日常饮食的植物性食物种类增加，并保持规律作息。',
  '肠道里生活着大量微生物，它们参与食物残渣的发酵，产生短链脂肪酸等代谢物，也会影响免疫和代谢。菌群的多样性通常与长期饮食结构有关：蔬菜、水果、全谷物、豆类、坚果和菌藻类提供的纤维与植物化学物，是很多有益菌的口粮。日常可以从每周多一种开始，比如在米饭里加杂豆，在早餐里加燕麦，在零食里选坚果，而不是只依赖某一款益生菌产品。突然大量增加高纤食物可能腹胀，建议循序渐进；同时保证睡眠和活动量。',
  '肠道', '高纤,肠道', '中国营养学会',
  'https://www.cnsoc.org/', NULL, 7, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='肠道菌群喜欢什么：多样化植物性食物');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '运动补水：少量多次，别等口渴才喝',
  '运动时身体会通过出汗散热，补水应少量多次，而不是一次猛灌。普通强度的运动，白水通常足够；长时间、大量出汗时再考虑含电解质饮品。别等明显口渴才喝，也别用含糖饮料代替日常饮水。',
  '运动补水的目标，是弥补出汗造成的水分流失，同时避免一次性喝太多引起胃部不适。一般可在运动前少量喝水，运动中每隔一段时间小口补充，运动后再根据口渴和尿液颜色继续补水。普通健身、快走、瑜伽等中低强度运动，白水通常已经足够；如果运动时间很长、出汗很多，才需要考虑含电解质的运动饮料。含糖饮料、果汁和冰镇甜饮不适合作为日常补水主力，它们会额外带来能量。炎热天气运动时，还要注意不要只靠扛渴硬撑。',
  '补水', '补水,通用', '中国居民膳食指南（2022）',
  'http://dg.cnsoc.org/', NULL, 8, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='运动补水：少量多次，别等口渴才喝');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '睡不够会影响体重管理：先把睡眠当作健康习惯',
  '睡眠不足会影响食欲调节、活动意愿和压力激素，让人更容易选择高能量食物。体重管理不只是少吃多动，规律睡眠也是基础。与其熬夜后靠咖啡因硬撑，不如先把入睡时间和起床时间稳定下来。',
  '睡眠不足时，身体对饥饿和饱腹信号的调节会变得不那么灵敏，人更容易想吃高糖高脂食物，白天也更难保持活动量。长期熬夜还会影响压力激素和胰岛素敏感性，让体重管理变得更困难。改善睡眠可以从固定起床时间开始，白天增加户外活动，睡前减少强光和屏幕刺激，下午晚些时候少喝含咖啡因饮品。体重管理不等于极端节食，睡眠、饮食和运动是相互影响的整体。如果长期失眠或白天严重嗜睡，建议就医评估，而不是只靠意志力硬扛。',
  '体重', '减脂,睡眠', '美国国家心肺血液研究所（NHLBI）',
  'https://www.nhlbi.nih.gov/health/sleep-deprivation/health-effects', NULL, 9, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='睡不够会影响体重管理：先把睡眠当作健康习惯');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '酒精没有所谓安全剂量：能不喝就不喝',
  '酒精被列为致癌物，风险与摄入量相关。所谓少量红酒有益健康的说法并不可靠，能不喝就不喝。如果饮酒，应控制频率和量，避免空腹、避免与药物同服，更不要把喝酒当作助眠或减压方式。',
  '酒精进入人体后，主要由肝脏代谢，过程中会产生乙醛等物质。世界卫生组织已明确指出，没有一种酒精摄入水平可以被认为对健康是安全的，风险会随摄入量增加而上升。饮酒还可能影响睡眠质量、血压、肝脏和某些癌症风险。所谓少量红酒保护心血管的说法，证据并不足以支持把它当作健康建议。能不喝就不喝；如果选择饮酒，尽量控制量和频率，不空腹，不与药物同服，不把酒当作助眠或减压工具。孕期、哺乳期、儿童青少年以及有肝病、胰腺病等情况的人更应避免。',
  '酒精', '酒精,通用', '世界卫生组织欧洲区域办事处',
  'https://www.who.int/europe/news/item/04-01-2023-no-level-of-alcohol-consumption-is-safe-for-our-health', NULL, 10, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='酒精没有所谓安全剂量：能不喝就不喝');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '咖啡因提神，但别用它替代睡眠',
  '咖啡、茶、可乐和部分能量饮料都含咖啡因。咖啡因能短时间提高警觉，但不能弥补睡眠不足。下午晚些时候摄入可能影响入睡，敏感人群还可能心慌、胃部不适。控制总量和饮用时间，比追求越浓越提神更可靠。',
  '咖啡因是一种中枢神经兴奋剂，能短时间提高警觉和注意力，也会让部分人心跳加快、手抖或胃部不适。咖啡、茶、可乐、可可和能量饮料都可能是来源，标签上的含量差异很大。咖啡因不能替代睡眠：熬夜后靠它硬撑，困意只是被暂时压住，反应和判断仍可能下降。对大多数成年人来说，关键是控制总量和饮用时间，下午晚些时候少喝，睡前避免摄入。孕期、哺乳期、心律不齐或对咖啡因敏感的人应更谨慎。别把越浓越提神当作目标，规律作息才是根本。',
  '咖啡因', '咖啡因,通用', '美国食品药品监督管理局（FDA）',
  'https://www.fda.gov/consumers/consumer-updates/spilling-beans-how-much-caffeine-too-much', NULL, 11, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='咖啡因提神，但别用它替代睡眠');

INSERT INTO `wx_health_article`
  (`title`, `summary`, `content`, `category`, `tags`, `source_name`, `source_url`, `cover_image`, `sort`, `status`, `create_time`, `update_time`)
SELECT '坚果是加分项，不是无限量零食',
  '坚果富含不饱和脂肪、蛋白质和膳食纤维，但能量密度也高。每天一小把、原味优先，比一边看电视一边吃完整袋更合适。坚果是膳食的加分项，不能替代蔬菜水果，也要注意过敏和吞咽风险。',
  '坚果和种子含有不饱和脂肪、蛋白质、膳食纤维和多种矿物质，适量摄入有助于提高膳食质量。但它们的能量密度很高，一小把就可能接近一顿加餐的热量，边看电视边吃很容易过量。更实用的做法是选原味、无盐、少糖的产品，每天一小把，分装成小份，作为两餐之间的补充，而不是代替正餐或蔬菜水果。坚果过敏者应避免相关品种；幼儿和吞咽困难者要注意整粒坚果的呛咳风险，可磨碎或选坚果酱。',
  '坚果', '坚果,通用', '中国居民膳食指南（2022）',
  'http://dg.cnsoc.org/', NULL, 12, '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wx_health_article` WHERE `title`='坚果是加分项，不是无限量零食');

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('health_articles_v1', NOW(), '12 篇健康科普离线文章')
ON DUPLICATE KEY UPDATE id = id;
