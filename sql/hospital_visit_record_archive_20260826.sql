-- ----------------------------
-- 诊疗记录归档语义补丁
-- 作用：把旧的“就诊记录/删除/作废”口径调整为“诊疗记录/归档”。
-- ----------------------------

set names utf8mb4;

update sys_menu
set menu_name = '诊疗记录',
    remark = '诊疗记录菜单',
    update_time = sysdate()
where menu_id = 2060;

update sys_menu
set menu_name = '归档',
    update_time = sysdate()
where menu_id = 2064;

update hospital_visit_record
set del_flag = '2',
    status = '0',
    update_time = sysdate()
where del_flag = '0'
  and status = '1';
