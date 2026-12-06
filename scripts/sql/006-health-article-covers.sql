-- 青禾食光 · 健康文章封面补齐
-- 幂等：按标题为 12 篇种子文章补封面，仅填充空值，不覆盖管理端已设置的封面。
-- 写入 health_article_cover_v1 标记，迁移脚本据此跳过重复执行。
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

START TRANSACTION;

UPDATE `wx_health_article` SET `cover_image`='/static/health/grain.jpg'
WHERE `title`='控糖不等于不吃主食：看懂 GI 更实用'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/fiber.jpg'
WHERE `title`='膳食纤维不是越多越好：循序渐进更舒服'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/protein.jpg'
WHERE `title`='优质蛋白要分散到三餐，而不是晚餐一次补齐'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/walk.jpg'
WHERE `title`='减脂的核心是能量缺口，但缺口不是越大越好'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/salt.jpg'
WHERE `title`='隐形盐藏在哪里：先看配料表里的钠'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/breakfast.jpg'
WHERE `title`='早餐不必复杂：一份主食、一份蛋白、一点蔬果'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/gut.jpg'
WHERE `title`='肠道菌群喜欢什么：多样化植物性食物'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/water.jpg'
WHERE `title`='运动补水：少量多次，别等口渴才喝'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/sleep.jpg'
WHERE `title`='睡不够会影响体重管理：先把睡眠当作健康习惯'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/alcohol.jpg'
WHERE `title`='酒精没有所谓安全剂量：能不喝就不喝'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/caffeine.jpg'
WHERE `title`='咖啡因提神，但别用它替代睡眠'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

UPDATE `wx_health_article` SET `cover_image`='/static/health/nuts.jpg'
WHERE `title`='坚果是加分项，不是无限量零食'
  AND (`cover_image` IS NULL OR `cover_image`='' OR `cover_image`='NULL');

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('health_article_cover_v1', NOW(), '12 篇健康文章封面补齐')
ON DUPLICATE KEY UPDATE note = VALUES(note);

COMMIT;
