-- ============================================================
-- Foundry 管理平台 - 建表脚本（DDL）
-- 适用数据库：MySQL 8.0+ / utf8mb4
-- 说明：仅包含全部表结构（共 37 张表），不包含初始化数据；
--       初始化数据请执行 foundry_data.sql
--
-- 用法：
--   CREATE DATABASE web_admin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
--   mysql -uroot -p web_admin < sql/foundry_schema.sql
--   mysql -uroot -p web_admin < sql/foundry_data.sql
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 系统基础表
-- ============================================================

-- ----------------------------
-- 1. 部门表（sys_dept）
-- ----------------------------
create table if not exists sys_dept (
  dept_id           bigint(20)      not null auto_increment    comment '部门id',
  parent_id         bigint(20)      default 0                  comment '父部门id',
  ancestors         varchar(50)     default ''                 comment '祖级列表',
  dept_name         varchar(30)     default ''                 comment '部门名称',
  order_num         int(4)          default 0                  comment '显示顺序',
  leader            varchar(20)     default null               comment '负责人',
  phone             varchar(11)     default null               comment '联系电话',
  email             varchar(50)     default null               comment '邮箱',
  status            char(1)         default '0'                comment '部门状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (dept_id)
) engine=innodb auto_increment=200 comment = '部门表';

-- ----------------------------
-- 2. 用户信息表（sys_user）
-- ----------------------------
create table if not exists sys_user (
  user_id           bigint(20)      not null auto_increment    comment '用户ID',
  dept_id           bigint(20)      default null               comment '部门ID',
  login_name        varchar(30)     not null                   comment '登录账号',
  user_name         varchar(30)     default ''                 comment '用户昵称',
  user_type         varchar(2)      default '00'               comment '用户类型（00系统用户 01注册用户）',
  email             varchar(50)     default ''                 comment '用户邮箱',
  phonenumber       varchar(11)     default ''                 comment '手机号码',
  sex               char(1)         default '0'                comment '用户性别（0男 1女 2未知）',
  avatar            varchar(100)    default ''                 comment '头像路径',
  password          varchar(50)     default ''                 comment '密码',
  salt              varchar(20)     default ''                 comment '盐加密',
  status            char(1)         default '0'                comment '账号状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  login_ip          varchar(128)    default ''                 comment '最后登录IP',
  login_date        datetime                                   comment '最后登录时间',
  pwd_update_date   datetime                                   comment '密码最后更新时间',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (user_id)
) engine=innodb auto_increment=100 comment = '用户信息表';

-- ----------------------------
-- 3. 角色信息表（sys_role）
-- ----------------------------
create table if not exists sys_role (
  role_id           bigint(20)      not null auto_increment    comment '角色ID',
  role_name         varchar(30)     not null                   comment '角色名称',
  role_key          varchar(100)    not null                   comment '角色权限字符串',
  role_sort         int(4)          not null                   comment '显示顺序',
  data_scope        char(1)         default '1'                comment '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限）',
  status            char(1)         not null                   comment '角色状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (role_id)
) engine=innodb auto_increment=100 comment = '角色信息表';

-- ----------------------------
-- 4. 菜单权限表（sys_menu）
-- ----------------------------
create table if not exists sys_menu (
  menu_id           bigint(20)      not null auto_increment    comment '菜单ID',
  menu_name         varchar(50)     not null                   comment '菜单名称',
  parent_id         bigint(20)      default 0                  comment '父菜单ID',
  order_num         int(4)          default 0                  comment '显示顺序',
  url               varchar(200)    default '#'                comment '请求地址',
  target            varchar(20)     default ''                 comment '打开方式（menuItem页签 menuBlank新窗口）',
  menu_type         char(1)         default ''                 comment '菜单类型（M目录 C菜单 F按钮）',
  visible           char(1)         default '0'                comment '菜单状态（0显示 1隐藏）',
  is_refresh        char(1)         default '1'                comment '是否刷新（0刷新 1不刷新）',
  perms             varchar(100)    default null               comment '权限标识',
  icon              varchar(100)    default '#'                comment '菜单图标',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (menu_id)
) engine=innodb auto_increment=2000 comment = '菜单权限表';

