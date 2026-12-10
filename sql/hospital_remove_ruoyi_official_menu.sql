-- 删除系统中的“若依官网”菜单及其角色关联。
delete from sys_role_menu where menu_id = 4;
delete from sys_menu where menu_id = 4;
