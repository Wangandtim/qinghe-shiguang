-- 青禾食光 · 用户资料 v2（活动量/目标/忌口）
-- 幂等：逐列检查 information_schema，只有缺失时才 ALTER；重复执行不报错。
-- 写入 user_profile_v2 标记，迁移脚本据此跳过重复执行。
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

START TRANSACTION;

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE wx_userinfo ADD COLUMN activity_level varchar(16) NULL COMMENT ''活动量：sedentary/light/moderate/active/very_active''',
  'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wx_userinfo' AND COLUMN_NAME = 'activity_level');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE wx_userinfo ADD COLUMN fitness_goal varchar(16) NULL COMMENT ''目标：lose/maintain/gain''',
  'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wx_userinfo' AND COLUMN_NAME = 'fitness_goal');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE wx_userinfo ADD COLUMN diet_preferences varchar(255) NULL COMMENT ''忌口/偏好，逗号分隔：vegetarian,no_seafood,no_beef,no_pork,no_egg_dairy,no_peanut_nut''',
  'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wx_userinfo' AND COLUMN_NAME = 'diet_preferences');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('user_profile_v2', NOW(), '用户资料新增活动量/目标/忌口字段')
ON DUPLICATE KEY UPDATE note = VALUES(note);

COMMIT;
