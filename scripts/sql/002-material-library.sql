-- 青禾食光 · 素材库迁移：健康标签、164 条食材、51 道菜品、字典与菜单
-- 由 scripts/migrate-material.js 在缺少 material_library_v1 标记时执行；可重复执行。
SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP PROCEDURE IF EXISTS migrate_material_v1;
DELIMITER $$
CREATE PROCEDURE migrate_material_v1()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM sys_migration WHERE id = 'material_library_v1') THEN
    SET @has_health_tags = (
      SELECT COUNT(*) FROM information_schema.columns
      WHERE table_schema = DATABASE() AND table_name = 'wx_food' AND column_name = 'health_tags'
    );
    SET @ddl_health_tags = IF(@has_health_tags = 0,
      'ALTER TABLE wx_food ADD COLUMN health_tags varchar(128) DEFAULT NULL COMMENT ''健康标签'' AFTER food_tj_type',
      'SELECT 1');
    PREPARE stmt_health_tags FROM @ddl_health_tags;
    EXECUTE stmt_health_tags;
    DEALLOCATE PREPARE stmt_health_tags;
    ALTER TABLE wx_food CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,is_default,status,create_by,create_time) SELECT 7,'蛋类','7','food_type','N','0','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='food_type' AND dict_value='7');
INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,is_default,status,create_by,create_time) SELECT 8,'鱼虾','8','food_type','N','0','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='food_type' AND dict_value='8');
INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,is_default,status,create_by,create_time) SELECT 9,'坚果','9','food_type','N','0','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='food_type' AND dict_value='9');
INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,is_default,status,create_by,create_time) SELECT 10,'菌藻','10','food_type','N','0','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='food_type' AND dict_value='10');
INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,is_default,status,create_by,create_time) SELECT 11,'油脂','11','food_type','N','0','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='food_type' AND dict_value='11');
INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,is_default,status,create_by,create_time) SELECT 6,'凉拌','6','sp_type','N','0','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='sp_type' AND dict_value='6');
-- 青禾食光 · 食材库扩充（数据源：中国食物成分表 第6版；图片：Wikimedia Commons / 项目现有素材）
-- 执行前请备份数据库；建议在空库/新库执行后验证。
-- 图片约定：/profile/upload/YYYY/MM/DD/<stem>_<时间戳>A<序号>.jpg
--   prepare-local.js 会去掉“_时间戳A序号”后到 健康饮食/素材库/ 查找同名文件并复制到 upload 目录。
-- 前置：已按 05_项目导入/prepare-local-修改说明.md 让脚本递归查找 健康饮食/素材库/；
--       已把 02_食材图片/ 与 03_菜品图片/ 复制到 健康饮食/素材库/。
-- food_type 编码：1主食 2蔬菜 3肉类 4奶类 5水果 6豆制品 7蛋类 8鱼虾 9坚果 10菌藻 11油脂

INSERT INTO wx_food (food_pic, food_name, food_nl, food_dbz, food_zf, food_ts, food_qw, food_gi, food_gl, food_zl, food_type, food_sp_type, food_tj_type, create_time) VALUES

