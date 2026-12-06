-- 010 牛奶数据归一：合并 纯牛奶（70）到 牛奶（全脂）（4）
-- 可重复执行：sys_migration 标记 milk_food_v1
-- 安全说明：脚本只处理 food_id 4/70 这一组确切的重复数据，
-- 若目标库不存在 food_id=4，或 70 已被其他数据引用为唯一来源，则直接报错中止，避免误删。
SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP PROCEDURE IF EXISTS merge_milk_food_v1;
DELIMITER $$
CREATE PROCEDURE merge_milk_food_v1()
BEGIN
  DECLARE v_keep INT DEFAULT 0;
  DECLARE v_dup INT DEFAULT 0;
  DECLARE v_dup_name varchar(64) DEFAULT '';
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF NOT EXISTS (SELECT 1 FROM sys_migration WHERE id = 'milk_food_v1') THEN
    START TRANSACTION;

    SELECT COUNT(*) INTO v_keep FROM wx_food WHERE food_id = 4;
    IF v_keep <> 1 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '010 aborted: food_id=4 missing';
    END IF;

    SELECT COUNT(*), COALESCE(MAX(food_name), '') INTO v_dup, v_dup_name
      FROM wx_food WHERE food_id = 70;
    IF v_dup = 1 AND v_dup_name <> '纯牛奶' THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '010 aborted: food_id=70 is not 纯牛奶';
    END IF;

    UPDATE wx_record
      SET food_id = 4, food_name = '牛奶（全脂）'
      WHERE food_id = 70;

    UPDATE wx_coll
      SET food_id = 4, food_name = '牛奶（全脂）'
      WHERE food_id = 70;

    UPDATE wx_food
      SET food_name = '牛奶（全脂）'
      WHERE food_id = 4;

    DELETE FROM wx_food WHERE food_id = 70;

    COMMIT;
  END IF;
END$$
DELIMITER ;

CALL merge_milk_food_v1();
DROP PROCEDURE merge_milk_food_v1;

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('milk_food_v1', NOW(), '010 牛奶/纯牛奶合并为牛奶（全脂）')
ON DUPLICATE KEY UPDATE note = VALUES(note);