-- ----------------------------
-- 5. 用户和角色关联表（sys_user_role）
-- ----------------------------
create table if not exists sys_user_role (
  user_id   bigint(20) not null comment '用户ID',
  role_id   bigint(20) not null comment '角色ID',
  primary key(user_id, role_id)
) engine=innodb comment = '用户和角色关联表';

-- ----------------------------
-- 6. 角色和菜单关联表（sys_role_menu）
-- ----------------------------
create table if not exists sys_role_menu (
  role_id   bigint(20) not null comment '角色ID',
  menu_id   bigint(20) not null comment '菜单ID',
  primary key(role_id, menu_id)
) engine=innodb comment = '角色和菜单关联表';

-- ----------------------------
-- 7. 角色和部门关联表（sys_role_dept）
-- ----------------------------
create table if not exists sys_role_dept (
  role_id   bigint(20) not null comment '角色ID',
  dept_id   bigint(20) not null comment '部门ID',
  primary key(role_id, dept_id)
) engine=innodb comment = '角色和部门关联表';

-- ----------------------------
-- 8. 字典类型表（sys_dict_type）
-- ----------------------------
create table if not exists sys_dict_type
(
  dict_id          bigint(20)      not null auto_increment    comment '字典主键',
  dict_name        varchar(100)    default ''                 comment '字典名称',
  dict_type        varchar(100)    default ''                 comment '字典类型',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (dict_id),
  unique (dict_type)
) engine=innodb auto_increment=100 comment = '字典类型表';

-- ----------------------------
-- 9. 字典数据表（sys_dict_data）
-- ----------------------------
create table if not exists sys_dict_data
(
  dict_code        bigint(20)      not null auto_increment    comment '字典编码',
  dict_sort        int(4)          default 0                  comment '字典排序',
  dict_label       varchar(100)    default ''                 comment '字典标签',
  dict_value       varchar(100)    default ''                 comment '字典键值',
  dict_type        varchar(100)    default ''                 comment '字典类型',
  css_class        varchar(100)    default null               comment '样式属性（其他样式扩展）',
  list_class       varchar(100)    default null               comment '表格回显样式',
  is_default       char(1)         default 'N'                comment '是否默认（Y是 N否）',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (dict_code),
  unique key uk_dict_type_value (dict_type, dict_value)
) engine=innodb auto_increment=100 comment = '字典数据表';

-- ----------------------------
-- 10. 参数配置表（sys_config）
-- ----------------------------
create table if not exists sys_config (
  config_id         int(5)          not null auto_increment    comment '参数主键',
  config_name       varchar(100)    default ''                 comment '参数名称',
  config_key        varchar(100)    default ''                 comment '参数键名',
  config_value      varchar(500)    default ''                 comment '参数键值',
  config_type       char(1)         default 'N'                comment '系统内置（Y是 N否）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (config_id)
) engine=innodb auto_increment=100 comment = '参数配置表';

-- ----------------------------
-- 11. 通知公告表（sys_notice）
-- ----------------------------
create table if not exists sys_notice (
  notice_id         int(4)          not null auto_increment    comment '公告ID',
  notice_title      varchar(50)     not null                   comment '公告标题',
  notice_type       char(1)         not null                   comment '公告类型（1通知 2公告）',
  notice_content    longtext                                   comment '公告内容',
  status            char(1)         default '0'                comment '公告状态（0正常 1关闭）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(255)    default null               comment '备注',
  primary key (notice_id)
) engine=innodb auto_increment=10 comment = '通知公告表';

-- ----------------------------
-- 12. 公告已读记录表（sys_notice_read）
-- ----------------------------
create table if not exists sys_notice_read (
  read_id          bigint(20)       not null auto_increment    comment '已读主键',
  notice_id        int(4)           not null                   comment '公告id',
  user_id          bigint(20)       not null                   comment '用户id',
  read_time        datetime         not null                   comment '阅读时间',
  primary key (read_id),
  unique key uk_user_notice (user_id, notice_id)   comment '同一用户同一公告只记录一次'
) engine=innodb auto_increment=1 comment='公告已读记录表';

