-- ============================================================
-- 老人基础档案模块：表结构 + 菜单权限
-- 可重复执行（IF NOT EXISTS / WHERE NOT EXISTS）
-- ============================================================

-- 1. 老人档案（健康档案字段直接放本表，一老人一条）
CREATE TABLE IF NOT EXISTS `elder` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '性别 0男 1女',
  `birthday` date DEFAULT NULL COMMENT '出生日期',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(200) DEFAULT NULL COMMENT '家庭住址',
  `blood_type` varchar(10) DEFAULT NULL COMMENT '血型',
  `health_tag` varchar(200) DEFAULT NULL COMMENT '健康标签，逗号分隔',
  `emergency_contact` varchar(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` varchar(20) DEFAULT NULL COMMENT '紧急联系电话',
  `bed_id` bigint DEFAULT NULL COMMENT '绑定床位ID',
  `check_in_date` date DEFAULT NULL COMMENT '入住日期',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0未入住 1在住 2待退 3已退住',
  `past_history` varchar(500) DEFAULT NULL COMMENT '既往病史',
  `allergy_history` varchar(500) DEFAULT NULL COMMENT '过敏史',
  `medication_history` varchar(500) DEFAULT NULL COMMENT '用药史',
  `blood_pressure` varchar(20) DEFAULT NULL COMMENT '血压，如 130/85',
  `blood_sugar` decimal(5,2) DEFAULT NULL COMMENT '血糖 mmol/L',
  `heart_rate` int DEFAULT NULL COMMENT '心率',
  `temperature` decimal(4,1) DEFAULT NULL COMMENT '体温 ℃',
  `health_time` datetime DEFAULT NULL COMMENT '体征测量时间',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bed_id` (`bed_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='老人档案';

-- 2. 家属信息
CREATE TABLE IF NOT EXISTS `elder_family` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `elder_id` bigint NOT NULL COMMENT '老人ID',
  `name` varchar(50) NOT NULL COMMENT '家属姓名',
  `relation` varchar(20) DEFAULT NULL COMMENT '与老人关系',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `visit_permission` tinyint NOT NULL DEFAULT '1' COMMENT '探视权限 0禁止 1允许',
  `push_enabled` tinyint NOT NULL DEFAULT '1' COMMENT '消息推送 0关闭 1开启',
  `remark` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_elder_id` (`elder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='老人家属';

-- 3. 床位（房间信息冗余在床位行上，房间列表按 room_no 分组）
CREATE TABLE IF NOT EXISTS `bed` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `room_no` varchar(20) NOT NULL COMMENT '房间号',
  `floor` int DEFAULT NULL COMMENT '楼层',
  `room_type` varchar(20) DEFAULT NULL COMMENT '房间类型 单人间/双人间/多人间',
  `price` decimal(10,2) DEFAULT NULL COMMENT '床位月费',
  `bed_no` varchar(20) NOT NULL COMMENT '床位号',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0空闲 1入住 2待退',
  `elder_id` bigint DEFAULT NULL COMMENT '当前入住老人ID',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_bed` (`room_no`,`bed_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='床位';

-- 4. 床位分配记录
CREATE TABLE IF NOT EXISTS `bed_assign_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `bed_id` bigint NOT NULL COMMENT '床位ID',
  `elder_id` bigint NOT NULL COMMENT '老人ID',
  `assign_time` datetime NOT NULL COMMENT '分配时间',
  `release_time` datetime DEFAULT NULL COMMENT '释放时间',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0使用中 1已释放',
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bed` (`bed_id`),
  KEY `idx_elder` (`elder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='床位分配记录';

-- 5. 菜单：老人档案（一级） + 老人信息、床位管理（二级）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '老人档案', 0, 2, 'elder', NULL, '', '', 1, 0, 'M', '0', '0', NULL, 'peoples',
       'admin', SYSDATE(), '老人基础档案模块'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE parent_id = 0 AND path = 'elder');

SET @elderMenuId := (SELECT menu_id FROM sys_menu WHERE parent_id = 0 AND path = 'elder' LIMIT 1);

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '老人信息', @elderMenuId, 1, 'info', 'elder/info/index', '', '', 1, 0, 'C', '0', '0',
       'elder:info:list', '#', 'admin', SYSDATE(), '老人信息管理'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE parent_id = @elderMenuId AND path = 'info');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '床位管理', @elderMenuId, 2, 'bed', 'elder/bed/index', '', '', 1, 0, 'C', '0', '0',
       'elder:bed:list', '#', 'admin', SYSDATE(), '床位管理'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE parent_id = @elderMenuId AND path = 'bed');

SET @elderInfoId := (SELECT menu_id FROM sys_menu WHERE parent_id = @elderMenuId AND path = 'info' LIMIT 1);
SET @elderBedId  := (SELECT menu_id FROM sys_menu WHERE parent_id = @elderMenuId AND path = 'bed' LIMIT 1);

-- 老人信息按钮
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '老人查询',@elderInfoId,1,'#','','','',1,0,'F','0','0','elder:info:query','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:info:query');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '老人新增',@elderInfoId,2,'#','','','',1,0,'F','0','0','elder:info:add','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:info:add');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '老人修改',@elderInfoId,3,'#','','','',1,0,'F','0','0','elder:info:edit','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:info:edit');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '老人删除',@elderInfoId,4,'#','','','',1,0,'F','0','0','elder:info:remove','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:info:remove');

-- 床位按钮
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '床位查询',@elderBedId,1,'#','','','',1,0,'F','0','0','elder:bed:query','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:bed:query');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '床位新增',@elderBedId,2,'#','','','',1,0,'F','0','0','elder:bed:add','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:bed:add');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '床位修改',@elderBedId,3,'#','','','',1,0,'F','0','0','elder:bed:edit','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:bed:edit');
INSERT INTO sys_menu (menu_name,parent_id,order_num,path,component,query,route_name,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT '床位删除',@elderBedId,4,'#','','','',1,0,'F','0','0','elder:bed:remove','#','admin',SYSDATE(),''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms='elder:bed:remove');

-- 角色授权（一级 + 二级 + 按钮）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
JOIN sys_menu m ON m.menu_id = @elderMenuId
                OR m.parent_id IN (@elderMenuId, @elderInfoId, @elderBedId)
WHERE r.role_id IN (1, 2)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.role_id AND rm.menu_id = m.menu_id);