('/profile/upload/2026/11/03/food_001_20261103120000A001.jpg', '米饭', 116, 3, 0, 26, 0, 90, 23, '来源：中国食物成分表（第6版）米饭（蒸，代表值）；分类：谷类及其制品-稻米；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_002_20261103120000A002.jpg', '糙米', 348, 8, 3, 75, 3, 78, 56, '来源：中国食物成分表（第6版）糙米；分类：谷类及其制品-稻米；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_003_20261103120000A003.jpg', '馒头', 223, 7, 1, 47, 1, 88, 40, '来源：中国食物成分表（第6版）馒头（代表值）；分类：谷类及其制品-小麦；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_004_20261103120000A004.jpg', '荞麦面', 340, 11, 3, 70, NULL, 59, 41, '来源：中国食物成分表（第6版）荞麦面；分类：谷类及其制品-其他；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_005_20261103120000A005.jpg', '燕麦片', 338, 10, 0, 77, 6, 55, 39, '来源：中国食物成分表（第6版）燕麦；分类：谷类及其制品-其他；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 3, NOW()),
('/profile/upload/2026/11/03/food_006_20261103120000A006.jpg', '玉米', 112, 4, 1, 23, 3, 55, 11, '来源：中国食物成分表（第6版）玉米（鲜）；分类：谷类及其制品-玉米；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_007_20261103120000A007.jpg', '红薯', 61, 1, 0, 15, NULL, 77, 12, '来源：中国食物成分表（第6版）甘薯（红心）［山芋、红薯］；分类：薯类淀粉及其制品-薯类；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_008_20261103120000A008.jpg', '马铃薯', 81, 3, 0, 18, 1, 65, 11, '来源：中国食物成分表（第6版）马铃薯［土豆、洋芋］；分类：薯类淀粉及其制品-薯类；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_009_20261103120000A009.jpg', '山药', 57, 2, 0, 12, 1, 51, 6, '来源：中国食物成分表（第6版）山药（鲜）［薯蓣，大薯］；分类：蔬菜类及其制品-薯芋类；图片：见 04_来源与许可/图片来源与许可.csv', 1, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_010_20261103120000A010.jpg', '菠菜', 28, 3, 0, 4, 2, 15, 0, '来源：中国食物成分表（第6版）菠菜（鲜）［赤根菜］；分类：蔬菜类及其制品-嫩茎叶花菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_011_20261103120000A011.jpg', '生菜', 12, 2, 0, 1, NULL, 15, 0, '来源：中国食物成分表（第6版）生菜［叶用莴苣］；分类：蔬菜类及其制品-嫩茎叶花菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_012_20261103120000A012.jpg', '西兰花', 27, 4, 1, 4, NULL, 15, 1, '来源：中国食物成分表（第6版）西兰花［绿菜花］；分类：蔬菜类及其制品-嫩茎叶花菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_013_20261103120000A013.jpg', '黄瓜', 16, 1, 0, 3, 0, 15, 0, '来源：中国食物成分表（第6版）黄瓜（鲜）［胡瓜］；分类：蔬菜类及其制品-茄果瓜菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_014_20261103120000A014.jpg', '番茄', 15, 1, 0, 3, NULL, 15, 0, '来源：中国食物成分表（第6版）番茄［西红柿］；分类：蔬菜类及其制品-茄果瓜菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_015_20261103120000A015.jpg', '茄子', 23, 1, 0, 5, 1, 15, 0, '来源：中国食物成分表（第6版）茄子（代表值）；分类：蔬菜类及其制品-茄果瓜菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_016_20261103120000A016.jpg', '甜椒', 18, 1, 0, 4, NULL, 15, 1, '来源：中国食物成分表（第6版）甜椒［灯笼椒、柿子椒］；分类：蔬菜类及其制品-茄果瓜菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_017_20261103120000A017.jpg', '冬瓜', 10, 0, 0, 2, NULL, NULL, NULL, '来源：中国食物成分表（第6版）冬瓜；分类：蔬菜类及其制品-茄果瓜菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_018_20261103120000A018.jpg', '胡萝卜', 39, 1, 0, 9, 1, 71, 6, '来源：中国食物成分表（第6版）胡萝卜（红）［金笋，丁香萝卜］；分类：蔬菜类及其制品-根菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_019_20261103120000A019.jpg', '白萝卜', 16, 1, 0, 4, NULL, NULL, NULL, '来源：中国食物成分表（第6版）白萝卜（鲜）［莱菔］；分类：蔬菜类及其制品-根菜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_020_20261103120000A020.jpg', '大葱', 28, 2, 0, 6, 2, NULL, NULL, '来源：中国食物成分表（第6版）大葱；分类：蔬菜类及其制品-葱蒜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_021_20261103120000A021.jpg', '大蒜', 128, 4, 0, 28, 1, NULL, NULL, '来源：中国食物成分表（第6版）大蒜（白皮，鲜）［蒜头］；分类：蔬菜类及其制品-葱蒜类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_022_20261103120000A022.jpg', '毛豆', 131, 13, 5, 10, 4, NULL, NULL, '来源：中国食物成分表（第6版）毛豆（鲜）［青豆，菜用大豆］；分类：蔬菜类及其制品-鲜豆类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 3, NOW()),
('/profile/upload/2026/11/03/food_023_20261103120000A023.jpg', '黄豆芽', 47, 4, 2, 4, 2, NULL, NULL, '来源：中国食物成分表（第6版）黄豆芽；分类：蔬菜类及其制品-鲜豆类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_024_20261103120000A024.jpg', '绿豆芽', 16, 2, 0, 3, 1, NULL, NULL, '来源：中国食物成分表（第6版）绿豆芽；分类：蔬菜类及其制品-鲜豆类；图片：见 04_来源与许可/图片来源与许可.csv', 2, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_025_20261103120000A025.jpg', '香菇', 26, 2, 0, 5, 3, NULL, NULL, '来源：中国食物成分表（第6版）香菇（鲜）［香蕈，冬菇］；分类：菌藻类-菌类；图片：见 04_来源与许可/图片来源与许可.csv', 10, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_026_20261103120000A026.jpg', '双孢蘑菇', 26, 4, 0, 3, 2, NULL, NULL, '来源：中国食物成分表（第6版）双孢蘑菇［洋蘑菇］；分类：菌藻类-菌类；图片：见 04_来源与许可/图片来源与许可.csv', 10, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_027_20261103120000A027.jpg', '紫菜', 250, 27, 1, 44, 22, NULL, NULL, '来源：中国食物成分表（第6版）紫菜（干）；分类：菌藻类-藻类；图片：见 04_来源与许可/图片来源与许可.csv', 10, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_028_20261103120000A028.jpg', '苹果', 53, 0, 0, 14, 2, 36, 4, '来源：中国食物成分表（第6版）苹果（代表值）；分类：水果类及其制品-仁果类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_029_20261103120000A029.jpg', '梨', 51, 0, 0, 13, 3, 36, 4, '来源：中国食物成分表（第6版）梨（代表值）；分类：水果类及其制品-仁果类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_030_20261103120000A030.jpg', '香蕉', 93, 1, 0, 22, 1, 52, 11, '来源：中国食物成分表（第6版）香蕉［甘蕉］；分类：水果类及其制品-热带亚热带水果；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_031_20261103120000A031.jpg', '橙子', 48, 1, 0, 11, 1, 43, 4, '来源：中国食物成分表（第6版）橙；分类：水果类及其制品-柑橘类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_032_20261103120000A032.jpg', '柚子', 42, 1, 0, 10, 0, 25, 2, '来源：中国食物成分表（第6版）柚［文旦］；分类：水果类及其制品-柑橘类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_033_20261103120000A033.jpg', '哈密瓜', 34, 0, 0, 8, 0, 70, 5, '来源：中国食物成分表（第6版）哈密瓜；分类：水果类及其制品-瓜果类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_034_20261103120000A034.jpg', '石榴', 72, 1, 0, 18, 5, NULL, NULL, '来源：中国食物成分表（第6版）石榴（代表值）；分类：水果类及其制品-浆果类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 3, NOW()),
('/profile/upload/2026/11/03/food_035_20261103120000A035.jpg', '柿子', 74, 0, 0, 18, 1, NULL, NULL, '来源：中国食物成分表（第6版）柿；分类：水果类及其制品-浆果类；图片：见 04_来源与许可/图片来源与许可.csv', 5, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_036_20261103120000A036.jpg', '猪里脊', 150, 20, 8, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）猪肉（里脊）；分类：畜肉类及其制品-猪；图片：见 04_来源与许可/图片来源与许可.csv', 3, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_037_20261103120000A037.jpg', '牛肉', 113, 21, 2, 1, 0, NULL, NULL, '来源：中国食物成分表（第6版）牛肉（代表值，瘦，fat3g）；分类：畜肉类及其制品-牛；图片：见 04_来源与许可/图片来源与许可.csv', 3, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_038_20261103120000A038.jpg', '鸡胸肉', 118, 25, 2, 1, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡胸脯肉；分类：禽肉类及其制品-鸡；图片：见 04_来源与许可/图片来源与许可.csv', 3, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_039_20261103120000A039.jpg', '鸡蛋', 139, 13, 9, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡蛋（代表值）；分类：蛋类及其制品-鸡蛋；图片：见 04_来源与许可/图片来源与许可.csv', 7, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_040_20261103120000A040.jpg', '松花蛋', 171, 14, 11, 4, 0, NULL, NULL, '来源：中国食物成分表（第6版）松花蛋（鸭蛋）［皮蛋］；分类：蛋类及其制品-鸭蛋；图片：见 04_来源与许可/图片来源与许可.csv', 7, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_041_20261103120000A041.jpg', '纯牛奶', 65, 3, 4, 5, 0, 27, 1, '来源：中国食物成分表（第6版）纯牛奶（代表值，全脂）；分类：乳类及其制品-液态乳；图片：见 04_来源与许可/图片来源与许可.csv', 4, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_042_20261103120000A042.jpg', '酸奶', 86, 3, 3, 13, NULL, 36, 5, '来源：中国食物成分表（第6版）酸奶（代表值，全脂）；分类：乳类及其制品-酸奶；图片：见 04_来源与许可/图片来源与许可.csv', 4, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_043_20261103120000A043.jpg', '奶酪', 328, 26, 24, 4, NULL, NULL, NULL, '来源：中国食物成分表（第6版）奶酪［干酪］；分类：乳类及其制品-奶酪；图片：见 04_来源与许可/图片来源与许可.csv', 4, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_044_20261103120000A044.jpg', '豆腐', 84, 7, 5, 3, NULL, 32, 1, '来源：中国食物成分表（第6版）豆腐（代表值）；分类：干豆类及其制品-大豆；图片：见 04_来源与许可/图片来源与许可.csv', 6, NULL, 4, NOW()),
('/profile/upload/2026/11/03/food_045_20261103120000A045.jpg', '豆浆', 31, 3, 2, 1, NULL, NULL, NULL, '来源：中国食物成分表（第6版）豆浆；分类：干豆类及其制品-大豆；图片：见 04_来源与许可/图片来源与许可.csv', 6, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_046_20261103120000A046.jpg', '蛤蜊', 62, 10, 1, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）蛤蜊（代表值）；分类：鱼虾蟹贝类-贝；图片：见 04_来源与许可/图片来源与许可.csv', 8, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_047_20261103120000A047.jpg', '鱿鱼', 84, 17, 2, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鱿鱼（鲜，中国枪乌贼）［枪乌贼］；分类：鱼虾蟹贝类-其他；图片：见 04_来源与许可/图片来源与许可.csv', 8, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_048_20261103120000A048.jpg', '花生仁', 574, 25, 44, 22, 6, 14, 2, '来源：中国食物成分表（第6版）花生仁（生）；分类：坚果种子类-种子；图片：见 04_来源与许可/图片来源与许可.csv', 9, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_049_20261103120000A049.jpg', '杏仁', 578, 22, 45, 24, 8, NULL, NULL, '来源：中国食物成分表（第6版）杏仁；分类：坚果种子类-树坚果；图片：见 04_来源与许可/图片来源与许可.csv', 9, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_050_20261103120000A050.jpg', '腰果', 615, 24, 51, 20, 10, 25, 2, '来源：中国食物成分表（第6版）腰果（熟）；分类：坚果种子类-树坚果；图片：见 04_来源与许可/图片来源与许可.csv', 9, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_051_20261103120000A051.jpg', '开心果', 631, 21, 53, 22, 8, NULL, NULL, '来源：中国食物成分表（第6版）开心果（熟）；分类：坚果种子类-树坚果；图片：见 04_来源与许可/图片来源与许可.csv', 9, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_052_20261103120000A052.jpg', '南瓜子', 582, 36, 46, 8, 4, NULL, NULL, '来源：中国食物成分表（第6版）南瓜子（炒）［白瓜子］；分类：坚果种子类-种子；图片：见 04_来源与许可/图片来源与许可.csv', 9, NULL, 2, NOW()),
('/profile/upload/2026/11/03/food_053_20261103120000A053.jpg', '板栗', 188, 4, 1, 42, 2, NULL, NULL, '来源：中国食物成分表（第6版）栗子（鲜）［板栗］；分类：坚果种子类-树坚果；图片：见 04_来源与许可/图片来源与许可.csv', 9, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_054_20261103120000A054.jpg', '菜籽油', 899, NULL, 100, 0, NULL, NULL, NULL, '来源：中国食物成分表（第6版）菜籽油［青油］；分类：植物油-植物油；图片：见 04_来源与许可/图片来源与许可.csv', 11, NULL, 1, NOW()),
('/profile/upload/2026/11/03/food_055_20261103120000A055.jpg', '芝麻油', 898, NULL, 100, 0, NULL, NULL, NULL, '来源：中国食物成分表（第6版）芝麻油［香油］；分类：植物油-植物油；图片：见 04_来源与许可/图片来源与许可.csv', 11, NULL, 1, NOW());

-- 以下为无图食材（food_pic 置 NULL，前端需兜底；补图后执行 UPDATE 即可）
INSERT INTO wx_food (food_pic, food_name, food_nl, food_dbz, food_zf, food_ts, food_qw, food_gi, food_gl, food_zl, food_type, food_sp_type, food_tj_type, create_time) VALUES
('', '黑米', 341, 9, 2, 72, 4, 55, 38, '来源：中国食物成分表（第6版）黑米；分类：谷类及其制品-稻米', 1, NULL, 1, NOW()),
('', '糯米', 350, 7, 1, 78, 1, 87, 67, '来源：中国食物成分表（第6版）糯米［江米］；分类：谷类及其制品-稻米', 1, NULL, 1, NOW()),
('', '小米', 361, 9, 3, 75, 2, 71, 52, '来源：中国食物成分表（第6版）小米；分类：谷类及其制品-小米黄米', 1, NULL, 1, NOW()),
('', '薏米', 361, 13, 3, 71, 2, NULL, NULL, '来源：中国食物成分表（第6版）薏米［薏仁米，苡米］；分类：谷类及其制品-其他', 1, NULL, 1, NOW()),
('', '藜麦', 357, 14, 6, 58, 6, NULL, NULL, '来源：中国食物成分表（第6版）藜麦（散装）；分类：谷类及其制品-其他', 1, NULL, 3, NOW()),
('', '荞麦', 337, 9, 2, 73, 6, 54, 36, '来源：中国食物成分表（第6版）荞麦；分类：谷类及其制品-其他', 1, NULL, 3, NOW()),
('', '大麦', 327, 10, 1, 73, 10, 25, 16, '来源：中国食物成分表（第6版）大麦［元麦］；分类：谷类及其制品-大麦', 1, NULL, 3, NOW()),
('', '挂面', 353, 11, 1, 75, 1, 55, 41, '来源：中国食物成分表（第6版）挂面（代表值）；分类：谷类及其制品-小麦', 1, NULL, 1, NOW()),
('', '面条', 301, 9, 1, 66, 1, 46, 30, '来源：中国食物成分表（第6版）面条（生，代表值）；分类：谷类及其制品-小麦', 1, NULL, 1, NOW()),
('', '小麦粉', 359, 12, 2, 74, 1, NULL, NULL, '来源：中国食物成分表（第6版）小麦粉（代表值）；分类：谷类及其制品-小麦', 1, NULL, 1, NOW()),
('', '玉米面', 350, 8, 2, 78, NULL, 68, 53, '来源：中国食物成分表（第6版）玉米面（黄）；分类：谷类及其制品-玉米', 1, NULL, 1, NOW()),
('', '芋头', 56, 1, 0, 13, 1, 48, 6, '来源：中国食物成分表（第6版）芋头［芋艿、毛芋］；分类：蔬菜类及其制品-薯芋类', 1, NULL, 4, NOW()),
('', '粉丝', 338, 1, 0, 84, 1, 32, 26, '来源：中国食物成分表（第6版）粉丝；分类：薯类淀粉及其制品-淀粉类', 1, NULL, 1, NOW()),
('', '米粉', 349, 0, 1, 86, NULL, 54, 46, '来源：中国食物成分表（第6版）米粉；分类：谷类及其制品-稻米', 1, NULL, 1, NOW()),
('', '大白菜', 20, 2, 0, 3, 1, NULL, NULL, '来源：中国食物成分表（第6版）大白菜（代表值）；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 1, NOW()),
('', '小白菜', 14, 1, 0, 2, NULL, NULL, NULL, '来源：中国食物成分表（第6版）小白菜［青菜］；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 1, NOW()),
('', '油菜', 14, 1, 0, 2, NULL, NULL, NULL, '来源：中国食物成分表（第6版）油菜；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 1, NOW()),
('', '菜花', 20, 2, 0, 4, 2, 15, 0, '来源：中国食物成分表（第6版）菜花（白色）［花椰菜］；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 4, NOW()),
('', '芥蓝', 24, 3, 0, 4, NULL, NULL, NULL, '来源：中国食物成分表（第6版）芥蓝［甘蓝菜、盖蓝菜］；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 1, NOW()),
('', '圆白菜', 17, 1, 0, 4, NULL, NULL, NULL, '来源：中国食物成分表（第6版）结球甘蓝（绿）［圆白菜］；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 1, NOW()),
('', '紫甘蓝', 25, 1, 0, 6, NULL, NULL, NULL, '来源：中国食物成分表（第6版）结球甘蓝（紫）［圆白菜］；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 1, NOW()),
('', '芹菜', 13, 0, 0, 3, 1, 15, 0, '来源：中国食物成分表（第6版）芹菜（茎）［旱芹，药芹］；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 4, NOW()),
('', '韭菜', 25, 2, 0, 4, NULL, NULL, NULL, '来源：中国食物成分表（第6版）韭菜；分类：蔬菜类及其制品-葱蒜类', 2, NULL, 1, NOW()),
('', '青椒', 22, 1, 0, 5, NULL, 15, 1, '来源：中国食物成分表（第6版）辣椒（青、尖）；分类：蔬菜类及其制品-茄果瓜菜类', 2, NULL, 4, NOW()),
('', '西葫芦', 19, 1, 0, 4, 1, NULL, NULL, '来源：中国食物成分表（第6版）西葫芦；分类：蔬菜类及其制品-茄果瓜菜类', 2, NULL, 1, NOW()),
('', '南瓜', 23, 1, 0, 5, 1, 75, 3, '来源：中国食物成分表（第6版）南瓜（鲜）［倭瓜，番瓜］；分类：蔬菜类及其制品-茄果瓜菜类', 2, NULL, 1, NOW()),
('', '苦瓜', 22, 1, 0, 5, 1, NULL, NULL, '来源：中国食物成分表（第6版）苦瓜（鲜）［凉瓜，癞瓜］；分类：蔬菜类及其制品-茄果瓜菜类', 2, NULL, 1, NOW()),
('', '秋葵', 25, 2, 0, 6, 2, NULL, NULL, '来源：中国食物成分表（第6版）秋葵［黄秋葵、羊角豆］；分类：蔬菜类及其制品-茄果瓜菜类', 2, NULL, 1, NOW()),
('', '洋葱', 40, 1, 0, 9, 1, NULL, NULL, '来源：中国食物成分表（第6版）洋葱（鲜）［葱头］；分类：蔬菜类及其制品-葱蒜类', 2, NULL, 1, NOW()),
('', '生姜', 46, 1, 1, 10, 3, NULL, NULL, '来源：中国食物成分表（第6版）姜（鲜）［黄姜］；分类：蔬菜类及其制品-薯芋类', 2, NULL, 1, NOW()),
('', '豆角', 34, 2, 0, 7, 2, NULL, NULL, '来源：中国食物成分表（第6版）豆角；分类：蔬菜类及其制品-鲜豆类', 2, NULL, 1, NOW()),
('', '四季豆', 31, 2, 0, 6, 2, 27, 1, '来源：中国食物成分表（第6版）四季豆（菜豆）；分类：蔬菜类及其制品-鲜豆类', 2, NULL, 4, NOW()),
('', '荷兰豆', 30, 2, 0, 5, 1, NULL, NULL, '来源：中国食物成分表（第6版）荷兰豆；分类：蔬菜类及其制品-鲜豆类', 2, NULL, 1, NOW()),
('', '莲藕', 47, 1, 0, 12, 2, NULL, NULL, '来源：中国食物成分表（第6版）藕［莲藕］；分类：蔬菜类及其制品-水生蔬菜类', 2, NULL, 1, NOW()),
('', '茭白', 26, 1, 0, 6, 2, NULL, NULL, '来源：中国食物成分表（第6版）茭白（鲜）［茭笋，茭粑］；分类：蔬菜类及其制品-水生蔬菜类', 2, NULL, 1, NOW()),
('', '芦笋', 22, 3, 0, 3, 1, 15, 0, '来源：中国食物成分表（第6版）芦笋（紫）；分类：蔬菜类及其制品-嫩茎叶花菜类', 2, NULL, 4, NOW()),
('', '金针菇', 32, 2, 0, 6, 3, NULL, NULL, '来源：中国食物成分表（第6版）金针菇（鲜）［智力菇］；分类：菌藻类-菌类', 10, NULL, 1, NOW()),
('', '平菇', 24, 2, 0, 5, 2, NULL, NULL, '来源：中国食物成分表（第6版）平菇［糙皮侧耳，青蘑］；分类：菌藻类-菌类', 10, NULL, 1, NOW()),
('', '木耳', 27, 2, 0, 6, 3, NULL, NULL, '来源：中国食物成分表（第6版）木耳（水发）［黑木耳，云耳］；分类：菌藻类-菌类', 10, NULL, 1, NOW()),
('', '银耳', 261, 10, 1, 67, 30, NULL, NULL, '来源：中国食物成分表（第6版）银耳（干）［白木耳］；分类：菌藻类-菌类', 10, NULL, 3, NOW()),
('', '海带', 13, 1, 0, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）海带（鲜）［江白菜］；分类：菌藻类-藻类', 10, NULL, 1, NOW()),
('', '橘子', 45, 1, 0, 10, 1, 43, 4, '来源：中国食物成分表（第6版）蜜橘；分类：水果类及其制品-柑橘类', 5, NULL, 4, NOW()),
('', '柠檬', 37, 1, 1, 6, 1, NULL, NULL, '来源：中国食物成分表（第6版）柠檬；分类：水果类及其制品-柑橘类', 5, NULL, 1, NOW()),
('', '葡萄', 51, 0, 0, 12, 0, 43, 5, '来源：中国食物成分表（第6版）葡萄（巨峰）；分类：水果类及其制品-浆果类', 5, NULL, 4, NOW()),
('', '草莓', 32, 1, 0, 7, 1, NULL, NULL, '来源：中国食物成分表（第6版）草莓［洋莓，凤阳草莓］；分类：水果类及其制品-浆果类', 5, NULL, 1, NOW()),
('', '猕猴桃', 61, 1, 1, 14, 3, 52, 6, '来源：中国食物成分表（第6版）中华猕猴桃［毛叶猕猴桃］；分类：水果类及其制品-浆果类', 5, NULL, 4, NOW()),
('', '桑葚', 57, 2, 0, 14, 4, NULL, NULL, '来源：中国食物成分表（第6版）桑葚（代表值）；分类：水果类及其制品-浆果类', 5, NULL, 3, NOW()),
('', '桃', 42, 1, 0, 10, 1, 28, 2, '来源：中国食物成分表（第6版）桃（代表值）；分类：水果类及其制品-核果类', 5, NULL, 4, NOW()),
('', '樱桃', 46, 1, 0, 10, 0, 22, 2, '来源：中国食物成分表（第6版）樱桃；分类：水果类及其制品-核果类', 5, NULL, 4, NOW()),
('', '枣', 125, 1, 0, 30, 2, 42, 12, '来源：中国食物成分表（第6版）枣（鲜）；分类：水果类及其制品-核果类', 5, NULL, 1, NOW()),
('', '西瓜', 31, 0, 0, 7, 0, 72, 5, '来源：中国食物成分表（第6版）西瓜（代表值）；分类：水果类及其制品-瓜果类', 5, NULL, 1, NOW()),
('', '芒果', 35, 1, 0, 8, 1, 55, 4, '来源：中国食物成分表（第6版）芒果［抹猛果，望果］；分类：水果类及其制品-热带亚热带水果', 5, NULL, 4, NOW()),
('', '菠萝', 44, 0, 0, 11, 1, 66, 6, '来源：中国食物成分表（第6版）菠萝［凤梨，地菠萝］；分类：水果类及其制品-热带亚热带水果', 5, NULL, 1, NOW()),
('', '火龙果', 55, 1, 0, 13, 2, NULL, NULL, '来源：中国食物成分表（第6版）火龙果［仙蜜果、红龙果］；分类：水果类及其制品-热带亚热带水果', 5, NULL, 1, NOW()),
('', '荔枝', 71, 1, 0, 17, 0, NULL, NULL, '来源：中国食物成分表（第6版）荔枝；分类：水果类及其制品-热带亚热带水果', 5, NULL, 1, NOW()),
('', '龙眼', 71, 1, 0, 17, 0, NULL, NULL, '来源：中国食物成分表（第6版）桂圆；分类：水果类及其制品-热带亚热带水果', 5, NULL, 1, NOW()),
('', '木瓜', 29, 0, 0, 7, 1, NULL, NULL, '来源：中国食物成分表（第6版）木瓜［番木瓜］；分类：水果类及其制品-热带亚热带水果', 5, NULL, 1, NOW()),
('', '杨梅', 30, 1, 0, 7, 1, NULL, NULL, '来源：中国食物成分表（第6版）杨梅［树梅，山杨梅］；分类：水果类及其制品-热带亚热带水果', 5, NULL, 1, NOW()),
('', '猪瘦肉', 143, 20, 6, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）猪肉（瘦）；分类：畜肉类及其制品-猪', 3, NULL, 2, NOW()),
('', '猪五花', 339, 14, 31, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）猪肉（奶面）［硬五花］；分类：畜肉类及其制品-猪', 3, NULL, 1, NOW()),
('', '猪小排', 351, 14, 33, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）猪小排（良杂猪）；分类：畜肉类及其制品-猪', 3, NULL, 1, NOW()),
('', '猪肝', 126, 19, 5, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）猪肝；分类：畜肉类及其制品-猪', 3, NULL, 2, NOW()),
('', '牛里脊', 107, 22, 1, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）牛肉（里脊肉）［牛柳］；分类：畜肉类及其制品-牛', 3, NULL, 2, NOW()),
('', '牛腩', 332, 17, 29, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）牛肉（腹部肉）［牛腩］；分类：畜肉类及其制品-牛', 3, NULL, 2, NOW()),
('', '羊肉', 139, 18, 6, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）羊肉（代表值，fat7g）；分类：畜肉类及其制品-羊', 3, NULL, 2, NOW()),
('', '兔肉', 102, 20, 2, 1, 0, NULL, NULL, '来源：中国食物成分表（第6版）兔肉；分类：畜肉类及其制品-其他', 3, NULL, 2, NOW()),
('', '鸡腿', 146, 20, 7, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡腿；分类：禽肉类及其制品-鸡', 3, NULL, 2, NOW()),
('', '鸡翅', 202, 19, 12, 6, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡翅；分类：禽肉类及其制品-鸡', 3, NULL, 2, NOW()),
('', '鸡爪', 254, 24, 16, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡爪；分类：禽肉类及其制品-鸡', 3, NULL, 2, NOW()),
('', '鸭肉', 240, 16, 20, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸭（代表值）；分类：禽肉类及其制品-鸭', 3, NULL, 2, NOW()),
('', '鹅肉', 251, 18, 20, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鹅；分类：禽肉类及其制品-鹅', 3, NULL, 2, NOW()),
('', '鸡蛋白', 60, 12, 0, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡蛋白；分类：蛋类及其制品-鸡蛋', 7, NULL, 1, NOW()),
('', '鸡蛋黄', 328, 15, 28, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸡蛋黄；分类：蛋类及其制品-鸡蛋', 7, NULL, 2, NOW()),
('', '鸭蛋', 180, 13, 13, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）鸭蛋；分类：蛋类及其制品-鸭蛋', 7, NULL, 1, NOW()),
('', '鹌鹑蛋', 160, 13, 11, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）鹌鹑蛋；分类：蛋类及其制品-鹌鹑蛋', 7, NULL, 1, NOW()),
('', '全脂奶粉', 482, 20, 22, 50, NULL, NULL, NULL, '来源：中国食物成分表（第6版）全脂奶粉（代表值）；分类：乳类及其制品-奶粉', 4, NULL, 2, NOW()),
('', '黄油', 888, 1, 98, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）黄油；分类：乳类及其制品-奶油', 4, NULL, 1, NOW()),
('', '炼乳', 332, 8, 9, 55, 0, NULL, NULL, '来源：中国食物成分表（第6版）炼乳（甜，罐头）；分类：乳类及其制品-其他', 4, NULL, 1, NOW()),
('', '北豆腐', 116, 9, 8, 3, NULL, NULL, NULL, '来源：中国食物成分表（第6版）豆腐（北豆腐）；分类：干豆类及其制品-大豆', 6, NULL, 1, NOW()),
('', '南豆腐', 87, 6, 6, 4, NULL, NULL, NULL, '来源：中国食物成分表（第6版）豆腐（南豆腐）；分类：干豆类及其制品-大豆', 6, NULL, 1, NOW()),
('', '内酯豆腐', 50, 5, 2, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）豆腐（内酯）；分类：干豆类及其制品-大豆', 6, NULL, 1, NOW()),
('', '豆腐干', 197, 15, 11, 10, NULL, 24, 2, '来源：中国食物成分表（第6版）豆腐干（代表值）；分类：干豆类及其制品-大豆', 6, NULL, 4, NOW()),
('', '千张', 262, 24, 16, 6, 1, NULL, NULL, '来源：中国食物成分表（第6版）千张［百页］；分类：干豆类及其制品-大豆', 6, NULL, 2, NOW()),
('', '腐竹', 461, 45, 22, 22, 1, NULL, NULL, '来源：中国食物成分表（第6版）腐竹；分类：干豆类及其制品-大豆', 6, NULL, 2, NOW()),
('', '油豆腐', 245, 17, 18, 5, 1, NULL, NULL, '来源：中国食物成分表（第6版）油豆腐；分类：干豆类及其制品-大豆', 6, NULL, 2, NOW()),
('', '黄豆', 390, 35, 16, 34, 16, 18, 3, '来源：中国食物成分表（第6版）黄豆［大豆］；分类：干豆类及其制品-大豆', 6, NULL, 2, NOW()),
('', '绿豆', 329, 22, 1, 62, 6, 27, 15, '来源：中国食物成分表（第6版）绿豆（干）；分类：干豆类及其制品-绿豆', 6, NULL, 2, NOW()),
('', '赤小豆', 324, 20, 1, 63, 8, NULL, NULL, '来源：中国食物成分表（第6版）赤小豆（干）［小豆，红小豆］；分类：干豆类及其制品-赤豆', 6, NULL, 2, NOW()),
('', '黑豆', 401, 36, 16, 34, 10, NULL, NULL, '来源：中国食物成分表（第6版）黑豆（干）［黑大豆］；分类：干豆类及其制品-大豆', 6, NULL, 2, NOW()),
('', '鲈鱼', 105, 19, 3, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鲈鱼［鲈花］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '草鱼', 113, 17, 5, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）草鱼；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '鲫鱼', 108, 17, 3, 4, 0, NULL, NULL, '来源：中国食物成分表（第6版）鲫鱼［喜头鱼、海附鱼］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '鲤鱼', 109, 18, 4, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鲤鱼［鲤拐子］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '鲢鱼', 104, 18, 4, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鲢鱼［白鲢、胖子、连子鱼］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '鳙鱼', 100, 15, 2, 5, 0, NULL, NULL, '来源：中国食物成分表（第6版）鳙鱼［胖头鱼、摆佳鱼、花鲢鱼］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '鳜鱼', 117, 20, 4, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）鳜鱼［桂鱼、花鲫鱼］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '黄鳝', 89, 18, 1, 1, 0, NULL, NULL, '来源：中国食物成分表（第6版）黄鳝［鳝鱼］；分类：鱼虾蟹贝类-鱼', 8, NULL, 2, NOW()),
('', '虾仁', 199, 21, 1, 28, 0, NULL, NULL, '来源：中国食物成分表（第6版）虾仁；分类：鱼虾蟹贝类-虾', 8, NULL, 2, NOW()),
('', '基围虾', 101, 18, 1, 4, 0, NULL, NULL, '来源：中国食物成分表（第6版）基围虾；分类：鱼虾蟹贝类-虾', 8, NULL, 2, NOW()),
('', '河蟹', 103, 18, 3, 2, 0, NULL, NULL, '来源：中国食物成分表（第6版）河蟹；分类：鱼虾蟹贝类-蟹', 8, NULL, 2, NOW()),
('', '扇贝', 60, 11, 1, 3, 0, NULL, NULL, '来源：中国食物成分表（第6版）扇贝（鲜）；分类：鱼虾蟹贝类-贝', 8, NULL, 1, NOW()),
('', '海参', 25, 6, 0, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）海参（水浸）；分类：鱼虾蟹贝类-其他', 8, NULL, 1, NOW()),
('', '核桃', 646, 15, 59, 19, 10, NULL, NULL, '来源：中国食物成分表（第6版）核桃（干）［胡桃］；分类：坚果种子类-树坚果', 9, NULL, 3, NOW()),
('', '榛子', 561, 20, 45, 24, 10, NULL, NULL, '来源：中国食物成分表（第6版）榛子（干）；分类：坚果种子类-树坚果', 9, NULL, 2, NOW()),
('', '葵花子', 609, 24, 50, 19, 6, NULL, NULL, '来源：中国食物成分表（第6版）葵花子（生）；分类：坚果种子类-种子', 9, NULL, 2, NOW()),
('', '黑芝麻', 559, 19, 46, 24, 14, NULL, NULL, '来源：中国食物成分表（第6版）芝麻子（黑）；分类：坚果种子类-种子', 9, NULL, 2, NOW()),
('', '白芝麻', 536, 18, 40, 32, 10, NULL, NULL, '来源：中国食物成分表（第6版）芝麻子（白）；分类：坚果种子类-种子', 9, NULL, 2, NOW()),
('', '花生油', 899, NULL, 100, 0, NULL, NULL, NULL, '来源：中国食物成分表（第6版）花生油；分类：植物油-植物油', 11, NULL, 1, NOW()),
('', '橄榄油', 899, NULL, 100, 0, 0, NULL, NULL, '来源：中国食物成分表（第6版）橄榄油；分类：植物油-植物油', 11, NULL, 1, NOW());
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='米饭' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高纤维' WHERE food_name='糙米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高纤维,低GI' WHERE food_name='黑米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='糯米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='小米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白' WHERE food_name='薏米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='藜麦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高纤维,低GI' WHERE food_name='荞麦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高纤维,低GI' WHERE food_name='大麦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='馒头' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,低GI' WHERE food_name='挂面' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,低GI' WHERE food_name='面条' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白' WHERE food_name='小麦粉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='荞麦面' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高纤维,低GI' WHERE food_name='燕麦片' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='玉米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='玉米面' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='红薯' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='马铃薯' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='山药' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='芋头' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,低GI' WHERE food_name='粉丝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,低GI' WHERE food_name='米粉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='大白菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='小白菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='油菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='菠菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='生菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='西兰花' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='菜花' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='芥蓝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='圆白菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='紫甘蓝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='芹菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='韭菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='黄瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='番茄' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='茄子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='青椒' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='甜椒' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='西葫芦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='冬瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='南瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='苦瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='秋葵' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='胡萝卜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='白萝卜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='洋葱' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='大葱' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='大蒜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='生姜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='豆角' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='四季豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='荷兰豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白,高纤维' WHERE food_name='毛豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='黄豆芽' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='绿豆芽' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='莲藕' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='茭白' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='芦笋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高纤维' WHERE food_name='香菇' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='金针菇' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='平菇' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='双孢蘑菇' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='木耳' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高纤维' WHERE food_name='银耳' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='海带' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白,高纤维' WHERE food_name='紫菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='苹果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='梨' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='香蕉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='橙子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='橘子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='柚子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='柠檬' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='葡萄' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='草莓' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='猕猴桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高纤维' WHERE food_name='桑葚' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='樱桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,低GI' WHERE food_name='枣' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='西瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='哈密瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='芒果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='菠萝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='火龙果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='荔枝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='龙眼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='木瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高纤维' WHERE food_name='石榴' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='柿子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='杨梅' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='猪里脊' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='猪瘦肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='猪五花' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='猪小排' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白' WHERE food_name='猪肝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='牛里脊' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='牛腩' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='牛肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='羊肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='兔肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鸡胸肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸡腿' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸡翅' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸡爪' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸭肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鹅肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸡蛋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='鸡蛋白' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸡蛋黄' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鸭蛋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='鹌鹑蛋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='松花蛋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='纯牛奶' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,低GI' WHERE food_name='酸奶' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='奶酪' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='全脂奶粉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低GI' WHERE food_name='豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量' WHERE food_name='北豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量' WHERE food_name='南豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='内酯豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='豆浆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,低GI' WHERE food_name='豆腐干' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='千张' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='腐竹' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白' WHERE food_name='油豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维,低GI' WHERE food_name='黄豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白,高纤维,低GI' WHERE food_name='绿豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白,高纤维' WHERE food_name='赤小豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='黑豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鲈鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,高蛋白' WHERE food_name='草鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鲫鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鲤鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鲢鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鳙鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鳜鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='黄鳝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂,高蛋白' WHERE food_name='虾仁' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='基围虾' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='河蟹' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='扇贝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='蛤蜊' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂,高蛋白' WHERE food_name='鱿鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低热量,低脂' WHERE food_name='海参' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维,低GI' WHERE food_name='花生仁' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='核桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='杏仁' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维,低GI' WHERE food_name='腰果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='榛子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='开心果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='葵花子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='南瓜子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='黑芝麻' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='高蛋白,高纤维' WHERE food_name='白芝麻' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET health_tags='低脂' WHERE food_name='板栗' AND food_zl LIKE '来源：中国食物成分表%';
-- 青禾食光 · 菜品（菜谱）库：建表 + 51 条数据（含图 25 条）
-- 营养口径：按「示例配方」用中国食物成分表食材数据计算，再除以估算成品重量（含加水），误差约 ±15%；
-- 未计油盐调味，GI/GL 对混合菜不适用，故不填。
-- 图片约定同食材；无图菜品 dish_pic 为 NULL，前端需兜底。

CREATE TABLE IF NOT EXISTS `wx_dish` (
  `dish_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '菜品ID',
  `dish_name` varchar(64) NOT NULL COMMENT '菜品名称',
  `dish_en` varchar(128) DEFAULT NULL COMMENT '英文名',
  `meal_type` varchar(16) DEFAULT NULL COMMENT '餐次：早餐/午餐/晚餐/加餐',
  `cooking_method` varchar(16) DEFAULT NULL COMMENT '烹饪方式：蒸/炒/炖/煎/烤/凉拌',
  `dish_pic` varchar(255) DEFAULT NULL COMMENT '菜品图片',
  `dish_nl` int(11) DEFAULT NULL COMMENT '热量 千卡/100克',
  `dish_dbz` decimal(5,1) DEFAULT NULL COMMENT '蛋白质 克/100克',
  `dish_zf` decimal(5,1) DEFAULT NULL COMMENT '脂肪 克/100克',
  `dish_ts` decimal(5,1) DEFAULT NULL COMMENT '碳水化合物 克/100克',
  `dish_qw` decimal(5,1) DEFAULT NULL COMMENT '膳食纤维 克/100克',
  `dish_tags` varchar(128) DEFAULT NULL COMMENT '健康标签',
  `dish_ingredients` varchar(512) DEFAULT NULL COMMENT '示例配方（食材与克重）',
  `dish_total_kcal` decimal(7,1) DEFAULT NULL COMMENT '整份热量',
  `dish_weight` decimal(7,1) DEFAULT NULL COMMENT '成品估算重量（克）',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`dish_id`),
  KEY `idx_dish_meal` (`meal_type`),
  KEY `idx_dish_nl` (`dish_nl`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品库（推荐餐品用）';

INSERT INTO wx_dish (dish_pic, dish_name, dish_en, meal_type, cooking_method, dish_nl, dish_dbz, dish_zf, dish_ts, dish_qw, dish_tags, dish_ingredients, dish_total_kcal, dish_weight, create_time) VALUES
('/profile/upload/2026/11/03/dish_056_20261103120000A056.jpg', '牛奶燕麦粥', 'Milk oatmeal', '早餐', '炖', 101, 4.2, 3.2, 14.4, 0.8, '低热量,低脂', '纯牛奶200g、燕麦片30g', 231.4, 230.0, NOW()),
('', '小米粥', 'Millet porridge', '早餐', '炖', 37, 0.9, 0.3, 7.7, 0.2, '低热量,低脂', '小米40g', 144.4, 390.0, NOW()),
('', '皮蛋瘦肉粥', 'Century egg pork porridge', '早餐', '炖', 48, 2.8, 1.2, 6.5, 0.0, '低热量,低脂', '稻米30g、猪瘦肉20g、松花蛋30g', 183.7, 380.0, NOW()),
('/profile/upload/2026/11/03/dish_057_20261103120000A057.jpg', '水煮蛋', 'Boiled egg', '早餐', '蒸', 139, 13.1, 8.6, 2.4, 0.0, '高蛋白', '鸡蛋50g', 69.5, 50.0, NOW()),
('/profile/upload/2026/11/03/dish_058_20261103120000A058.jpg', '番茄鸡蛋面', 'Tomato egg noodles', '早餐', '炒', 137, 5.2, 3.2, 22.3, 0.3, '低脂', '面条100g、番茄100g、鸡蛋50g、花生油5g', 430.4, 315.0, NOW()),
('/profile/upload/2026/11/03/dish_059_20261103120000A059.jpg', '蔬菜鸡蛋饼', 'Vegetable egg pancake', '早餐', '炒', 190, 8.4, 6.2, 25.6, 0.8, '', '小麦粉50g、鸡蛋50g、胡萝卜30g、菠菜30g、花生油5g', 314.0, 165.0, NOW()),
('', '酸奶水果杯', 'Yogurt fruit cup', '早餐', '炒', 77, 2.2, 1.6, 13.6, 0.5, '低热量,低脂', '酸奶150g、草莓50g、香蕉50g', 191.5, 250.0, NOW()),
('', '芹菜猪肉包子', 'Pork celery steamed bun', '早餐', '炒', 230, 11.2, 4.0, 37.6, 0.6, '低脂', '小麦粉60g、猪瘦肉30g、芹菜30g、花生油2g', 280.2, 122.0, NOW()),
('', '蒸红薯', 'Steamed sweet potato', '早餐', '蒸', 61, 0.7, 0.2, 15.3, 0.0, '低热量,低脂', '红薯200g', 122.0, 200.0, NOW()),
('', '豆浆', 'Soy milk', '早餐', '炒', 31, 3.0, 1.6, 1.2, 0.0, '低热量,低脂', '豆浆250g', 77.5, 250.0, NOW()),
('/profile/upload/2026/11/03/dish_060_20261103120000A060.jpg', '番茄炒蛋', 'Tomato scrambled eggs', '午餐', '炒', 84, 4.8, 6.1, 2.9, 0.0, '低热量', '番茄200g、鸡蛋100g、花生油10g', 258.9, 310.0, NOW()),
('/profile/upload/2026/11/03/dish_061_20261103120000A061.jpg', '青椒炒肉', 'Stir-fried pork with green pepper', '午餐', '炒', 96, 8.3, 5.7, 3.6, 0.0, '低热量', '青椒150g、猪瘦肉100g、花生油8g', 247.9, 258.0, NOW()),
('', '鱼香肉丝', 'Yuxiang shredded pork', '午餐', '炒', 106, 8.4, 6.4, 4.4, 0.7, '低热量', '猪瘦肉100g、木耳50g、胡萝卜50g、青椒50g、花生油10g', 276.9, 260.0, NOW()),
('/profile/upload/2026/11/03/dish_062_20261103120000A062.jpg', '宫保鸡丁', 'Kung Pao chicken', '午餐', '炒', 177, 17.4, 10.6, 3.3, 0.7, '高蛋白', '鸡胸肉120g、花生仁20g、黄瓜50g、花生油10g', 354.3, 200.0, NOW()),
('/profile/upload/2026/11/03/dish_063_20261103120000A063.jpg', '麻婆豆腐', 'Mapo tofu', '午餐', '炒', 115, 8.2, 8.1, 3.0, 0.0, '低热量', '豆腐200g、牛肉30g、花生油8g', 273.8, 238.0, NOW()),
('/profile/upload/2026/11/03/dish_064_20261103120000A064.jpg', '红烧肉', 'Braised pork belly', '午餐', '炒', 366, 13.0, 33.9, 2.1, 0.0, '高蛋白', '猪五花100g、花生油5g', 383.9, 105.0, NOW()),
('/profile/upload/2026/11/03/dish_065_20261103120000A065.jpg', '回锅肉', 'Twice-cooked pork', '午餐', '炒', 175, 6.4, 15.2, 3.8, 0.0, '', '猪五花80g、青椒100g、花生油3g', 320.2, 183.0, NOW()),
('', '清蒸鲈鱼', 'Steamed sea bass', '午餐', '蒸', 124, 18.1, 5.8, 0.0, 0.0, '高蛋白', '鲈鱼200g、花生油5g', 254.9, 205.0, NOW()),
('/profile/upload/2026/11/03/dish_066_20261103120000A066.jpg', '白灼虾', 'Boiled shrimp', '午餐', '蒸', 101, 18.2, 1.4, 3.9, 0.0, '低热量,低脂,高蛋白', '基围虾200g', 202.0, 200.0, NOW()),
('', '香煎鸡胸肉', 'Pan-seared chicken breast', '午餐', '煎', 143, 23.8, 5.1, 0.6, 0.0, '高蛋白', '鸡胸肉150g、橄榄油5g', 221.9, 155.0, NOW()),
('', '土豆炖牛肉', 'Beef stew with potato', '午餐', '炖', 170, 7.0, 11.4, 10.2, 0.7, '', '牛腩100g、马铃薯150g、胡萝卜50g、花生油5g', 518.0, 305.0, NOW()),
('', '香菇滑鸡', 'Steamed chicken with shiitake', '午餐', '炒', 129, 12.5, 8.1, 2.0, 1.3, '高蛋白', '鸡腿120g、香菇80g、花生油8g', 267.9, 208.0, NOW()),
('/profile/upload/2026/11/03/dish_067_20261103120000A067.jpg', '蒜蓉西兰花', 'Garlic broccoli', '午餐', '炒', 64, 3.4, 4.2, 4.7, 0.1, '低热量,低脂', '西兰花200g、大蒜10g、花生油8g', 138.7, 218.0, NOW()),
('/profile/upload/2026/11/03/dish_068_20261103120000A068.jpg', '清炒菠菜', 'Stir-fried spinach', '午餐', '炒', 62, 2.5, 4.1, 4.3, 1.6, '低热量,低脂', '菠菜200g、花生油8g', 127.9, 208.0, NOW()),
('', '醋溜白菜', 'Vinegar cabbage', '午餐', '炒', 47, 1.6, 3.3, 3.3, 0.9, '低热量,低脂', '大白菜250g、花生油8g', 121.9, 258.0, NOW()),
('/profile/upload/2026/11/03/dish_069_20261103120000A069.jpg', '地三鲜', 'Di San Xian', '午餐', '炒', 85, 1.6, 4.8, 9.7, 0.9, '低热量,低脂', '马铃薯100g、茄子100g、青椒50g、花生油12g', 222.9, 262.0, NOW()),
('', '干煸豆角', 'Dry-fried green beans', '午餐', '炒', 75, 2.4, 4.9, 6.4, 2.0, '低热量,低脂', '豆角200g、花生油10g', 157.9, 210.0, NOW()),
('', '家常豆腐', 'Home-style tofu', '午餐', '炒', 104, 5.6, 7.8, 3.5, 0.0, '低热量', '豆腐200g、青椒30g、花生油8g', 246.5, 238.0, NOW()),
('/profile/upload/2026/11/03/dish_070_20261103120000A070.jpg', '凉拌黄瓜', 'Smashed cucumber salad', '午餐', '凉拌', 29, 0.8, 1.7, 2.9, 0.5, '低热量,低脂', '黄瓜200g、芝麻油3g', 58.9, 203.0, NOW()),
('', '凉拌木耳', 'Wood ear salad', '午餐', '凉拌', 47, 1.6, 2.1, 6.6, 2.5, '低热量,低脂', '木耳150g、芝麻油3g、大蒜5g', 73.8, 158.0, NOW()),
('/profile/upload/2026/11/03/dish_071_20261103120000A071.jpg', '清炒虾仁', 'Stir-fried shrimp', '午餐', '炒', 182, 15.2, 4.3, 20.7, 0.1, '低脂,高蛋白', '虾仁150g、黄瓜50g、花生油8g', 378.4, 208.0, NOW()),
('/profile/upload/2026/11/03/dish_072_20261103120000A072.jpg', '蛋炒饭', 'Egg fried rice', '午餐', '炒', 135, 4.7, 5.0, 18.2, 0.5, '低脂', '米饭150g、鸡蛋50g、胡萝卜30g、豌豆20g、花生油8g', 349.3, 258.0, NOW()),
('/profile/upload/2026/11/03/dish_073_20261103120000A073.jpg', '牛肉面', 'Beef noodles', '午餐', '炒', 151, 6.0, 6.3, 17.6, 0.2, '', '挂面100g、牛腩80g、小白菜50g、花生油3g', 652.6, 433.0, NOW()),
('/profile/upload/2026/11/03/dish_074_20261103120000A074.jpg', '荞麦凉面', 'Cold buckwheat noodles', '午餐', '炒', 137, 4.3, 2.2, 26.2, 0.1, '低脂', '荞麦面100g、黄瓜50g、花生油3g', 375.0, 273.0, NOW()),
('', '杂粮饭', 'Mixed grain rice', '午餐', '炒', 118, 2.8, 0.7, 25.7, 0.8, '低热量,低脂', '稻米50g、糙米50g、黑米30g', 449.3, 380.0, NOW()),
('', '紫菜蛋花汤', 'Nori egg drop soup', '午餐', '炖', 16, 1.2, 1.1, 0.7, 0.2, '低热量,低脂', '紫菜5g、鸡蛋30g、芝麻油2g', 72.2, 437.0, NOW()),
('/profile/upload/2026/11/03/dish_075_20261103120000A075.jpg', '番茄鸡蛋汤', 'Tomato egg soup', '午餐', '炖', 20, 1.5, 1.3, 0.9, 0.0, '低热量,低脂', '番茄100g、鸡蛋50g、芝麻油2g', 102.5, 502.0, NOW()),
('', '冬瓜排骨汤', 'Winter melon rib soup', '午餐', '炖', 46, 1.8, 4.1, 0.6, 0.0, '低热量,低脂', '猪小排100g、冬瓜200g', 371.0, 800.0, NOW()),
('', '玉米胡萝卜汤', 'Corn carrot soup', '午餐', '炖', 32, 1.7, 0.5, 5.6, 0.7, '低热量,低脂', '玉米150g、胡萝卜100g、猪瘦肉30g', 249.9, 780.0, NOW()),
('/profile/upload/2026/11/03/dish_080_20261103120000A080.jpg', '豆腐蔬菜汤', 'Tofu vegetable soup', '午餐', '炖', 24, 1.5, 1.4, 1.6, 0.2, '低热量,低脂', '豆腐100g、菠菜50g、胡萝卜30g、芝麻油2g', 127.7, 532.0, NOW()),
('/profile/upload/2026/11/03/dish_076_20261103120000A076.jpg', '白菜豆腐汤', 'Cabbage tofu soup', '晚餐', '炖', 22, 1.5, 1.3, 1.4, 0.2, '低热量,低脂', '大白菜150g、豆腐100g、芝麻油2g', 132.0, 602.0, NOW()),
('', '海带豆腐汤', 'Kelp tofu soup', '晚餐', '炖', 22, 1.4, 1.5, 0.9, 0.0, '低热量,低脂', '海带50g、豆腐100g、芝麻油2g', 108.5, 502.0, NOW()),
('', '冬瓜虾仁汤', 'Winter melon shrimp soup', '晚餐', '炖', 23, 1.8, 0.4, 3.1, 0.0, '低热量,低脂', '冬瓜200g、虾仁50g、芝麻油2g', 137.5, 602.0, NOW()),
('', '香菇青菜', 'Shiitake with bok choy', '晚餐', '炒', 42, 1.6, 3.1, 3.1, 0.9, '低热量,低脂', '香菇80g、小白菜200g、花生油8g', 120.7, 288.0, NOW()),
('/profile/upload/2026/11/03/dish_077_20261103120000A077.jpg', '清蒸鸡胸肉', 'Steamed chicken breast', '晚餐', '蒸', 116, 23.8, 1.9, 0.9, 0.1, '低热量,低脂,高蛋白', '鸡胸肉150g、生姜5g', 179.3, 155.0, NOW()),
('/profile/upload/2026/11/03/dish_078_20261103120000A078.jpg', '水果沙拉', 'Fruit salad', '加餐', '凉拌', 69, 1.2, 0.8, 15.4, 1.4, '低热量,低脂', '苹果100g、香蕉50g、猕猴桃50g、酸奶50g', 173.0, 250.0, NOW()),
('/profile/upload/2026/11/03/dish_079_20261103120000A079.jpg', '蔬菜沙拉', 'Vegetable salad', '加餐', '凉拌', 31, 1.1, 2.2, 2.3, 0.1, '低热量,低脂', '生菜100g、番茄100g、黄瓜50g、橄榄油5g', 80.0, 255.0, NOW()),
('', '坚果酸奶', 'Nuts with yogurt', '加餐', '炒', 135, 4.1, 7.3, 13.6, 0.8, '', '酸奶150g、核桃10g、杏仁5g', 222.5, 165.0, NOW()),
('/profile/upload/2026/11/03/dish_081_20261103120000A081.jpg', '水煮玉米', 'Boiled corn', '加餐', '蒸', 112, 4.0, 1.2, 22.8, 2.9, '低热量,低脂', '玉米200g', 224.0, 200.0, NOW()),
('', '蒸山药', 'Steamed Chinese yam', '加餐', '蒸', 57, 1.9, 0.2, 12.4, 0.8, '低热量,低脂', '山药200g', 114.0, 200.0, NOW()),
('', '苹果', 'Apple', '加餐', '炒', 53, 0.4, 0.2, 13.7, 1.7, '低热量,低脂', '苹果200g', 106.0, 200.0, NOW());

UPDATE wx_food SET food_pic=NULL WHERE food_pic='';
UPDATE wx_dish SET dish_pic=NULL WHERE dish_pic='';
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time) SELECT '菜品管理',2021,2,'dish','wxapi/dish/index',1,0,'C','0','0','wxapi:dish:list','#','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:dish:list');
SET @dish_menu_id=(SELECT menu_id FROM sys_menu WHERE perms='wxapi:dish:list' LIMIT 1);
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time) SELECT '菜品查询',@dish_menu_id,1,'#','',1,0,'F','0','0','wxapi:dish:query','#','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:dish:query');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time) SELECT '菜品新增',@dish_menu_id,2,'#','',1,0,'F','0','0','wxapi:dish:add','#','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:dish:add');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time) SELECT '菜品修改',@dish_menu_id,3,'#','',1,0,'F','0','0','wxapi:dish:edit','#','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:dish:edit');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time) SELECT '菜品删除',@dish_menu_id,4,'#','',1,0,'F','0','0','wxapi:dish:remove','#','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:dish:remove');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time) SELECT '菜品导出',@dish_menu_id,5,'#','',1,0,'F','0','0','wxapi:dish:export','#','admin',NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:dish:export');
-- 普通角色（common）授权菜品菜单；admin 为超级管理员，无需重复授权
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, m.menu_id FROM sys_menu m
WHERE (m.menu_id=2021 OR m.perms IN ('wxapi:dish:list','wxapi:dish:query','wxapi:dish:add','wxapi:dish:edit','wxapi:dish:remove','wxapi:dish:export'))
  AND EXISTS (SELECT 1 FROM sys_role WHERE role_id=2)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=2 AND rm.menu_id=m.menu_id);
-- BEGIN WEB IMAGE UPDATES
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_056_20261103180000A001.jpg' WHERE food_name='黑米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_057_20261103180000A002.jpg' WHERE food_name='糯米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_058_20261103180000A003.jpg' WHERE food_name='小米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_059_20261103180000A004.jpg' WHERE food_name='薏米' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_060_20261103180000A005.jpg' WHERE food_name='藜麦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_061_20261103180000A006.jpg' WHERE food_name='荞麦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_062_20261103180000A007.jpg' WHERE food_name='大麦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_063_20261103180000A008.jpg' WHERE food_name='挂面' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_064_20261103180000A009.jpg' WHERE food_name='面条' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_065_20261103180000A010.jpg' WHERE food_name='小麦粉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_067_20261103180000A012.jpg' WHERE food_name='芋头' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_068_20261103180000A013.jpg' WHERE food_name='粉丝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_069_20261103180000A014.jpg' WHERE food_name='米粉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_070_20261103180000A015.jpg' WHERE food_name='大白菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_071_20261103180000A016.jpg' WHERE food_name='小白菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_072_20261103180000A017.jpg' WHERE food_name='油菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_073_20261103180000A018.jpg' WHERE food_name='菜花' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_074_20261103180000A019.jpg' WHERE food_name='芥蓝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_075_20261103180000A020.jpg' WHERE food_name='圆白菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_076_20261103180000A021.jpg' WHERE food_name='紫甘蓝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_077_20261103180000A022.jpg' WHERE food_name='芹菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_078_20261103180000A023.jpg' WHERE food_name='韭菜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_079_20261103180000A024.jpg' WHERE food_name='青椒' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_080_20261103180000A025.jpg' WHERE food_name='西葫芦' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_082_20261103180000A027.jpg' WHERE food_name='苦瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_083_20261103180000A028.jpg' WHERE food_name='秋葵' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_084_20261103180000A029.jpg' WHERE food_name='洋葱' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_085_20261103180000A030.jpg' WHERE food_name='生姜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_086_20261103180000A031.jpg' WHERE food_name='豆角' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_090_20261103180000A035.jpg' WHERE food_name='茭白' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_091_20261103180000A036.jpg' WHERE food_name='芦笋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_093_20261103180000A038.jpg' WHERE food_name='平菇' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_096_20261103180000A041.jpg' WHERE food_name='海带' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_097_20261103180000A042.jpg' WHERE food_name='橘子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_098_20261103180000A043.jpg' WHERE food_name='柠檬' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_099_20261103180000A044.jpg' WHERE food_name='葡萄' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_100_20261103180000A045.jpg' WHERE food_name='草莓' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_101_20261103180000A046.jpg' WHERE food_name='猕猴桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_102_20261103180000A047.jpg' WHERE food_name='桑葚' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_103_20261103180000A048.jpg' WHERE food_name='桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_104_20261103180000A049.jpg' WHERE food_name='樱桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_105_20261103180000A050.jpg' WHERE food_name='枣' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_106_20261103180000A051.jpg' WHERE food_name='西瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_107_20261103180000A052.jpg' WHERE food_name='芒果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_108_20261103180000A053.jpg' WHERE food_name='菠萝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_109_20261103180000A054.jpg' WHERE food_name='火龙果' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_110_20261103180000A055.jpg' WHERE food_name='荔枝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_111_20261103180000A056.jpg' WHERE food_name='龙眼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_112_20261103180000A057.jpg' WHERE food_name='木瓜' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_114_20261103180000A059.jpg' WHERE food_name='猪瘦肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_115_20261103180000A060.jpg' WHERE food_name='猪五花' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_116_20261103180000A061.jpg' WHERE food_name='猪小排' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_118_20261103180000A063.jpg' WHERE food_name='牛里脊' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_121_20261103180000A066.jpg' WHERE food_name='兔肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_122_20261103180000A067.jpg' WHERE food_name='鸡腿' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_123_20261103180000A068.jpg' WHERE food_name='鸡翅' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_124_20261103180000A069.jpg' WHERE food_name='鸡爪' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_125_20261103180000A070.jpg' WHERE food_name='鸭肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_126_20261103180000A071.jpg' WHERE food_name='鹅肉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_127_20261103180000A072.jpg' WHERE food_name='鸡蛋白' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_128_20261103180000A073.jpg' WHERE food_name='鸡蛋黄' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_129_20261103180000A074.jpg' WHERE food_name='鸭蛋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_130_20261103180000A075.jpg' WHERE food_name='鹌鹑蛋' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_131_20261103180000A076.jpg' WHERE food_name='全脂奶粉' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_132_20261103180000A077.jpg' WHERE food_name='黄油' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_135_20261103180000A080.jpg' WHERE food_name='南豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_137_20261103180000A082.jpg' WHERE food_name='豆腐干' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_138_20261103180000A083.jpg' WHERE food_name='千张' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_139_20261103180000A084.jpg' WHERE food_name='腐竹' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_140_20261103180000A085.jpg' WHERE food_name='油豆腐' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_141_20261103180000A086.jpg' WHERE food_name='黄豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_144_20261103180000A089.jpg' WHERE food_name='黑豆' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_145_20261103180000A090.jpg' WHERE food_name='鲈鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_150_20261103180000A095.jpg' WHERE food_name='鳙鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_151_20261103180000A096.jpg' WHERE food_name='鳜鱼' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_152_20261103180000A097.jpg' WHERE food_name='黄鳝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_153_20261103180000A098.jpg' WHERE food_name='虾仁' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_154_20261103180000A099.jpg' WHERE food_name='基围虾' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_156_20261103180000A101.jpg' WHERE food_name='扇贝' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_157_20261103180000A102.jpg' WHERE food_name='海参' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_158_20261103180000A103.jpg' WHERE food_name='核桃' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_159_20261103180000A104.jpg' WHERE food_name='榛子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_160_20261103180000A105.jpg' WHERE food_name='葵花子' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_162_20261103180000A107.jpg' WHERE food_name='白芝麻' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_food SET food_pic='/profile/upload/2026/11/03/food_163_20261103180000A108.jpg' WHERE food_name='花生油' AND food_zl LIKE '来源：中国食物成分表%';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_082_20261103180000A110.jpg' WHERE dish_name='小米粥';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_083_20261103180000A111.jpg' WHERE dish_name='皮蛋瘦肉粥';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_084_20261103180000A112.jpg' WHERE dish_name='酸奶水果杯';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_085_20261103180000A113.jpg' WHERE dish_name='芹菜猪肉包子';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_086_20261103180000A114.jpg' WHERE dish_name='蒸红薯';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_087_20261103180000A115.jpg' WHERE dish_name='豆浆';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_089_20261103180000A117.jpg' WHERE dish_name='清蒸鲈鱼';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_091_20261103180000A119.jpg' WHERE dish_name='土豆炖牛肉';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_094_20261103180000A122.jpg' WHERE dish_name='干煸豆角';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_105_20261103180000A133.jpg' WHERE dish_name='蒸山药';
UPDATE wx_dish SET dish_pic='/profile/upload/2026/11/03/dish_106_20261103180000A134.jpg' WHERE dish_name='苹果';
-- END WEB IMAGE UPDATES
    INSERT INTO sys_migration (id, applied_time, note)
    VALUES ('material_library_v1', NOW(), '164 条食材 + 51 道菜品 + 字典/菜单 + 图片迁移');
  END IF;
END$$
DELIMITER ;
CALL migrate_material_v1();
DROP PROCEDURE migrate_material_v1;