-- ----------------------------
-- 13. 操作日志记录（sys_oper_log）
-- ----------------------------
create table if not exists sys_oper_log (
  oper_id           bigint(20)      not null auto_increment    comment '日志主键',
  title             varchar(50)     default ''                 comment '模块标题',
  business_type     int(2)          default 0                  comment '业务类型（0其它 1新增 2修改 3删除）',
  method            varchar(200)    default ''                 comment '方法名称',
  request_method    varchar(10)     default ''                 comment '请求方式',
  operator_type     int(1)          default 0                  comment '操作类别（0其它 1后台用户 2手机端用户）',
  oper_name         varchar(50)     default ''                 comment '操作人员',
  dept_name         varchar(50)     default ''                 comment '部门名称',
  oper_url          varchar(255)    default ''                 comment '请求URL',
  oper_ip           varchar(128)    default ''                 comment '主机地址',
  oper_location     varchar(255)    default ''                 comment '操作地点',
  oper_param        varchar(2000)   default ''                 comment '请求参数',
  json_result       varchar(2000)   default ''                 comment '返回参数',
  status            int(1)          default 0                  comment '操作状态（0正常 1异常）',
  error_msg         varchar(2000)   default ''                 comment '错误消息',
  oper_time         datetime                                   comment '操作时间',
  cost_time         bigint(20)      default 0                  comment '消耗时间',
  primary key (oper_id),
  key idx_sys_oper_log_bt (business_type),
  key idx_sys_oper_log_s  (status),
  key idx_sys_oper_log_ot (oper_time)
) engine=innodb auto_increment=100 comment = '操作日志记录';

-- ----------------------------
-- 14. 系统访问记录（sys_logininfor）
-- ----------------------------
create table if not exists sys_logininfor (
  info_id        bigint(20)     not null auto_increment   comment '访问ID',
  login_name     varchar(50)    default ''                comment '登录账号',
  ipaddr         varchar(128)   default ''                comment '登录IP地址',
  login_location varchar(255)   default ''                comment '登录地点',
  browser        varchar(50)    default ''                comment '浏览器类型',
  os             varchar(50)    default ''                comment '操作系统',
  status         char(1)        default '0'               comment '登录状态（0成功 1失败）',
  msg            varchar(255)   default ''                comment '提示消息',
  login_time     datetime                                 comment '访问时间',
  primary key (info_id),
  key idx_sys_logininfor_s  (status),
  key idx_sys_logininfor_lt (login_time)
) engine=innodb auto_increment=100 comment = '系统访问记录';

-- ----------------------------
-- 15. 后台菜单多语言表（sys_menu_i18n）
-- ----------------------------
create table if not exists sys_menu_i18n (
  menu_id           bigint(20)      not null                   comment '菜单ID',
  lang              varchar(10)     not null                   comment '语言编码',
  menu_name         varchar(100)    default ''                 comment '菜单名称(该语言)',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (menu_id, lang)
) engine=innodb default charset=utf8mb4 comment='后台菜单多语言表';

-- ============================================================
-- Foundry 管理平台 - 初始化数据脚本（DML）
-- 适用数据库：MySQL 8.0+ / utf8mb4
-- 说明：需先执行 foundry_schema.sql 建表，再执行本脚本写入初始化数据；
--       包含系统基础数据、菜单权限、字典、参数及登录页文案配置。
--       默认后台账号：admin / 123456，foundry / 123456
--
-- 用法：
--   mysql -uroot -p web_admin < sql/foundry_data.sql
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 系统基础数据
-- ============================================================

