-- 青禾食光 · 008 晚餐 6 道 + 午餐 2 道高纤
-- 幂等：按 dish_name 检查，不存在才插入；不改现有 51 道；不改 wx_dish 结构。
SET NAMES utf8mb4;
START TRANSACTION;

-- 52 黑椒香煎鸡胸：整份 184.4kcal / 92g；per100g 200/21.7/12.6/0.9/0
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 52, '黑椒香煎鸡胸', 'Black Pepper Pan-Seared Chicken Breast', '晚餐', '煎', '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-35-38_20250123203546A016.png', 200, 21.7, 12.6, 0.9, 0, '高蛋白', '鸡胸肉80g、橄榄油10g、黑胡椒2g', 184.4, 92, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '黑椒香煎鸡胸');

-- 53 虾仁蒸蛋：整份 257.9kcal / 118g；per100g 219/15.9/11.3/14.2/0
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 53, '虾仁蒸蛋', 'Steamed Shrimp and Egg', '晚餐', '蒸', '/profile/upload/2026/11/03/food_153_20261103180000A098.jpg', 219, 15.9, 11.3, 14.2, 0, '高蛋白', '虾仁55g、鸡蛋55g、芝麻油8g', 257.9, 118, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '虾仁蒸蛋');

-- 54 藜麦糙米饭：整份 300kcal / 170g；per100g 176/2.9/0.6/41.2/2.1
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 54, '藜麦糙米饭', 'Quinoa Brown Rice', '晚餐', '蒸', '/profile/upload/2026/11/03/food_060_20261103180000A005.jpg', 176, 2.9, 0.6, 41.2, 2.1, '主食,高纤', '藜麦60g、糙米20g、水', 300, 170, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '藜麦糙米饭');

-- 55 黑米杂粮饭：整份 290kcal / 165g；per100g 176/2.7/0.6/40.9/1.5
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 55, '黑米杂粮饭', 'Black Rice Mixed Grain Rice', '晚餐', '蒸', '/profile/upload/2026/11/03/food_056_20261103180000A001.jpg', 176, 2.7, 0.6, 40.9, 1.5, '主食', '黑米60g、糙米20g、水', 290, 165, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '黑米杂粮饭');

-- 56 陈醋拌木耳：整份 150kcal / 215g；per100g 70/2.1/4.4/5.6/3
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 56, '陈醋拌木耳', 'Wood Ear Mushroom with Vinegar', '晚餐', '凉拌', '/profile/upload/2026/11/03/food_192_20261103210000A192.jpg', 70, 2.1, 4.4, 5.6, 3, '高纤,低热量', '木耳200g、陈醋10g、芝麻油5g', 150, 215, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '陈醋拌木耳');

-- 57 白灼芥蓝：整份 141kcal / 264g；per100g 53/2.8/3.4/3.8/3.3
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 57, '白灼芥蓝', 'Blanched Chinese Kale', '晚餐', '凉拌', '/profile/upload/2026/11/03/food_074_20261103180000A019.jpg', 53, 2.8, 3.4, 3.8, 3.3, '高纤,低热量', '芥蓝250g、芝麻油9g、蒜5g', 141, 264, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '白灼芥蓝');

-- 60 白灼菠菜：整份 101kcal / 205g；per100g 49/2.9/2.4/3.9/2
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 60, '白灼菠菜', 'Blanched Spinach', '午餐', '凉拌', '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-27-22_20250123202736A002.png', 49, 2.9, 2.4, 3.9, 2, '高纤,低热量', '菠菜200g、芝麻油5g', 101, 205, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '白灼菠菜');

-- 61 白灼西兰花：整份 99kcal / 205g；per100g 48/3.9/2.4/3.9/2.9
INSERT INTO wx_dish (dish_id, dish_name, dish_en, meal_type, cooking_method, dish_pic, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time)
SELECT 61, '白灼西兰花', 'Blanched Broccoli', '午餐', '凉拌', '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-28-38_20250123203003A005.png', 48, 3.9, 2.4, 3.9, 2.9, '高纤,低热量', '西兰花200g、芝麻油5g', 99, 205, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM wx_dish WHERE dish_name = '白灼西兰花');

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('dinner_dishes_v1', NOW(), '008 dinner dishes 52-57')
ON DUPLICATE KEY UPDATE note = VALUES(note);
INSERT INTO sys_migration (id, applied_time, note)
VALUES ('lunch_fiber_v1', NOW(), '008 lunch fiber dishes 60-61')
ON DUPLICATE KEY UPDATE note = VALUES(note);
COMMIT;
