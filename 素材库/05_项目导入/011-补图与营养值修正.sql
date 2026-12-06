-- 青禾食光 · 011 补图与营养值修正（幂等，可重复执行）
-- 1) 为原本没有图片的食物/菜品补上素材库中的图片路径
-- 2) 修正冬瓜的膳食纤维 / GI / GL（原为 NULL，页面显示 null）
-- 图片文件位于 健康饮食/素材库/，由 scripts/prepare-local.js 自动还原到 upload 目录。

-- 冬瓜：膳食纤维 0.7g/100g（取整 1），GI 15（低GI），GL = 15×2/100 ≈ 0
UPDATE `wx_food` SET `food_qw` = 1, `food_gi` = 15, `food_gl` = 0
WHERE `food_name` = '冬瓜' AND (`food_gi` IS NULL OR `food_gi` = 0);

-- 无图片的食物补图
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_095_ph.jpg' WHERE `food_id` = 95 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_110_ph.jpg' WHERE `food_id` = 110 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_116_ph.jpg' WHERE `food_id` = 116 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_117_ph.jpg' WHERE `food_id` = 117 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_118_ph.jpg' WHERE `food_id` = 118 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_121_ph.jpg' WHERE `food_id` = 121 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_123_ph.jpg' WHERE `food_id` = 123 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_124_ph.jpg' WHERE `food_id` = 124 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_142_ph.jpg' WHERE `food_id` = 142 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_146_ph.jpg' WHERE `food_id` = 146 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_148_ph.jpg' WHERE `food_id` = 148 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_149_ph.jpg' WHERE `food_id` = 149 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_162_ph.jpg' WHERE `food_id` = 162 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_163_ph.jpg' WHERE `food_id` = 163 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_165_ph.jpg' WHERE `food_id` = 165 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_171_ph.jpg' WHERE `food_id` = 171 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_172_ph.jpg' WHERE `food_id` = 172 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_175_ph.jpg' WHERE `food_id` = 175 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_176_ph.jpg' WHERE `food_id` = 176 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_177_ph.jpg' WHERE `food_id` = 177 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_178_ph.jpg' WHERE `food_id` = 178 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_184_ph.jpg' WHERE `food_id` = 184 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_190_ph.jpg' WHERE `food_id` = 190 AND (`food_pic` IS NULL OR `food_pic` = '');
UPDATE `wx_food` SET `food_pic` = '/profile/upload/2026/11/03/food_193_ph.jpg' WHERE `food_id` = 193 AND (`food_pic` IS NULL OR `food_pic` = '');

-- 无图片的菜品补图
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_013_ph.jpg' WHERE `dish_id` = 13 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_020_ph.jpg' WHERE `dish_id` = 20 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_022_ph.jpg' WHERE `dish_id` = 22 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_025_ph.jpg' WHERE `dish_id` = 25 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_028_ph.jpg' WHERE `dish_id` = 28 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_030_ph.jpg' WHERE `dish_id` = 30 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_035_ph.jpg' WHERE `dish_id` = 35 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_036_ph.jpg' WHERE `dish_id` = 36 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_038_ph.jpg' WHERE `dish_id` = 38 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_039_ph.jpg' WHERE `dish_id` = 39 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_042_ph.jpg' WHERE `dish_id` = 42 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_043_ph.jpg' WHERE `dish_id` = 43 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_044_ph.jpg' WHERE `dish_id` = 44 AND (`dish_pic` IS NULL OR `dish_pic` = '');
UPDATE `wx_dish` SET `dish_pic` = '/profile/upload/2026/11/03/dish_048_ph.jpg' WHERE `dish_id` = 48 AND (`dish_pic` IS NULL OR `dish_pic` = '');