-- ----------------------------
-- 1. 部门（sys_dept，10 条）
-- ----------------------------
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (100,0,'0','Foundry科技',0,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (101,100,'0,100','深圳总公司',1,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (102,100,'0,100','长沙分公司',2,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (103,101,'0,100,101','研发部门',1,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (104,101,'0,100,101','市场部门',2,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (105,101,'0,100,101','测试部门',3,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (106,101,'0,100,101','财务部门',4,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (107,101,'0,100,101','运维部门',5,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (108,102,'0,100,102','市场部门',1,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (109,102,'0,100,102','财务部门',2,'Foundry','15888888888','foundry@qq.com','0','0','admin','2026-12-13 18:55:10','',NULL);

-- ----------------------------
-- 2. 用户（admin / 123456，foundry / 123456）（sys_user，2 条）
-- ----------------------------
INSERT INTO `sys_user` (`user_id`, `dept_id`, `login_name`, `user_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `salt`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,103,'admin','Foundry','00','foundry@163.com','15888888888','1','','df635c793d3be593fc01836fab034ece','85dc35','0','0','127.0.0.1','2026-12-20 01:03:12','2026-12-13 21:56:44','admin','2026-12-13 18:55:10','','2026-12-13 21:56:44','管理员');
INSERT INTO `sys_user` (`user_id`, `dept_id`, `login_name`, `user_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `salt`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2,105,'foundry','Foundry','00','foundry@qq.com','15666666666','1','','1c0e34100182244796b662a13f07da78','222222','0','0','127.0.0.1',NULL,NULL,'admin','2026-12-13 18:55:10','',NULL,'测试员');

-- ----------------------------
-- 3. 角色（sys_role，2 条）
-- ----------------------------
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'超级管理员','admin',1,'1','0','0','admin','2026-12-13 18:55:10','',NULL,'超级管理员');
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2,'普通角色','common',2,'2','0','0','admin','2026-12-13 18:55:10','',NULL,'普通角色');

-- ----------------------------
-- 4. 菜单与按钮权限（sys_menu）
-- ----------------------------
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'系统管理',0,1,'#','','M','0','1','','fa fa-gear','admin','2026-12-13 18:55:10','',NULL,'系统管理目录');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2,'系统监控',0,3,'#','','M','0','1','','fa fa-video-camera','admin','2026-12-13 18:55:10','',NULL,'系统监控目录');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (100,'用户管理',1,1,'/manage/system/user','','C','0','1','system:user:view','fa fa-user-o','admin','2026-12-13 18:55:10','',NULL,'用户管理菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (101,'角色管理',1,2,'/manage/system/role','','C','0','1','system:role:view','fa fa-user-secret','admin','2026-12-13 18:55:10','',NULL,'角色管理菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (102,'菜单管理',1,3,'/manage/system/menu','','C','0','1','system:menu:view','fa fa-th-list','admin','2026-12-13 18:55:10','',NULL,'菜单管理菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (103,'部门管理',1,4,'/manage/system/dept','','C','0','1','system:dept:view','fa fa-outdent','admin','2026-12-13 18:55:10','',NULL,'部门管理菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (105,'字典管理',1,6,'/manage/system/dict','','C','0','1','system:dict:view','fa fa-bookmark-o','admin','2026-12-13 18:55:10','',NULL,'字典管理菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (106,'参数设置',1,7,'/manage/system/config','','C','0','1','system:config:view','fa fa-sun-o','admin','2026-12-13 18:55:10','',NULL,'参数设置菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (107,'通知公告',1,8,'/manage/system/notice','','C','0','1','system:notice:view','fa fa-bullhorn','admin','2026-12-13 18:55:10','',NULL,'通知公告菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (109,'在线用户',2,1,'/manage/monitor/online','','C','0','1','monitor:online:view','fa fa-user-circle','admin','2026-12-13 18:55:10','',NULL,'在线用户菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (111,'数据监控',2,3,'/manage/monitor/data','','C','0','1','monitor:data:view','fa fa-bug','admin','2026-12-13 18:55:10','',NULL,'数据监控菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (112,'服务监控',2,4,'/manage/monitor/server','','C','0','1','monitor:server:view','fa fa-server','admin','2026-12-13 18:55:10','',NULL,'服务监控菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (113,'缓存监控',2,5,'/manage/monitor/cache','','C','0','1','monitor:cache:view','fa fa-cube','admin','2026-12-13 18:55:10','',NULL,'缓存监控菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (500,'操作日志',1,11,'/manage/monitor/operlog','','C','0','1','monitor:operlog:view','fa fa-address-book','admin','2026-12-13 18:55:10','',NULL,'操作日志菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (501,'登录日志',1,12,'/manage/monitor/logininfor','','C','0','1','monitor:logininfor:view','fa fa-file-image-o','admin','2026-12-13 18:55:10','',NULL,'登录日志菜单');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1000,'用户查询',100,1,'#','','F','0','1','system:user:list','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1001,'用户新增',100,2,'#','','F','0','1','system:user:add','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1002,'用户修改',100,3,'#','','F','0','1','system:user:edit','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1003,'用户删除',100,4,'#','','F','0','1','system:user:remove','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1004,'用户导出',100,5,'#','','F','0','1','system:user:export','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1005,'用户导入',100,6,'#','','F','0','1','system:user:import','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1006,'重置密码',100,7,'#','','F','0','1','system:user:resetPwd','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1007,'角色查询',101,1,'#','','F','0','1','system:role:list','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1008,'角色新增',101,2,'#','','F','0','1','system:role:add','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1009,'角色修改',101,3,'#','','F','0','1','system:role:edit','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1010,'角色删除',101,4,'#','','F','0','1','system:role:remove','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1011,'角色导出',101,5,'#','','F','0','1','system:role:export','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1012,'菜单查询',102,1,'#','','F','0','1','system:menu:list','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1013,'菜单新增',102,2,'#','','F','0','1','system:menu:add','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1014,'菜单修改',102,3,'#','','F','0','1','system:menu:edit','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1015,'菜单删除',102,4,'#','','F','0','1','system:menu:remove','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1016,'部门查询',103,1,'#','','F','0','1','system:dept:list','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1017,'部门新增',103,2,'#','','F','0','1','system:dept:add','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1018,'部门修改',103,3,'#','','F','0','1','system:dept:edit','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1019,'部门删除',103,4,'#','','F','0','1','system:dept:remove','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1025,'字典查询',105,1,'#','','F','0','1','system:dict:list','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1026,'字典新增',105,2,'#','','F','0','1','system:dict:add','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1027,'字典修改',105,3,'#','','F','0','1','system:dict:edit','#','admin','2026-12-13 18:55:10','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1028,'字典删除',105,4,'#','','F','0','1','system:dict:remove','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1029,'字典导出',105,5,'#','','F','0','1','system:dict:export','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1030,'参数查询',106,1,'#','','F','0','1','system:config:list','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1031,'参数新增',106,2,'#','','F','0','1','system:config:add','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1032,'参数修改',106,3,'#','','F','0','1','system:config:edit','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1033,'参数删除',106,4,'#','','F','0','1','system:config:remove','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1034,'参数导出',106,5,'#','','F','0','1','system:config:export','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1035,'公告查询',107,1,'#','','F','0','1','system:notice:list','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1036,'公告新增',107,2,'#','','F','0','1','system:notice:add','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1037,'公告修改',107,3,'#','','F','0','1','system:notice:edit','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1038,'公告删除',107,4,'#','','F','0','1','system:notice:remove','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1039,'操作查询',500,1,'#','','F','0','1','monitor:operlog:list','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1040,'操作删除',500,2,'#','','F','0','1','monitor:operlog:remove','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1041,'详细信息',500,3,'#','','F','0','1','monitor:operlog:detail','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1042,'日志导出',500,4,'#','','F','0','1','monitor:operlog:export','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1043,'登录查询',501,1,'#','','F','0','1','monitor:logininfor:list','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1044,'登录删除',501,2,'#','','F','0','1','monitor:logininfor:remove','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1045,'日志导出',501,3,'#','','F','0','1','monitor:logininfor:export','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1046,'账户解锁',501,4,'#','','F','0','1','monitor:logininfor:unlock','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1047,'在线查询',109,1,'#','','F','0','1','monitor:online:list','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1048,'批量强退',109,2,'#','','F','0','1','monitor:online:batchForceLogout','#','admin','2026-12-13 18:55:11','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1049,'单条强退',109,3,'#','','F','0','1','monitor:online:forceLogout','#','admin','2026-12-13 18:55:11','',NULL,'');

-- ----------------------------
-- 5. 用户-角色关联（sys_user_role，2 条）
-- ----------------------------
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1,1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (2,2);

-- ----------------------------
-- 5.1 登录页配置菜单
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2085,'登录页配置',1,10,'/manage/system/loginPage','','C','0','1','system:loginPage:view','fa fa-sign-in','admin',NOW(),'',NULL,'登录页文案配置');
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `url`, `target`, `menu_type`, `visible`, `is_refresh`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2086,'登录页配置-修改',2085,1,'#','','F','0','1','system:loginPage:edit','#','admin',NOW(),'',NULL,'');
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1,2085),(1,2086),(2,2085),(2,2086);

-- 6. 角色-菜单关联（sys_role_menu，65 条，含登录页配置 4 条）
-- ----------------------------
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,2);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,100);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,101);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,102);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,103);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,105);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,106);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,107);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,109);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,111);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,112);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,113);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,500);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,501);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1000);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1001);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1002);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1003);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1004);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1005);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1006);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1007);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1008);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1009);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1010);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1011);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1012);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1013);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1014);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1015);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1016);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1017);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1018);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1019);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1025);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1026);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1027);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1028);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1029);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1030);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1031);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1032);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1033);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1034);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1035);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1036);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1037);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1038);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1039);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1040);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1041);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1042);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1043);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1044);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1045);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1046);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1047);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1048);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1049);

