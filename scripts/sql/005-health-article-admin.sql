-- 青禾食光 · 健康文章管理端菜单与权限
-- 幂等：菜单按 perms 去重，角色授权按 role_id + menu_id 去重。
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS sys_migration (
  id varchar(64) PRIMARY KEY,
  applied_time datetime NOT NULL,
  note varchar(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sys_menu
  (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time)
SELECT '健康文章', 2021, 3, 'article', 'wxapi/article/index', 1, 0, 'C', '0', '0', 'wxapi:article:list', '#', 'admin', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:article:list');

SET @article_menu_id=(SELECT menu_id FROM sys_menu WHERE perms='wxapi:article:list' LIMIT 1);

INSERT INTO sys_menu
  (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time)
SELECT '文章查询', @article_menu_id, 1, '#', '', 1, 0, 'F', '0', '0', 'wxapi:article:query', '#', 'admin', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:article:query');

INSERT INTO sys_menu
  (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time)
SELECT '文章新增', @article_menu_id, 2, '#', '', 1, 0, 'F', '0', '0', 'wxapi:article:add', '#', 'admin', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:article:add');

INSERT INTO sys_menu
  (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time)
SELECT '文章修改', @article_menu_id, 3, '#', '', 1, 0, 'F', '0', '0', 'wxapi:article:edit', '#', 'admin', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:article:edit');

INSERT INTO sys_menu
  (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time)
SELECT '文章删除', @article_menu_id, 4, '#', '', 1, 0, 'F', '0', '0', 'wxapi:article:remove', '#', 'admin', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='wxapi:article:remove');

-- 普通运营角色（role_id=2）授权；超级管理员 role_id=1 默认拥有全部权限
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, m.menu_id
FROM sys_menu m
WHERE (m.menu_id = 2021 OR m.perms IN (
    'wxapi:article:list', 'wxapi:article:query', 'wxapi:article:add',
    'wxapi:article:edit', 'wxapi:article:remove'))
  AND EXISTS (SELECT 1 FROM sys_role WHERE role_id=2)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=2 AND rm.menu_id=m.menu_id);

INSERT INTO sys_migration (id, applied_time, note)
VALUES ('health_article_admin_v1', NOW(), '健康文章管理端菜单与角色授权')
ON DUPLICATE KEY UPDATE id = id;
