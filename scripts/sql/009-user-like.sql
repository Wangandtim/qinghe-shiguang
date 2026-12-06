-- 009 user like (food / dish)
CREATE TABLE IF NOT EXISTS wx_user_like (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_nk VARCHAR(64) NOT NULL COMMENT '用户昵称',
  item_type VARCHAR(16) NOT NULL COMMENT 'food / dish',
  item_id BIGINT NOT NULL COMMENT '食物或菜品ID',
  create_time DATETIME DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_like (user_nk, item_type, item_id),
  KEY idx_like_user (user_nk, item_type, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户喜欢/收藏（食物与菜品）';

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('user_like_v1', NOW(), '009 wx_user_like ready')
ON DUPLICATE KEY UPDATE note = VALUES(note);
