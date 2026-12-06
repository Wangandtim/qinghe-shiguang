-- 青禾食光 · 食物数据收尾迁移
-- 处理旧 27 条标签回填 + 22 组同名合并 + 引用迁移 + 唯一约束 + 迁移标记
-- 可重复执行：已存在 food_dedupe_v1 标记时数据操作不会重复产生
SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP PROCEDURE IF EXISTS merge_material_foods_v1;
DELIMITER $$
CREATE PROCEDURE merge_material_foods_v1()
BEGIN
  DECLARE v_old_count INT DEFAULT 0;
  DECLARE v_old_tagged INT DEFAULT 0;
  DECLARE v_food_count INT DEFAULT 0;
  DECLARE v_dup_groups INT DEFAULT 0;
  DECLARE v_ref_bad INT DEFAULT 0;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF NOT EXISTS (SELECT 1 FROM sys_migration WHERE id = 'food_dedupe_v1') THEN
    START TRANSACTION;

    -- A1. 同名直接匹配：把新增行标签回填到旧行
    UPDATE wx_food o
    JOIN wx_food n ON o.food_name = n.food_name AND n.food_id > 29
    SET o.health_tags = n.health_tags
    WHERE o.food_id <= 29
      AND o.food_zl NOT LIKE '来源：中国食物成分表%';

    -- A2. 别名映射
    UPDATE wx_food o JOIN wx_food n ON n.food_name = '纯牛奶' AND n.food_id > 29
      SET o.health_tags = n.health_tags
      WHERE o.food_id <= 29 AND o.food_name = '牛奶';
    UPDATE wx_food o JOIN wx_food n ON n.food_name = '糙米' AND n.food_id > 29
      SET o.health_tags = n.health_tags
      WHERE o.food_id <= 29 AND o.food_name = '糙米饭';
    UPDATE wx_food o JOIN wx_food n ON n.food_name = '猪里脊' AND n.food_id > 29
      SET o.health_tags = n.health_tags
      WHERE o.food_id <= 29 AND o.food_name = '猪里脊肉';
    UPDATE wx_food o JOIN wx_food n ON n.food_name = '花生仁' AND n.food_id > 29
      SET o.health_tags = n.health_tags
      WHERE o.food_id <= 29 AND o.food_name = '花生';

    -- A3. 全麦面包没有对应新增行，按自身营养打标
    UPDATE wx_food
      SET health_tags = '低脂,高蛋白,高纤维'
      WHERE food_id <= 29 AND food_name = '全麦面包';

    SELECT COUNT(*) INTO v_old_count FROM wx_food WHERE food_id <= 29;
    SELECT COUNT(*) INTO v_old_tagged
      FROM wx_food
      WHERE food_id <= 29 AND health_tags IS NOT NULL AND health_tags <> '';
    IF v_old_count <> 27 OR v_old_tagged <> 27 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stage A verification failed: old rows tags not fully backfilled';
    END IF;

    -- B1. 新行营养/GI/GL/标签覆盖旧行；旧行有图保留旧图
    UPDATE wx_food o
    JOIN (
      SELECT food_name, MAX(food_id) AS new_id
      FROM wx_food
      WHERE food_id > 29 AND food_zl LIKE '来源：中国食物成分表%'
      GROUP BY food_name
    ) g ON g.food_name = o.food_name
    JOIN wx_food n ON n.food_id = g.new_id
    SET o.food_nl = n.food_nl,
        o.food_dbz = n.food_dbz,
        o.food_zf = n.food_zf,
        o.food_ts = n.food_ts,
        o.food_qw = n.food_qw,
        o.food_gi = n.food_gi,
        o.food_gl = n.food_gl,
        o.health_tags = n.health_tags,
        o.food_pic = COALESCE(o.food_pic, n.food_pic)
    WHERE o.food_id <= 29
      AND o.food_zl NOT LIKE '来源：中国食物成分表%';

    -- B2. 业务引用改到旧 id
    UPDATE wx_record r
    JOIN wx_food n ON r.food_id = n.food_id AND n.food_id > 29
    JOIN wx_food o ON o.food_name = n.food_name AND o.food_id <= 29
    SET r.food_id = o.food_id;

    UPDATE wx_coll c
    JOIN wx_food n ON c.food_id = n.food_id AND n.food_id > 29
    JOIN wx_food o ON o.food_name = n.food_name AND o.food_id <= 29
    SET c.food_id = o.food_id;

    -- B3. 删除新增的重复行
    DELETE n
    FROM wx_food n
    JOIN wx_food o ON o.food_name = n.food_name AND o.food_id <= 29
    WHERE n.food_id > 29;

    -- B4. 事务内校验
    SELECT COUNT(*) INTO v_food_count FROM wx_food;
    SELECT COUNT(*) INTO v_dup_groups
      FROM (SELECT food_name FROM wx_food GROUP BY food_name HAVING COUNT(*) > 1) t;
    SELECT COUNT(*) INTO v_ref_bad
      FROM (
        SELECT r.food_id FROM wx_record r
        LEFT JOIN wx_food f ON f.food_id = r.food_id
        WHERE f.food_id IS NULL
        UNION ALL
        SELECT c.food_id FROM wx_coll c
        LEFT JOIN wx_food f ON f.food_id = c.food_id
        WHERE f.food_id IS NULL
      ) t;

    IF v_food_count <> 169 OR v_dup_groups <> 0 OR v_ref_bad <> 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stage B verification failed: duplicate merge or reference migration failed';
    END IF;

    COMMIT;
  END IF;
END$$
DELIMITER ;

CALL merge_material_foods_v1();
DROP PROCEDURE merge_material_foods_v1;

-- 唯一约束（若已存在则跳过）
SET @has_uk = (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'wx_food' AND index_name = 'uk_food_name'
);
SET @ddl = IF(@has_uk = 0,
  'ALTER TABLE wx_food ADD UNIQUE KEY uk_food_name (food_name)',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('food_dedupe_v1', NOW(), '旧 27 条标签回填 + 22 组同名合并 + 引用迁移 + 唯一约束')
ON DUPLICATE KEY UPDATE id = id;

SELECT 'food_total' AS metric, COUNT(*) AS value FROM wx_food
UNION ALL SELECT 'dup_groups', COUNT(*) FROM (SELECT food_name FROM wx_food GROUP BY food_name HAVING COUNT(*) > 1) t
UNION ALL SELECT 'old_rows', COUNT(*) FROM wx_food WHERE food_id <= 29
UNION ALL SELECT 'old_tagged', COUNT(*) FROM wx_food WHERE food_id <= 29 AND health_tags IS NOT NULL AND health_tags <> ''
UNION ALL SELECT 'ref_bad', COUNT(*) FROM (
  SELECT r.food_id FROM wx_record r LEFT JOIN wx_food f ON f.food_id = r.food_id WHERE f.food_id IS NULL
  UNION ALL
  SELECT c.food_id FROM wx_coll c LEFT JOIN wx_food f ON f.food_id = c.food_id WHERE f.food_id IS NULL
) t;
SELECT food_id, food_name, food_nl, food_gi, food_gl, health_tags
FROM wx_food WHERE food_name = '西兰花' ORDER BY food_id;
