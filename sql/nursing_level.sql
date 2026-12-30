-- ============================================================
-- 护理等级（nursing_level）：建表 + 菜单/按钮权限 + 角色授权
-- 说明：脚本可重复执行，不会产生重复菜单
-- 执行库：zzyl
-- ============================================================

-- 1. 护理等级表（与课程 DDL 对齐：name 唯一、plan_id/fee 非空、status tinyint(1)、时间默认值）
CREATE TABLE IF NOT EXISTS `nursing_level` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '等级名称',
  `plan_id` bigint NOT NULL COMMENT '护理计划ID',
  `fee` decimal(10,2) NOT NULL COMMENT '护理费用',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态（0：禁用，1：启用）',
  `description` varchar(255) DEFAULT NULL COMMENT '等级说明',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人id',
  `update_by` bigint DEFAULT NULL COMMENT '更新人id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='护理等级表';

-- 2. 菜单：挂在“服务管理”（path = nursing）下，排在护理计划之后
SET @nursingMenuId := (SELECT menu_id FROM sys_menu WHERE parent_id = 0 AND path = 'nursing' LIMIT 1);

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '护理等级', @nursingMenuId, 3, 'level', 'nursing/level/index', '', '',
       1, 0, 'C', '0', '0', 'nursing:level:list', '#',
       'admin', SYSDATE(), '护理等级菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE parent_id = @nursingMenuId AND path = 'level');

SET @levelMenuId := (SELECT menu_id FROM sys_menu WHERE parent_id = @nursingMenuId AND path = 'level' LIMIT 1);

-- 3. 按钮权限（查询/新增/修改/删除）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '护理等级查询', @levelMenuId, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'nursing:level:query', '#', 'admin', SYSDATE(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'nursing:level:query');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '护理等级新增', @levelMenuId, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'nursing:level:add', '#', 'admin', SYSDATE(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'nursing:level:add');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '护理等级修改', @levelMenuId, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'nursing:level:edit', '#', 'admin', SYSDATE(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'nursing:level:edit');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon,
                      create_by, create_time, remark)
SELECT '护理等级删除', @levelMenuId, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'nursing:level:remove', '#', 'admin', SYSDATE(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'nursing:level:remove');

-- 4. 授权给角色 1、2（admin / common），已存在则跳过
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
JOIN sys_menu m ON m.menu_id = @levelMenuId OR m.parent_id = @levelMenuId
WHERE r.role_id IN (1, 2)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.role_id AND rm.menu_id = m.menu_id);

-- 5. 演示数据（可选，不需要可删除）
INSERT INTO nursing_level (name, plan_id, fee, status, description, create_by, create_time)
SELECT '一级护理等级', p.id, 2000.00, 1, '生活自理长者，提供基础照护', 1, SYSDATE()
FROM nursing_plan p
WHERE NOT EXISTS (SELECT 1 FROM nursing_level WHERE name = '一级护理等级')
LIMIT 1;

INSERT INTO nursing_level (name, plan_id, fee, status, description, create_by, create_time)
SELECT '二级护理等级', p.id, 3500.00, 1, '半自理长者，增加日常协助与健康监测', 1, SYSDATE()
FROM nursing_plan p
WHERE NOT EXISTS (SELECT 1 FROM nursing_level WHERE name = '二级护理等级')
LIMIT 1;
