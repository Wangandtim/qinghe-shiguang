-- 青禾食光：结构、系统演示配置与公开食物素材。
-- 不包含原始用户资料、微信标识、饮食记录、发帖和操作日志。
-- 仅用于创建空白开发数据库；不要直接在已有数据库执行。

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for gen_table
-- ----------------------------
DROP TABLE IF EXISTS `gen_table`;
CREATE TABLE `gen_table`  (
  `table_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_name` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '表名称',
  `table_comment` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '表描述',
  `sub_table_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '关联子表的表名',
  `sub_table_fk_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '子表关联的外键名',
  `class_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '实体类名称',
  `tpl_category` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
  `package_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '生成包路径',
  `module_name` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '生成模块名',
  `business_name` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '生成业务名',
  `function_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '生成功能名',
  `function_author` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '生成功能作者',
  `gen_type` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  `gen_path` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  `options` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '其它生成选项',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`table_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '代码生成业务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gen_table
-- ----------------------------

-- ----------------------------
-- Table structure for gen_table_column
-- ----------------------------
DROP TABLE IF EXISTS `gen_table_column`;
CREATE TABLE `gen_table_column`  (
  `column_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_id` bigint(20) NULL DEFAULT NULL COMMENT '归属表编号',
  `column_name` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '列名称',
  `column_comment` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '列描述',
  `column_type` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '列类型',
  `java_type` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'JAVA类型',
  `java_field` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'JAVA字段名',
  `is_pk` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否主键（1是）',
  `is_increment` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否自增（1是）',
  `is_required` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否必填（1是）',
  `is_insert` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否为插入字段（1是）',
  `is_edit` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否编辑字段（1是）',
  `is_list` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否列表字段（1是）',
  `is_query` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否查询字段（1是）',
  `query_type` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
  `html_type` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  `dict_type` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '字典类型',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`column_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 85 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '代码生成业务表字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gen_table_column
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `config_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `config_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '参数名称',
  `config_key` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '参数键名',
  `config_value` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '参数键值',
  `config_type` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', '2024-01-28 05:01:52', '', NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config` VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', '2024-01-28 05:01:52', '', NULL, '初始化密码 123456');
INSERT INTO `sys_config` VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', '2024-01-28 05:01:52', '', NULL, '深色主题theme-dark，浅色主题theme-light');
INSERT INTO `sys_config` VALUES (4, '账号自助-验证码开关', 'sys.account.captchaEnabled', 'true', 'Y', 'admin', '2024-01-28 05:01:52', '', NULL, '是否开启验证码功能（true开启，false关闭）');
INSERT INTO `sys_config` VALUES (5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'false', 'Y', 'admin', '2024-01-28 05:01:52', '', NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO `sys_config` VALUES (6, '用户登录-黑名单列表', 'sys.login.blackIPList', '', 'Y', 'admin', '2024-01-28 05:01:52', '', NULL, '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `dept_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '部门id',
  `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '父部门id',
  `ancestors` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '祖级列表',
  `dept_name` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '部门名称',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `leader` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 110 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (100, 0, '0', '若依科技', 0, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (101, 100, '0,100', '深圳总公司', 1, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (102, 100, '0,100', '长沙分公司', 2, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (103, 101, '0,100,101', '研发部门', 1, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (104, 101, '0,100,101', '市场部门', 2, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (105, 101, '0,100,101', '测试部门', 3, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (106, 101, '0,100,101', '财务部门', 4, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (107, 101, '0,100,101', '运维部门', 5, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (108, 102, '0,100,102', '市场部门', 1, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);
INSERT INTO `sys_dept` VALUES (109, 102, '0,100,102', '财务部门', 2, '若依', '', 'team@example.invalid', '0', '0', 'admin', '2024-01-28 05:01:51', '', NULL);

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `dict_code` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int(11) NULL DEFAULT 0 COMMENT '字典排序',
  `dict_label` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
  `list_class` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 117 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '字典数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '性别男');
INSERT INTO `sys_dict_data` VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '性别女');
INSERT INTO `sys_dict_data` VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '性别未知');
INSERT INTO `sys_dict_data` VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '显示菜单');
INSERT INTO `sys_dict_data` VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '隐藏菜单');
INSERT INTO `sys_dict_data` VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '默认分组');
INSERT INTO `sys_dict_data` VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '系统分组');
INSERT INTO `sys_dict_data` VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '系统默认是');
INSERT INTO `sys_dict_data` VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '系统默认否');
INSERT INTO `sys_dict_data` VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '通知');
INSERT INTO `sys_dict_data` VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '公告');
INSERT INTO `sys_dict_data` VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '关闭状态');
INSERT INTO `sys_dict_data` VALUES (18, 99, '其他', '0', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '其他操作');
INSERT INTO `sys_dict_data` VALUES (19, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '新增操作');
INSERT INTO `sys_dict_data` VALUES (20, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '修改操作');
INSERT INTO `sys_dict_data` VALUES (21, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '删除操作');
INSERT INTO `sys_dict_data` VALUES (22, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '授权操作');
INSERT INTO `sys_dict_data` VALUES (23, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '导出操作');
INSERT INTO `sys_dict_data` VALUES (24, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '导入操作');
INSERT INTO `sys_dict_data` VALUES (25, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '强退操作');
INSERT INTO `sys_dict_data` VALUES (26, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '生成操作');
INSERT INTO `sys_dict_data` VALUES (27, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '清空操作');
INSERT INTO `sys_dict_data` VALUES (28, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (29, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (100, 1, '主食', '1', 'food_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:21:18', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (101, 2, '蔬菜', '2', 'food_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:21:44', 'admin', '2024-01-28 07:21:57', NULL);
INSERT INTO `sys_dict_data` VALUES (102, 3, '水果', '3', 'food_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:22:09', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (103, 4, '奶类', '4', 'food_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:22:37', 'admin', '2024-01-28 07:22:44', NULL);
INSERT INTO `sys_dict_data` VALUES (104, 5, '肉类', '5', 'food_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:23:00', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (105, 1, '蒸食', '1', 'sp_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:24:04', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (106, 2, '炒食', '2', 'sp_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:24:21', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (107, 3, '炖食', '3', 'sp_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:24:41', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (108, 4, '煎食', '4', 'sp_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:24:59', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (109, 5, '烤食', '5', 'sp_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:25:24', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (110, 1, '减脂类', '1', 'tj_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:26:27', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (111, 2, '增肌类', '2', 'tj_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:26:42', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (112, 3, '便秘类', '3', 'tj_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:26:58', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (113, 4, '糖尿病', '4', 'tj_type', NULL, 'default', 'N', '0', 'admin', '2024-01-28 07:27:19', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (114, 0, '正在审核', '0', 'sys_post_review_status', NULL, 'warning', 'N', '0', 'admin', '2024-12-09 14:47:50', '', NULL, NULL);
INSERT INTO `sys_dict_data` VALUES (115, 1, '审核成功', '1', 'sys_post_review_status', NULL, 'success', 'N', '0', 'admin', '2024-12-09 14:48:07', 'admin', '2024-12-09 14:48:31', NULL);
INSERT INTO `sys_dict_data` VALUES (116, 2, '审核失败', '2', 'sys_post_review_status', '2', 'danger', 'N', '0', 'admin', '2024-12-09 14:48:23', 'admin', '2024-12-09 14:48:36', NULL);

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `dict_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '字典类型',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`) USING BTREE,
  UNIQUE INDEX `dict_type`(`dict_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 104 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '字典类型表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '用户性别列表');
INSERT INTO `sys_dict_type` VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '菜单状态列表');
INSERT INTO `sys_dict_type` VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '系统开关列表');
INSERT INTO `sys_dict_type` VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '任务状态列表');
INSERT INTO `sys_dict_type` VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '任务分组列表');
INSERT INTO `sys_dict_type` VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '系统是否列表');
INSERT INTO `sys_dict_type` VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '通知类型列表');
INSERT INTO `sys_dict_type` VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '通知状态列表');
INSERT INTO `sys_dict_type` VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '操作类型列表');
INSERT INTO `sys_dict_type` VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '登录状态列表');
INSERT INTO `sys_dict_type` VALUES (100, '食物类型', 'food_type', '0', 'admin', '2024-01-28 07:20:53', '', NULL, NULL);
INSERT INTO `sys_dict_type` VALUES (101, '食谱类型', 'sp_type', '0', 'admin', '2024-01-28 07:23:33', '', NULL, NULL);
INSERT INTO `sys_dict_type` VALUES (102, '推荐类型', 'tj_type', '0', 'admin', '2024-01-28 07:25:54', '', NULL, NULL);
INSERT INTO `sys_dict_type` VALUES (103, '帖子审核状态', 'sys_post_review_status', '0', 'admin', '2024-12-09 14:46:58', '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`  (
  `job_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '调用目标字符串',
  `cron_expression` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT 'cron执行表达式',
  `misfire_policy` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  `concurrent` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '状态（0正常 1暂停）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '备注信息',
  PRIMARY KEY (`job_id`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '定时任务调度表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO `sys_job` VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_job` VALUES (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_job` VALUES (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3', '1', '1', 'admin', '2024-01-28 05:01:52', '', NULL, '');

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log`  (
  `job_log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
  `job_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '调用目标字符串',
  `job_message` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '日志信息',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
  `exception_info` varchar(2000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '异常信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_log_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '定时任务调度日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_job_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`  (
  `info_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户账号',
  `ipaddr` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '登录地点',
  `browser` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '操作系统',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
  `msg` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '提示消息',
  `login_time` datetime NULL DEFAULT NULL COMMENT '访问时间',
  PRIMARY KEY (`info_id`) USING BTREE,
  INDEX `idx_sys_logininfor_s`(`status`) USING BTREE,
  INDEX `idx_sys_logininfor_lt`(`login_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 159 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '系统访问记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_logininfor
-- ----------------------------

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '路由参数',
  `is_frame` int(11) NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
  `is_cache` int(11) NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2081 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, '系统管理', 0, 1, 'system', NULL, '', 1, 0, 'M', '1', '0', '', 'system', 'admin', '2024-01-28 05:01:52', '', NULL, '系统管理目录');
INSERT INTO `sys_menu` VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', 1, 0, 'M', '1', '0', '', 'monitor', 'admin', '2024-01-28 05:01:52', '', NULL, '系统监控目录');
INSERT INTO `sys_menu` VALUES (3, '系统工具', 0, 3, 'tool', NULL, '', 1, 0, 'M', '1', '0', '', 'tool', 'admin', '2024-01-28 05:01:52', '', NULL, '系统工具目录');
INSERT INTO `sys_menu` VALUES (4, '若依官网', 0, 4, 'http://ruoyi.vip', NULL, '', 0, 0, 'M', '1', '0', '', 'guide', 'admin', '2024-01-28 05:01:52', '', NULL, '若依官网地址');
INSERT INTO `sys_menu` VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin', '2024-01-28 05:01:52', '', NULL, '用户管理菜单');
INSERT INTO `sys_menu` VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin', '2024-01-28 05:01:52', '', NULL, '角色管理菜单');
INSERT INTO `sys_menu` VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', '2024-01-28 05:01:52', '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu` VALUES (103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', '2024-01-28 05:01:52', '', NULL, '部门管理菜单');
INSERT INTO `sys_menu` VALUES (104, '岗位管理', 1, 5, 'post', 'system/post/index', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', '2024-01-28 05:01:52', '', NULL, '岗位管理菜单');
INSERT INTO `sys_menu` VALUES (105, '字典管理', 1, 6, 'dict', 'system/dict/index', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin', '2024-01-28 05:01:52', '', NULL, '字典管理菜单');
INSERT INTO `sys_menu` VALUES (106, '参数设置', 1, 7, 'config', 'system/config/index', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin', '2024-01-28 05:01:52', '', NULL, '参数设置菜单');
INSERT INTO `sys_menu` VALUES (107, '通知公告', 1, 8, 'notice', 'system/notice/index', '', 1, 0, 'C', '0', '0', 'system:notice:list', 'message', 'admin', '2024-01-28 05:01:52', '', NULL, '通知公告菜单');
INSERT INTO `sys_menu` VALUES (108, '日志管理', 1, 9, 'log', '', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', '2024-01-28 05:01:52', '', NULL, '日志管理菜单');
INSERT INTO `sys_menu` VALUES (109, '在线用户', 2, 1, 'online', 'monitor/online/index', '', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online', 'admin', '2024-01-28 05:01:52', '', NULL, '在线用户菜单');
INSERT INTO `sys_menu` VALUES (110, '定时任务', 2, 2, 'job', 'monitor/job/index', '', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin', '2024-01-28 05:01:52', '', NULL, '定时任务菜单');
INSERT INTO `sys_menu` VALUES (111, '数据监控', 2, 3, 'druid', 'monitor/druid/index', '', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin', '2024-01-28 05:01:52', '', NULL, '数据监控菜单');
INSERT INTO `sys_menu` VALUES (112, '服务监控', 2, 4, 'server', 'monitor/server/index', '', 1, 0, 'C', '0', '0', 'monitor:server:list', 'server', 'admin', '2024-01-28 05:01:52', '', NULL, '服务监控菜单');
INSERT INTO `sys_menu` VALUES (113, '缓存监控', 2, 5, 'cache', 'monitor/cache/index', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin', '2024-01-28 05:01:52', '', NULL, '缓存监控菜单');
INSERT INTO `sys_menu` VALUES (114, '缓存列表', 2, 6, 'cacheList', 'monitor/cache/list', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis-list', 'admin', '2024-01-28 05:01:52', '', NULL, '缓存列表菜单');
INSERT INTO `sys_menu` VALUES (115, '表单构建', 3, 1, 'build', 'tool/build/index', '', 1, 0, 'C', '0', '0', 'tool:build:list', 'build', 'admin', '2024-01-28 05:01:52', '', NULL, '表单构建菜单');
INSERT INTO `sys_menu` VALUES (116, '代码生成', 3, 2, 'gen', 'tool/gen/index', '', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin', '2024-01-28 05:01:52', '', NULL, '代码生成菜单');
INSERT INTO `sys_menu` VALUES (117, '系统接口', 3, 3, 'swagger', 'tool/swagger/index', '', 1, 0, 'C', '0', '0', 'tool:swagger:list', 'swagger', 'admin', '2024-01-28 05:01:52', '', NULL, '系统接口菜单');
INSERT INTO `sys_menu` VALUES (500, '操作日志', 108, 1, 'operlog', 'monitor/operlog/index', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form', 'admin', '2024-01-28 05:01:52', '', NULL, '操作日志菜单');
INSERT INTO `sys_menu` VALUES (501, '登录日志', 108, 2, 'logininfor', 'monitor/logininfor/index', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 'admin', '2024-01-28 05:01:52', '', NULL, '登录日志菜单');
INSERT INTO `sys_menu` VALUES (1000, '用户查询', 100, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1001, '用户新增', 100, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1002, '用户修改', 100, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1003, '用户删除', 100, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1004, '用户导出', 100, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1005, '用户导入', 100, 6, '', '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1006, '重置密码', 100, 7, '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1007, '角色查询', 101, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1008, '角色新增', 101, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1009, '角色修改', 101, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1010, '角色删除', 101, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1011, '角色导出', 101, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1012, '菜单查询', 102, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1013, '菜单新增', 102, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1014, '菜单修改', 102, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1015, '菜单删除', 102, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1016, '部门查询', 103, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1017, '部门新增', 103, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1018, '部门修改', 103, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1019, '部门删除', 103, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1020, '岗位查询', 104, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:post:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1021, '岗位新增', 104, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:post:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1022, '岗位修改', 104, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1023, '岗位删除', 104, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1024, '岗位导出', 104, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:post:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1025, '字典查询', 105, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1026, '字典新增', 105, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1027, '字典修改', 105, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1028, '字典删除', 105, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1029, '字典导出', 105, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1030, '参数查询', 106, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1031, '参数新增', 106, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1032, '参数修改', 106, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1033, '参数删除', 106, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1034, '参数导出', 106, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1035, '公告查询', 107, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1036, '公告新增', 107, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1037, '公告修改', 107, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1038, '公告删除', 107, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1039, '操作查询', 500, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1040, '操作删除', 500, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1041, '日志导出', 500, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1042, '登录查询', 501, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1043, '登录删除', 501, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1044, '日志导出', 501, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1045, '账户解锁', 501, 4, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1046, '在线查询', 109, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1047, '批量强退', 109, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1048, '单条强退', 109, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1049, '任务查询', 110, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1050, '任务新增', 110, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1051, '任务修改', 110, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1052, '任务删除', 110, 4, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1053, '状态修改', 110, 5, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1054, '任务导出', 110, 6, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1055, '生成查询', 116, 1, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1056, '生成修改', 116, 2, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1057, '生成删除', 116, 3, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1058, '导入代码', 116, 4, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1059, '预览代码', 116, 5, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1060, '生成代码', 116, 6, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 'admin', '2024-01-28 05:01:52', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2000, '用户信息管理', 0, 5, 'usr', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'user', 'admin', '2024-01-28 05:22:02', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2001, '微信信息', 2000, 1, 'user', 'wxapi/user/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:user:list', '#', 'admin', '2024-01-28 05:24:36', 'admin', '2024-12-09 14:35:58', '用户信息菜单');
INSERT INTO `sys_menu` VALUES (2002, '用户信息查询', 2001, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:user:query', '#', 'admin', '2024-01-28 05:24:36', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2003, '用户信息新增', 2001, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:user:add', '#', 'admin', '2024-01-28 05:24:36', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2004, '用户信息修改', 2001, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:user:edit', '#', 'admin', '2024-01-28 05:24:36', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2005, '用户信息删除', 2001, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:user:remove', '#', 'admin', '2024-01-28 05:24:36', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2006, '用户信息导出', 2001, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:user:export', '#', 'admin', '2024-01-28 05:24:36', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2007, '轮播图片管理', 0, 6, 'lpt', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'druid', 'admin', '2024-01-28 05:36:30', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2008, '轮播图片', 2007, 1, 'banner', 'wxapi/banner/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:banner:list', '#', 'admin', '2024-01-28 05:38:22', '', NULL, '轮播图片菜单');
INSERT INTO `sys_menu` VALUES (2009, '轮播图片查询', 2008, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:banner:query', '#', 'admin', '2024-01-28 05:38:22', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2010, '轮播图片新增', 2008, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:banner:add', '#', 'admin', '2024-01-28 05:38:22', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2011, '轮播图片修改', 2008, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:banner:edit', '#', 'admin', '2024-01-28 05:38:22', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2012, '轮播图片删除', 2008, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:banner:remove', '#', 'admin', '2024-01-28 05:38:22', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2013, '轮播图片导出', 2008, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:banner:export', '#', 'admin', '2024-01-28 05:38:22', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2014, '饮食资讯管理', 0, 7, 'zix', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'example', 'admin', '2024-01-28 05:48:36', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2015, '资讯记录', 2014, 1, 'infomation', 'wxapi/infomation/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:infomation:list', '#', 'admin', '2024-01-28 05:50:59', '', NULL, '资讯记录菜单');
INSERT INTO `sys_menu` VALUES (2016, '资讯记录查询', 2015, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:infomation:query', '#', 'admin', '2024-01-28 05:50:59', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2017, '资讯记录新增', 2015, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:infomation:add', '#', 'admin', '2024-01-28 05:50:59', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2018, '资讯记录修改', 2015, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:infomation:edit', '#', 'admin', '2024-01-28 05:51:00', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2019, '资讯记录删除', 2015, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:infomation:remove', '#', 'admin', '2024-01-28 05:51:00', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2020, '资讯记录导出', 2015, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:infomation:export', '#', 'admin', '2024-01-28 05:51:00', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2021, '食物食谱管理', 0, 8, 'sws', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'build', 'admin', '2024-01-28 07:19:23', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2022, '食物食谱', 2021, 1, 'food', 'wxapi/food/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:food:list', '#', 'admin', '2024-01-28 07:30:53', '', NULL, '食物信息菜单');
INSERT INTO `sys_menu` VALUES (2023, '食物食谱查询', 2022, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:food:query', '#', 'admin', '2024-01-28 07:30:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2024, '食物食谱新增', 2022, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:food:add', '#', 'admin', '2024-01-28 07:30:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2025, '食物食谱修改', 2022, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:food:edit', '#', 'admin', '2024-01-28 07:30:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2026, '食物食谱删除', 2022, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:food:remove', '#', 'admin', '2024-01-28 07:30:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2027, '食物食谱导出', 2022, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:food:export', '#', 'admin', '2024-01-28 07:30:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2028, '饮食记录管理', 0, 9, 'jhhg', NULL, NULL, 1, 0, 'M', '0', '0', '', 'documentation', 'admin', '2024-01-28 11:03:25', 'admin', '2024-02-02 10:07:33', '');
INSERT INTO `sys_menu` VALUES (2029, '热量推荐管理', 0, 10, 'tjtj', NULL, NULL, 1, 0, 'M', '0', '0', '', 'row', 'admin', '2024-01-28 11:04:16', 'admin', '2024-10-16 11:18:52', '');
INSERT INTO `sys_menu` VALUES (2030, '用户收藏管理', 0, 11, 'scsc', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'rate', 'admin', '2024-01-28 11:06:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2031, '题库信息管理', 0, 12, 'tktk', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'checkbox', 'admin', '2024-01-28 11:06:26', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2032, '饮食记录', 2028, 1, 'record', 'wxapi/record/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:record:list', '#', 'admin', '2024-02-02 10:08:57', '', NULL, '饮食记录菜单');
INSERT INTO `sys_menu` VALUES (2033, '饮食记录查询', 2032, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:record:query', '#', 'admin', '2024-02-02 10:08:57', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2034, '饮食记录新增', 2032, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:record:add', '#', 'admin', '2024-02-02 10:08:57', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2035, '饮食记录修改', 2032, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:record:edit', '#', 'admin', '2024-02-02 10:08:57', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2036, '饮食记录删除', 2032, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:record:remove', '#', 'admin', '2024-02-02 10:08:57', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2037, '饮食记录导出', 2032, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:record:export', '#', 'admin', '2024-02-02 10:08:57', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2038, '用户收藏', 2030, 1, 'coll', 'wxapi/coll/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:coll:list', '#', 'admin', '2024-02-02 11:13:44', '', NULL, '用户收藏菜单');
INSERT INTO `sys_menu` VALUES (2039, '用户收藏查询', 2038, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:coll:query', '#', 'admin', '2024-02-02 11:13:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2040, '用户收藏新增', 2038, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:coll:add', '#', 'admin', '2024-02-02 11:13:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2041, '用户收藏修改', 2038, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:coll:edit', '#', 'admin', '2024-02-02 11:13:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2042, '用户收藏删除', 2038, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:coll:remove', '#', 'admin', '2024-02-02 11:13:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2043, '用户收藏导出', 2038, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:coll:export', '#', 'admin', '2024-02-02 11:13:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2044, '题库信息', 2031, 1, 'answer', 'wxapi/answer/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:answer:list', '#', 'admin', '2024-02-03 09:21:07', '', NULL, '题库信息菜单');
INSERT INTO `sys_menu` VALUES (2045, '题库信息查询', 2044, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:answer:query', '#', 'admin', '2024-02-03 09:21:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2046, '题库信息新增', 2044, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:answer:add', '#', 'admin', '2024-02-03 09:21:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2047, '题库信息修改', 2044, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:answer:edit', '#', 'admin', '2024-02-03 09:21:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2048, '题库信息删除', 2044, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:answer:remove', '#', 'admin', '2024-02-03 09:21:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2049, '题库信息导出', 2044, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:answer:export', '#', 'admin', '2024-02-03 09:21:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2050, '热量推荐', 2029, 1, 'tj', 'wxapi/tj/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:tj:list', '#', 'admin', '2024-02-03 11:05:40', '', NULL, '饮食推荐菜单');
INSERT INTO `sys_menu` VALUES (2051, '热量推荐查询', 2050, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:tj:query', '#', 'admin', '2024-02-03 11:05:40', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2052, '热量推荐新增', 2050, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:tj:add', '#', 'admin', '2024-02-03 11:05:40', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2053, '热量推荐修改', 2050, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:tj:edit', '#', 'admin', '2024-02-03 11:05:40', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2054, '热量推荐删除', 2050, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:tj:remove', '#', 'admin', '2024-02-03 11:05:40', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2055, '热量推荐导出', 2050, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:tj:export', '#', 'admin', '2024-02-03 11:05:41', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2056, '用户信息', 2000, 2, 'userinfo', 'wxapi/userinfo/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:userinfo:list', '#', 'admin', '2024-02-03 15:28:58', 'admin', '2024-12-09 14:36:08', '用户信息菜单');
INSERT INTO `sys_menu` VALUES (2057, '用户信息查询', 2056, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:userinfo:query', '#', 'admin', '2024-02-03 15:28:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2058, '用户信息新增', 2056, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:userinfo:add', '#', 'admin', '2024-02-03 15:28:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2059, '用户信息修改', 2056, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:userinfo:edit', '#', 'admin', '2024-02-03 15:28:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2060, '用户信息删除', 2056, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:userinfo:remove', '#', 'admin', '2024-02-03 15:28:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2061, '用户信息导出', 2056, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:userinfo:export', '#', 'admin', '2024-02-03 15:28:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2062, '论坛信息管理', 0, 13, 'bbs', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'swagger', 'admin', '2024-12-09 14:35:07', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2063, '帖子信息', 2062, 1, 'post', 'wxapi/post/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:post:list', '#', 'admin', '2024-12-09 14:51:43', '', NULL, '帖子信息菜单');
INSERT INTO `sys_menu` VALUES (2064, '帖子信息查询', 2063, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:post:query', '#', 'admin', '2024-12-09 14:51:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2065, '帖子信息新增', 2063, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:post:add', '#', 'admin', '2024-12-09 14:51:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2066, '帖子信息修改', 2063, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:post:edit', '#', 'admin', '2024-12-09 14:51:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2067, '帖子信息删除', 2063, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:post:remove', '#', 'admin', '2024-12-09 14:51:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2068, '帖子信息导出', 2063, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:post:export', '#', 'admin', '2024-12-09 14:51:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2069, '评论信息', 2062, 1, 'comment', 'wxapi/comment/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:comment:list', '#', 'admin', '2024-12-09 15:17:56', '', NULL, '评论信息菜单');
INSERT INTO `sys_menu` VALUES (2070, '评论信息查询', 2069, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:comment:query', '#', 'admin', '2024-12-09 15:17:56', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2071, '评论信息新增', 2069, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:comment:add', '#', 'admin', '2024-12-09 15:17:56', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2072, '评论信息修改', 2069, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:comment:edit', '#', 'admin', '2024-12-09 15:17:56', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2073, '评论信息删除', 2069, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:comment:remove', '#', 'admin', '2024-12-09 15:17:56', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2074, '评论信息导出', 2069, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:comment:export', '#', 'admin', '2024-12-09 15:17:56', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2075, '饮食计划', 2028, 1, 'plan', 'wxapi/plan/index', NULL, 1, 0, 'C', '0', '0', 'wxapi:plan:list', '#', 'admin', '2025-01-08 17:35:58', '', NULL, '饮食计划菜单');
INSERT INTO `sys_menu` VALUES (2076, '饮食计划查询', 2075, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:plan:query', '#', 'admin', '2025-01-08 17:35:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2077, '饮食计划新增', 2075, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:plan:add', '#', 'admin', '2025-01-08 17:35:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2078, '饮食计划修改', 2075, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:plan:edit', '#', 'admin', '2025-01-08 17:35:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2079, '饮食计划删除', 2075, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:plan:remove', '#', 'admin', '2025-01-08 17:35:58', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2080, '饮食计划导出', 2075, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'wxapi:plan:export', '#', 'admin', '2025-01-08 17:35:58', '', NULL, '');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`  (
  `notice_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `notice_title` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '公告标题',
  `notice_type` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '公告类型（1通知 2公告）',
  `notice_content` longblob NULL COMMENT '公告内容',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`notice_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '通知公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`  (
  `oper_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '模块标题',
  `business_type` int(11) NULL DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
  `method` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '请求方式',
  `operator_type` int(11) NULL DEFAULT 0 COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
  `oper_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '操作人员',
  `dept_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '部门名称',
  `oper_url` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '返回参数',
  `status` int(11) NULL DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
  `error_msg` varchar(2000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  `cost_time` bigint(20) NULL DEFAULT 0 COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`) USING BTREE,
  INDEX `idx_sys_oper_log_bt`(`business_type`) USING BTREE,
  INDEX `idx_sys_oper_log_s`(`status`) USING BTREE,
  INDEX `idx_sys_oper_log_ot`(`oper_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 279 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '操作日志记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`  (
  `post_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_code` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '岗位编码',
  `post_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '岗位名称',
  `post_sort` int(11) NOT NULL COMMENT '显示顺序',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '岗位信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post` VALUES (1, 'ceo', '董事长', 1, '0', 'admin', '2024-01-28 05:01:51', '', NULL, '');
INSERT INTO `sys_post` VALUES (2, 'se', '项目经理', 2, '0', 'admin', '2024-01-28 05:01:51', '', NULL, '');
INSERT INTO `sys_post` VALUES (3, 'hr', '人力资源', 3, '0', 'admin', '2024-01-28 05:01:51', '', NULL, '');
INSERT INTO `sys_post` VALUES (4, 'user', '普通员工', 4, '0', 'admin', '2024-01-28 05:01:51', '', NULL, '');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '角色权限字符串',
  `role_sort` int(11) NOT NULL COMMENT '显示顺序',
  `data_scope` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `menu_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '部门树选择项是否关联显示',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '角色信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '超级管理员');
INSERT INTO `sys_role` VALUES (2, '普通角色', 'common', 2, '2', 1, 1, '0', '0', 'admin', '2024-01-28 05:01:52', '', NULL, '普通角色');

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`  (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `dept_id` bigint(20) NOT NULL COMMENT '部门ID',
  PRIMARY KEY (`role_id`, `dept_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '角色和部门关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------
INSERT INTO `sys_role_dept` VALUES (2, 100);
INSERT INTO `sys_role_dept` VALUES (2, 101);
INSERT INTO `sys_role_dept` VALUES (2, 105);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (2, 1);
INSERT INTO `sys_role_menu` VALUES (2, 2);
INSERT INTO `sys_role_menu` VALUES (2, 3);
INSERT INTO `sys_role_menu` VALUES (2, 4);
INSERT INTO `sys_role_menu` VALUES (2, 100);
INSERT INTO `sys_role_menu` VALUES (2, 101);
INSERT INTO `sys_role_menu` VALUES (2, 102);
INSERT INTO `sys_role_menu` VALUES (2, 103);
INSERT INTO `sys_role_menu` VALUES (2, 104);
INSERT INTO `sys_role_menu` VALUES (2, 105);
INSERT INTO `sys_role_menu` VALUES (2, 106);
INSERT INTO `sys_role_menu` VALUES (2, 107);
INSERT INTO `sys_role_menu` VALUES (2, 108);
INSERT INTO `sys_role_menu` VALUES (2, 109);
INSERT INTO `sys_role_menu` VALUES (2, 110);
INSERT INTO `sys_role_menu` VALUES (2, 111);
INSERT INTO `sys_role_menu` VALUES (2, 112);
INSERT INTO `sys_role_menu` VALUES (2, 113);
INSERT INTO `sys_role_menu` VALUES (2, 114);
INSERT INTO `sys_role_menu` VALUES (2, 115);
INSERT INTO `sys_role_menu` VALUES (2, 116);
INSERT INTO `sys_role_menu` VALUES (2, 117);
INSERT INTO `sys_role_menu` VALUES (2, 500);
INSERT INTO `sys_role_menu` VALUES (2, 501);
INSERT INTO `sys_role_menu` VALUES (2, 1000);
INSERT INTO `sys_role_menu` VALUES (2, 1001);
INSERT INTO `sys_role_menu` VALUES (2, 1002);
INSERT INTO `sys_role_menu` VALUES (2, 1003);
INSERT INTO `sys_role_menu` VALUES (2, 1004);
INSERT INTO `sys_role_menu` VALUES (2, 1005);
INSERT INTO `sys_role_menu` VALUES (2, 1006);
INSERT INTO `sys_role_menu` VALUES (2, 1007);
INSERT INTO `sys_role_menu` VALUES (2, 1008);
INSERT INTO `sys_role_menu` VALUES (2, 1009);
INSERT INTO `sys_role_menu` VALUES (2, 1010);
INSERT INTO `sys_role_menu` VALUES (2, 1011);
INSERT INTO `sys_role_menu` VALUES (2, 1012);
INSERT INTO `sys_role_menu` VALUES (2, 1013);
INSERT INTO `sys_role_menu` VALUES (2, 1014);
INSERT INTO `sys_role_menu` VALUES (2, 1015);
INSERT INTO `sys_role_menu` VALUES (2, 1016);
INSERT INTO `sys_role_menu` VALUES (2, 1017);
INSERT INTO `sys_role_menu` VALUES (2, 1018);
INSERT INTO `sys_role_menu` VALUES (2, 1019);
INSERT INTO `sys_role_menu` VALUES (2, 1020);
INSERT INTO `sys_role_menu` VALUES (2, 1021);
INSERT INTO `sys_role_menu` VALUES (2, 1022);
INSERT INTO `sys_role_menu` VALUES (2, 1023);
INSERT INTO `sys_role_menu` VALUES (2, 1024);
INSERT INTO `sys_role_menu` VALUES (2, 1025);
INSERT INTO `sys_role_menu` VALUES (2, 1026);
INSERT INTO `sys_role_menu` VALUES (2, 1027);
INSERT INTO `sys_role_menu` VALUES (2, 1028);
INSERT INTO `sys_role_menu` VALUES (2, 1029);
INSERT INTO `sys_role_menu` VALUES (2, 1030);
INSERT INTO `sys_role_menu` VALUES (2, 1031);
INSERT INTO `sys_role_menu` VALUES (2, 1032);
INSERT INTO `sys_role_menu` VALUES (2, 1033);
INSERT INTO `sys_role_menu` VALUES (2, 1034);
INSERT INTO `sys_role_menu` VALUES (2, 1035);
INSERT INTO `sys_role_menu` VALUES (2, 1036);
INSERT INTO `sys_role_menu` VALUES (2, 1037);
INSERT INTO `sys_role_menu` VALUES (2, 1038);
INSERT INTO `sys_role_menu` VALUES (2, 1039);
INSERT INTO `sys_role_menu` VALUES (2, 1040);
INSERT INTO `sys_role_menu` VALUES (2, 1041);
INSERT INTO `sys_role_menu` VALUES (2, 1042);
INSERT INTO `sys_role_menu` VALUES (2, 1043);
INSERT INTO `sys_role_menu` VALUES (2, 1044);
INSERT INTO `sys_role_menu` VALUES (2, 1045);
INSERT INTO `sys_role_menu` VALUES (2, 1046);
INSERT INTO `sys_role_menu` VALUES (2, 1047);
INSERT INTO `sys_role_menu` VALUES (2, 1048);
INSERT INTO `sys_role_menu` VALUES (2, 1049);
INSERT INTO `sys_role_menu` VALUES (2, 1050);
INSERT INTO `sys_role_menu` VALUES (2, 1051);
INSERT INTO `sys_role_menu` VALUES (2, 1052);
INSERT INTO `sys_role_menu` VALUES (2, 1053);
INSERT INTO `sys_role_menu` VALUES (2, 1054);
INSERT INTO `sys_role_menu` VALUES (2, 1055);
INSERT INTO `sys_role_menu` VALUES (2, 1056);
INSERT INTO `sys_role_menu` VALUES (2, 1057);
INSERT INTO `sys_role_menu` VALUES (2, 1058);
INSERT INTO `sys_role_menu` VALUES (2, 1059);
INSERT INTO `sys_role_menu` VALUES (2, 1060);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '部门ID',
  `user_name` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
  `email` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '手机号码',
  `sex` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '密码',
  `status` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `post_id` bigint(20) NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (`user_id`, `post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户与岗位关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户和角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------

-- ----------------------------
-- Table structure for wx_answer
-- ----------------------------
DROP TABLE IF EXISTS `wx_answer`;
CREATE TABLE `wx_answer`  (
  `answer_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `answer_tg` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '题目信息',
  `answer_a` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '选项A',
  `answer_b` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '选项B',
  `answer_c` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '选择C',
  `answer_d` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '选项D',
  `answer_right` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '正确选项',
  `answer_js` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '答案解析',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建日期',
  PRIMARY KEY (`answer_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_answer
-- ----------------------------
INSERT INTO `wx_answer` VALUES (1, '那种热饮长胖少?', '无糖可乐', '拿铁咖啡', '轻甜红茶', '热橘子汁水', 'A', '无糖可乐加热也没有能量!', '2024-02-03 17:23:25');
INSERT INTO `wx_answer` VALUES (3, '哪种蔬菜含钙高?', '黄瓜', '菠菜', '白菜', '莴笋', 'B', '菠菜的含钙高', '2024-02-03 17:25:07');

-- ----------------------------
-- Table structure for wx_banner
-- ----------------------------
DROP TABLE IF EXISTS `wx_banner`;
CREATE TABLE `wx_banner`  (
  `banner_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `banner_title` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图片标题',
  `banner_image` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '轮播图片',
  `create_time` datetime(6) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`banner_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '轮播图表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_banner
-- ----------------------------
INSERT INTO `wx_banner` VALUES (28, '健康饮食', '/profile/upload/2024/10/16/Snipaste_2024-10-16_10-52-05_20241016105221A001.png', '2024-01-28 13:43:34.000000');
INSERT INTO `wx_banner` VALUES (29, '健康饮食', '/profile/upload/2024/10/16/Snipaste_2024-10-16_10-51-21_20241016105230A002.png', '2024-01-28 13:43:50.000000');
INSERT INTO `wx_banner` VALUES (31, '健康饮食', '/profile/upload/2024/10/16/Snipaste_2024-10-16_10-49-30_20241016105251A003.png', '2024-10-16 10:52:52.653000');

-- ----------------------------
-- Table structure for wx_coll
-- ----------------------------
DROP TABLE IF EXISTS `wx_coll`;
CREATE TABLE `wx_coll`  (
  `coll_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `food_id` int(11) NULL DEFAULT NULL COMMENT '食物主键',
  `food_pic` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物照片',
  `food_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物名字',
  `food_nl` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物能量',
  `pr` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '收藏人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`coll_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_coll
-- ----------------------------

-- ----------------------------
-- Table structure for wx_comment
-- ----------------------------
DROP TABLE IF EXISTS `wx_comment`;
CREATE TABLE `wx_comment`  (
  `pj_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `post_id` int(11) NULL DEFAULT NULL COMMENT '帖子ID',
  `pj_person` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '评价人名',
  `pj_p_tx` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '评价人头像',
  `pj_content` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '评价内容',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`pj_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 54 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_comment
-- ----------------------------

-- ----------------------------
-- Table structure for wx_diet_plan
-- ----------------------------
DROP TABLE IF EXISTS `wx_diet_plan`;
CREATE TABLE `wx_diet_plan`  (
  `id` int(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `nick_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '记录人',
  `meal_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '餐次类型',
  `food_list` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '食物清单',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '饮食计划' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_diet_plan
-- ----------------------------

-- ----------------------------
-- Table structure for wx_food
-- ----------------------------
DROP TABLE IF EXISTS `wx_food`;
CREATE TABLE `wx_food`  (
  `food_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '食物ID',
  `food_pic` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物图片',
  `food_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物名字',
  `food_nl` int(11) NULL DEFAULT NULL COMMENT '食物能量/每100g',
  `food_dbz` int(11) NULL DEFAULT NULL COMMENT '蛋白质/每100g',
  `food_zf` int(11) NULL DEFAULT NULL COMMENT '脂肪/每100g',
  `food_ts` int(11) NULL DEFAULT NULL COMMENT '碳水化合物/每100g',
  `food_qw` int(11) NULL DEFAULT NULL COMMENT '膳食纤维/每100g',
  `food_gi` int(11) NULL DEFAULT NULL COMMENT 'GI/每100g',
  `food_gl` int(11) NULL DEFAULT NULL COMMENT 'GL/每100g',
  `food_zl` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '资料来源',
  `food_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物分类',
  `food_sp_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食谱分类',
  `food_tj_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '推荐分类',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`food_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_food
-- ----------------------------
INSERT INTO `wx_food` VALUES (1, '/profile/upload/2024/10/16/slim_bc7c36b31c994c9dae4b730003d82661_20241016110646A008.jpg', '红薯', 86, 1, 1, 20, 3, 65, 22, '别名：地瓜、番薯、甘薯、山芋、红薯、桥头地瓜\n热量：86 大卡（100克可食部分）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-01-28 15:34:03');
INSERT INTO `wx_food` VALUES (2, '/profile/upload/2024/10/16/slim_mid_photo_url_90b58ebf84c046bd5b16db553fab9cca_20241016110822A010.jpg', '黄瓜', 16, 1, 1, 3, 5, 66, 77, '别名：青瓜、胡瓜\n热量：16 大卡（100克可食部分）\n分类：蔬果和菌藻', '2', '2', '2', '2024-01-28 15:34:25');
INSERT INTO `wx_food` VALUES (4, '/profile/upload/2024/10/16/slim_50375497d540439bbb1419b9a1b06525_20241016110955A012.jpg', '牛奶', 66, 3, 3, 5, 0, 77, 55, '别名：纯牛奶、牛乳、全脂牛奶\n热量：66 大卡（100毫升）\n分类：奶类及制品', '4', '3', '4', '2024-01-28 15:35:19');
INSERT INTO `wx_food` VALUES (6, '/profile/upload/2024/10/16/slim_mid_photo_url_1945bc70b243079727cfd0670f1b753b_20241016111306A014.jpg', '馒头', 223, 7, 1, 47, 1, 66, 77, '别名：手工馒头、大馒头、白面馒头\n热量：223 大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-01-28 15:47:57');
INSERT INTO `wx_food` VALUES (7, '/profile/upload/2024/10/16/slim_mid_photo_url_big_photo_url_f81e8de29f76e6d0c39d4142fe45764f_20241016110359A007.jpg', '米饭', 116, 3, 1, 26, 1, 77, 88, '别名：熟米饭、米、大米饭、饭、蒸米、锅巴饭、煮米饭、生米饭、白米饭、mif\n热量：116 大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '3', '1', '2024-02-02 22:49:48');
INSERT INTO `wx_food` VALUES (8, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-28-38_20250123203003A005.png', '西兰花', 34, 3, 0, 7, 3, 45, 15, '别名：绿花菜、青花菜\n热量：34 大卡（100克可食部分）\n分类：蔬果和菌藻', '2', '2', '2', '2024-02-03 10:15:23');
INSERT INTO `wx_food` VALUES (9, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-35-38_20250123203546A016.png', '鸡胸肉', 165, 31, 3, 0, 0, 0, 0, '别名：鸡脯肉、鸡白肉\n热量：165 大卡（100克）\n分类：肉禽蛋类', '3', '4', '3', '2024-02-03 11:20:45');
INSERT INTO `wx_food` VALUES (10, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-36-53_20250123203702A019.png', '燕麦片', 389, 13, 7, 66, 10, 55, 30, '别名：即食燕麦、纯燕麦片\n热量：389 大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-02-03 14:30:12');
INSERT INTO `wx_food` VALUES (11, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-29-40_20250123205459A030.png', '苹果', 52, 0, 0, 14, 2, 38, 6, '别名：平果、蘋果\n热量：52 大卡（100克可食部分）\n分类：水果', '5', '5', '2', '2024-02-03 15:45:33');
INSERT INTO `wx_food` VALUES (12, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-34-43_20250123203459A015.png', '鸡蛋', 144, 13, 10, 1, 0, 0, 0, '别名：鸡子、蛋\n热量：144 大卡（100克）\n分类：肉禽蛋类', '3', '4', '3', '2024-02-03 16:20:18');
INSERT INTO `wx_food` VALUES (13, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-36-04_20250123203613A017.png', '全麦面包', 247, 13, 3, 41, 7, 50, 25, '别名：全麦吐司、黑面包\n热量：247 大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-02-03 17:10:55');
INSERT INTO `wx_food` VALUES (14, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-27-22_20250123202736A002.png', '菠菜', 23, 2, 0, 4, 2, 15, 1, '别名：波菜、菠薐\n热量：23 大卡（100克可食部分）\n分类：蔬果和菌藻', '2', '2', '2', '2024-02-03 18:05:42');
INSERT INTO `wx_food` VALUES (15, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-31-10_20250123203257A008.png', '酸奶', 72, 3, 4, 5, 0, 36, 3, '别名：酸牛奶、优酪乳\n热量：72 大卡（100克）\n分类：奶类及制品', '4', '3', '4', '2024-02-03 19:15:27');
INSERT INTO `wx_food` VALUES (16, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-32-27_20250123203406A012.png', '糙米饭', 111, 2, 1, 23, 2, 68, 15, '别名：糙米、玄米\n热量：111大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-02-04 08:15:23');
INSERT INTO `wx_food` VALUES (17, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-36-32_20250123203642A018.png', '荞麦面', 350, 12, 2, 71, 3, 54, 27, '别名：荞麦、乌麦\n热量：350大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-02-04 08:30:45');
INSERT INTO `wx_food` VALUES (18, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-32-40_20250123203417A013.png', '玉米', 112, 4, 1, 23, 2, 55, 12, '别名：包谷、苞米\n热量：112大卡（100克）\n分类：谷薯芋、杂豆、主食', '1', '1', '1', '2024-02-04 09:15:23');
INSERT INTO `wx_food` VALUES (19, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-29-15_20250123203014A006.png', '胡萝卜', 36, 1, 0, 8, 3, 47, 4, '别名：红萝卜、甘荀\n热量：36大卡（100克）\n分类：蔬果和菌藻', '2', '2', '2', '2024-02-04 10:20:33');
INSERT INTO `wx_food` VALUES (20, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-26-55_20250123202706A001.png', '生菜', 15, 1, 0, 3, 1, 15, 1, '别名：莴苣、鹅仔菜\n热量：15大卡（100克）\n分类：蔬果和菌藻', '2', '2', '2', '2024-02-04 11:25:43');
INSERT INTO `wx_food` VALUES (21, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-27-53_20250123202802A003.png', '茄子', 24, 1, 0, 5, 2, 20, 1, '别名：紫茄、矮瓜\n热量：24大卡（100克）\n分类：蔬果和菌藻', '2', '2', '2', '2024-02-04 12:30:53');
INSERT INTO `wx_food` VALUES (22, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-34-31_20250123203451A014.png', '猪里脊肉', 143, 21, 6, 0, 0, 0, 0, '别名：里脊、嫩肉\n热量：143大卡（100克）\n分类：肉禽蛋类', '3', '4', '3', '2024-02-04 13:35:13');
INSERT INTO `wx_food` VALUES (23, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-32-05_20250123203355A011.png', '牛肉', 106, 20, 3, 0, 0, 0, 0, '别名：牛肉、黄牛肉\n热量：106大卡（100克）\n分类：肉禽蛋类', '3', '4', '3', '2024-02-04 14:40:23');
INSERT INTO `wx_food` VALUES (24, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-31-49_20250123203318A010.png', '香蕉', 93, 1, 0, 22, 2, 51, 12, '别名：甘蕉、芭蕉\n热量：93大卡（100克）\n分类：水果', '5', '5', '2', '2024-02-04 15:45:33');
INSERT INTO `wx_food` VALUES (25, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-29-29_20250123203024A007.png', '橙子', 47, 1, 0, 12, 2, 43, 5, '别名：甜橙、柳橙\n热量：47大卡（100克）\n分类：水果', '5', '5', '2', '2024-02-04 16:50:43');
INSERT INTO `wx_food` VALUES (26, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-31-32_20250123203308A009.png', '豆腐', 84, 8, 5, 2, 1, 15, 1, '别名：南豆腐、老豆腐\n热量：84大卡（100克）\n分类：豆制品', '6', '4', '3', '2024-02-04 17:55:53');
INSERT INTO `wx_food` VALUES (27, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-28-24_20250123202954A004.png', '豆浆', 31, 3, 2, 1, 0, 30, 1, '别名：黄豆浆、豆奶\n热量：31大卡（100毫升）\n分类：豆制品', '6', '3', '4', '2024-02-04 18:00:03');
INSERT INTO `wx_food` VALUES (28, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-37-46_20250123203753A020.png', '花生', 567, 26, 46, 16, 8, 14, 1, '别名：长生果、落花生\n热量：567大卡（100克）\n分类：坚果', '1', '5', '2', '2024-02-04 19:05:13');
INSERT INTO `wx_food` VALUES (29, '/profile/upload/2025/01/23/Snipaste_2025-01-23_20-38-09_20250123203818A021.png', '杏仁', 579, 21, 50, 22, 12, 0, 0, '别名：巴旦木、扁桃仁\n热量：579大卡（100克）\n分类：坚果', '2', '5', '2', '2024-02-04 20:10:23');

-- ----------------------------
-- Table structure for wx_forum_post
-- ----------------------------
DROP TABLE IF EXISTS `wx_forum_post`;
CREATE TABLE `wx_forum_post`  (
  `info_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `infoContent` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '帖子内容',
  `infoImage` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '帖子图片',
  `info_fbr` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '帖子发布人',
  `info_pic` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '发布人头像',
  `info_status` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '审核状态',
  `create_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`info_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 57 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_forum_post
-- ----------------------------

-- ----------------------------
-- Table structure for wx_infomation
-- ----------------------------
DROP TABLE IF EXISTS `wx_infomation`;
CREATE TABLE `wx_infomation`  (
  `record_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `info_title` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '资讯标题',
  `info_content` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '资讯内容',
  `info_image` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '资讯图片',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`record_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 62 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '资讯记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_infomation
-- ----------------------------
INSERT INTO `wx_infomation` VALUES (59, '香蕉是放射性最强的水果，经常吃会致癌？医生：2种香蕉尽量不吃', '55岁的林姨患高血压多年，每天都要按时服用降压药，她感觉自己快成药罐子了。\n\n为了稳定血压，林姨在饮食上其实很注意，尤其会选择能够辅助降血压的食物，比如香蕉。加上自己总看到网上说香蕉能帮助降血压，所以林姨几乎每天都会吃好几根香蕉。\n\n这天午饭后，林姨顺手拿起桌上的香蕉，但没吃几口，就感到头晕目眩，胸口似乎被重物压着，让她喘不过气。\n\n老伴见状赶紧将她送到医院，所幸送救及时，问题不大。不过医生还是耐心的提醒林姨：\n\n香蕉富含钾，但糖分含量也很高，高血压患者若长期大量摄入香蕉，其实不单止会导致血糖升高，也会影响血压的稳定。', '/profile/upload/2024/10/16/36064_20241016105724A004.jpg', '2024-01-28 13:53:44');
INSERT INTO `wx_infomation` VALUES (60, '晚上睡觉前喝水，危害比吃夜宵还大？提醒：这3种“水”不建议喝', '王师傅身体一向很好，但最近却被折腾的够呛，咋回事呢？\n\n原来最近王师傅总是感觉眼睛发干，好像里面有沙子，而且睡觉前口还很渴，喝水也不管用，一只脚还又肿又痛，为此连续几天都睡的不好，精神也变差了。\n\n后来在妻子的催促下，去医院做了检查，血液学检查结果显示抗核抗体、抗SSA、SSB抗体阳性以及类风湿因子阳性，唇腺的灶性淋巴细胞浸润等，最终王师傅被诊断为干燥综合征。\n\n不少人在晚上睡觉时老是感觉嘴巴发干，想喝水但又怕上夜尿，为什么睡前会出现嘴巴发干的情况呢？', '/profile/upload/2024/10/16/38022_20241016105906A006.jpg', '2024-01-28 13:54:10');
INSERT INTO `wx_infomation` VALUES (61, '低钠盐，是不是“送命盐”？医生提醒：3种人可能要对它敬而远之', '刘大叔患有肾病多年，近几年一直在透析维持治疗。\n\n前段时间，他身上突然出现了四肢乏力、麻木的症状，去医院一查发现血钾浓度较常人高出了许多，增加透析频率后仍是如此。\n\n了解过往史后，医生才知道问题出在哪里。\n\n原来，刘大叔高血压后听人说不能吃过咸的食物，于是他把普通食盐换成了低钠盐，连续吃了近半年时间。正是低钠盐，导致了刘大叔身体出现异常。', '/profile/upload/2024/10/16/35483_20241016105830A005.jpg', '2024-10-16 10:58:32');

-- ----------------------------
-- Table structure for wx_record
-- ----------------------------
DROP TABLE IF EXISTS `wx_record`;
CREATE TABLE `wx_record`  (
  `record_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `pr` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '记录人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '记录时间',
  `food_id` int(11) NULL DEFAULT NULL COMMENT '食物主键',
  `food_pic` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物图片',
  `food_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物名称',
  `food_nl` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物能量',
  `food_zl` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物重量',
  `food_dbz` int(11) NULL DEFAULT NULL COMMENT '蛋白质/每100g',
  `food_zf` int(11) NULL DEFAULT NULL COMMENT '脂肪/每100g',
  `food_ts` int(11) NULL DEFAULT NULL COMMENT '碳水化合物/每100g',
  `food_qw` int(11) NULL DEFAULT NULL COMMENT '膳食纤维/每100g',
  `food_gi` int(11) NULL DEFAULT NULL COMMENT 'GI/每100g',
  `food_gl` int(11) NULL DEFAULT NULL COMMENT 'GL/每100g',
  `food_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物分类',
  `food_sp_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食谱分类',
  `food_tj_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '推荐分类',
  PRIMARY KEY (`record_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 191 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_record
-- ----------------------------

-- ----------------------------
-- Table structure for wx_tj
-- ----------------------------
DROP TABLE IF EXISTS `wx_tj`;
CREATE TABLE `wx_tj`  (
  `food_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '食物ID',
  `food_pic` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物图片',
  `food_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '食物名字',
  `food_nl` int(11) NULL DEFAULT NULL COMMENT '食物能量/每100g',
  `food_yl` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '推荐热量',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`food_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_tj
-- ----------------------------

-- ----------------------------
-- Table structure for wx_user
-- ----------------------------
DROP TABLE IF EXISTS `wx_user`;
CREATE TABLE `wx_user`  (
  `user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `nickName` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `avatarUrl` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户头像',
  `openId` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户openid',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_user
-- ----------------------------

-- ----------------------------
-- Table structure for wx_userinfo
-- ----------------------------
DROP TABLE IF EXISTS `wx_userinfo`;
CREATE TABLE `wx_userinfo`  (
  `user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_nk` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '微信昵称',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户姓名',
  `user_sex` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户性别',
  `user_br` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户生日',
  `user_sg` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户身高',
  `user_tz` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户体重',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wx_userinfo
-- ----------------------------

INSERT INTO `sys_user` VALUES (1, 103, 'admin', '青禾管理员', '00', 'admin@example.invalid', '', '2', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '', NULL, 'admin', '2026-01-01 00:00:00', '', NULL, '本地演示账号，密码 admin123');
INSERT INTO `sys_user_role` VALUES (1, 1);
INSERT INTO `sys_user_post` VALUES (1, 1);

SET FOREIGN_KEY_CHECKS = 1;