-- ----------------------------
-- 7. 角色-部门关联（sys_role_dept，3 条）
-- ----------------------------
INSERT INTO `sys_role_dept` (`role_id`, `dept_id`) VALUES (2,100);
INSERT INTO `sys_role_dept` (`role_id`, `dept_id`) VALUES (2,101);
INSERT INTO `sys_role_dept` (`role_id`, `dept_id`) VALUES (2,105);

-- ----------------------------
-- 8. 字典类型（sys_dict_type，12 条）
-- ----------------------------
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'用户性别','sys_user_sex','0','admin','2026-12-13 18:55:11','',NULL,'用户性别列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2,'菜单状态','sys_show_hide','0','admin','2026-12-13 18:55:11','',NULL,'菜单状态列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (3,'系统开关','sys_normal_disable','0','admin','2026-12-13 18:55:11','',NULL,'系统开关列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (6,'系统是否','sys_yes_no','0','admin','2026-12-13 18:55:11','',NULL,'系统是否列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (7,'通知类型','sys_notice_type','0','admin','2026-12-13 18:55:11','',NULL,'通知类型列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (8,'通知状态','sys_notice_status','0','admin','2026-12-13 18:55:11','',NULL,'通知状态列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (9,'操作类型','sys_oper_type','0','admin','2026-12-13 18:55:11','',NULL,'操作类型列表');
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (10,'系统状态','sys_common_status','0','admin','2026-12-13 18:55:11','',NULL,'登录状态列表');

-- ----------------------------
-- 9. 字典数据（sys_dict_data，33 条）
-- ----------------------------
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,1,'男','0','sys_user_sex','','','Y','0','admin','2026-12-13 18:55:11','',NULL,'性别男');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2,2,'女','1','sys_user_sex','','','N','0','admin','2026-12-13 18:55:11','',NULL,'性别女');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (3,3,'未知','2','sys_user_sex','','','N','0','admin','2026-12-13 18:55:11','',NULL,'性别未知');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (4,1,'显示','0','sys_show_hide','','primary','Y','0','admin','2026-12-13 18:55:11','',NULL,'显示菜单');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (5,2,'隐藏','1','sys_show_hide','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'隐藏菜单');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (6,1,'正常','0','sys_normal_disable','','primary','Y','0','admin','2026-12-13 18:55:11','',NULL,'正常状态');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (7,2,'停用','1','sys_normal_disable','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'停用状态');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (12,1,'是','Y','sys_yes_no','','primary','Y','0','admin','2026-12-13 18:55:11','',NULL,'系统默认是');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (13,2,'否','N','sys_yes_no','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'系统默认否');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (14,1,'通知','1','sys_notice_type','','warning','Y','0','admin','2026-12-13 18:55:11','',NULL,'通知');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (15,2,'公告','2','sys_notice_type','','success','N','0','admin','2026-12-13 18:55:11','',NULL,'公告');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (16,1,'正常','0','sys_notice_status','','primary','Y','0','admin','2026-12-13 18:55:11','',NULL,'正常状态');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (17,2,'关闭','1','sys_notice_status','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'关闭状态');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (18,99,'其他','0','sys_oper_type','','info','N','0','admin','2026-12-13 18:55:11','',NULL,'其他操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (19,1,'新增','1','sys_oper_type','','info','N','0','admin','2026-12-13 18:55:11','',NULL,'新增操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (20,2,'修改','2','sys_oper_type','','info','N','0','admin','2026-12-13 18:55:11','',NULL,'修改操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (21,3,'删除','3','sys_oper_type','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'删除操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (22,4,'授权','4','sys_oper_type','','primary','N','0','admin','2026-12-13 18:55:11','',NULL,'授权操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (23,5,'导出','5','sys_oper_type','','warning','N','0','admin','2026-12-13 18:55:11','',NULL,'导出操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (24,6,'导入','6','sys_oper_type','','warning','N','0','admin','2026-12-13 18:55:11','',NULL,'导入操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (25,7,'强退','7','sys_oper_type','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'强退操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (26,8,'生成代码','8','sys_oper_type','','warning','N','0','admin','2026-12-13 18:55:11','',NULL,'生成操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (27,9,'清空数据','9','sys_oper_type','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'清空操作');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (28,1,'成功','0','sys_common_status','','primary','N','0','admin','2026-12-13 18:55:11','',NULL,'正常状态');
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (29,2,'失败','1','sys_common_status','','danger','N','0','admin','2026-12-13 18:55:11','',NULL,'停用状态');

-- ----------------------------
-- 10. 系统参数（sys_config，33 条，含登录页文案配置 22 条）
-- ----------------------------
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'主框架页-默认皮肤样式名称','sys.index.skinName','skin-blue','Y','admin','2026-12-13 18:55:11','',NULL,'蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (2,'用户管理-账号初始密码','sys.user.initPassword','123456','Y','admin','2026-12-13 18:55:11','',NULL,'初始化密码 123456');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (3,'主框架页-侧边栏主题','sys.index.sideTheme','theme-dark','Y','admin','2026-12-13 18:55:12','',NULL,'深黑主题theme-dark，浅色主题theme-light，深蓝主题theme-blue');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (4,'账号自助-是否开启用户注册功能','sys.account.registerUser','false','Y','admin','2026-12-13 18:55:12','',NULL,'是否开启注册用户功能（true开启，false关闭）');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (5,'用户管理-密码字符范围','sys.account.chrtype','0','Y','admin','2026-12-13 18:55:12','',NULL,'默认任意字符范围，0任意（密码可以输入任意字符），1数字（密码只能为0-9数字），2英文字母（密码只能为a-z和A-Z字母），3字母和数字（密码必须包含字母，数字）,4字母数字和特殊字符（目前支持的特殊字符包括：~!@#$%^&*()-=_+）');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (6,'用户管理-初始密码修改策略','sys.account.initPasswordModify','1','Y','admin','2026-12-13 18:55:12','',NULL,'0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (7,'用户管理-账号密码更新周期','sys.account.passwordValidateDays','0','Y','admin','2026-12-13 18:55:12','',NULL,'密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (8,'主框架页-菜单导航显示风格','sys.index.menuStyle','default','Y','admin','2026-12-13 18:55:12','',NULL,'菜单导航显示风格（default为左侧导航菜单，topnav为顶部导航菜单）');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (9,'主框架页-是否开启页脚','sys.index.footer','true','Y','admin','2026-12-13 18:55:12','',NULL,'是否开启底部页脚显示（true显示，false隐藏）');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (10,'主框架页-是否开启页签','sys.index.tagsView','true','Y','admin','2026-12-13 18:55:12','',NULL,'是否开启菜单多页签显示（true显示，false隐藏）');
INSERT INTO `sys_config` (`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`) VALUES ('后台标题','sys.index.title','首页','N','admin',NOW(),'后台浏览器tab标题，可自定义');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (11,'用户登录-黑名单列表','sys.login.blackIPList','','Y','admin','2026-12-13 18:55:12','',NULL,'设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');

-- ----------------------------
-- 10.1 登录页文案配置（sys_config，22 条，后台「登录页配置」页面维护）
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (12,'登录页配置','login.title.zh','系统登录','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (13,'登录页配置','login.title.en','Sign In','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (14,'登录页配置','login.brand.zh','Foundry Boot','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (15,'登录页配置','login.brand.en','Foundry Boot','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (16,'登录页配置','login.welcome.zh','欢迎使用','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (17,'登录页配置','login.welcome.en','Welcome to','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (18,'登录页配置','login.slogan.zh','人生来是自由的，却无处不收枷锁的约束','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (19,'登录页配置','login.slogan.en','Man is born free, yet everywhere he is in chains','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (20,'登录页配置','login.formTitle.zh','登录：','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (21,'登录页配置','login.formTitle.en','Sign In:','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (22,'登录页配置','login.username.zh','用户名','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (23,'登录页配置','login.username.en','Username','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (24,'登录页配置','login.password.zh','密码','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (25,'登录页配置','login.password.en','Password','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (26,'登录页配置','login.captcha.zh','验证码','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (27,'登录页配置','login.captcha.en','Captcha','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (28,'登录页配置','login.remember.zh','记住我','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (29,'登录页配置','login.remember.en','Remember Me','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (30,'登录页配置','login.button.zh','登录','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (31,'登录页配置','login.button.en','Sign In','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (32,'登录页配置','login.capabilities.zh','用户与权限管理：账号、角色、菜单、部门与数据权限的统一管控
通知公告：公告发布与已读状态跟踪
日志与监控：登录、操作日志与服务状态全程可追溯
数据权限：五级数据范围隔离，按部门与角色精细授权
开箱即用：虚拟线程、Druid 连接池与安全加固预置','N','admin',NOW(),'',NULL,'登录页文案');
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (33,'登录页配置','login.capabilities.en','Users & Permissions: accounts, roles, menus, departments and data scopes
Notices: announcements with read-status tracking
Audit & Monitoring: traceable login logs, operation logs and service metrics
Data Scope: five-level row-level access control by department and role
Ready to Use: virtual threads, Druid pooling and security hardening built in','N','admin',NOW(),'',NULL,'登录页文案');

-- ----------------------------
-- 后台菜单多语言（sys_menu_i18n，仅后台菜单/目录，不含 CMS）
-- ----------------------------
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (1, 'en', 'System', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (2, 'en', 'Monitor', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (100, 'en', 'Users', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (101, 'en', 'Roles', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (102, 'en', 'Menus', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (103, 'en', 'Departments', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (105, 'en', 'Dict Data', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (106, 'en', 'Settings', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (107, 'en', 'Notices', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (109, 'en', 'Online Users', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (111, 'en', 'Data Monitor', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (112, 'en', 'Server Monitor', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (113, 'en', 'Cache Monitor', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (500, 'en', 'Operation Logs', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (501, 'en', 'Login Logs', 'admin');
INSERT INTO `sys_menu_i18n` (`menu_id`, `lang`, `menu_name`, `update_by`) VALUES (2085, 'en', 'Login Page', 'admin');
