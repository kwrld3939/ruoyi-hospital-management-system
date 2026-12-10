-- ----------------------------
-- 医院业务-AI智能导诊记录表
-- 用途：记录每次导诊的输入、推荐结果与最终挂号科室，用于统计采纳率与导诊效果评估
-- ----------------------------

set names utf8mb4;

create table if not exists hospital_triage_record (
  triage_id                    bigint(20)   not null auto_increment    comment '导诊记录ID',
  patient_id                   bigint(20)   not null                   comment '患者ID',
  chief_complaint              varchar(500) not null                   comment '主诉',
  recommended_department_id    bigint(20)   default null               comment '推荐科室ID',
  recommended_department_name  varchar(100) default ''                 comment '推荐科室名称',
  actual_department_id         bigint(20)   default null               comment '实际挂号科室ID',
  actual_department_name       varchar(100) default ''                 comment '实际挂号科室名称',
  adopted                      char(1)      default '0'                comment '采纳情况（0待确认 1采纳 2未采纳）',
  emergency                    char(1)      default '0'                comment '是否急危重症提示（0否 1是）',
  fallback_used                char(1)      default '0'                comment '是否规则兜底（0否 1是）',
  duration_ms                  int(11)      default 0                  comment '模型响应耗时（毫秒）',
  operator_id                  bigint(20)   default null               comment '操作人用户ID',
  operator_name                varchar(64)  default ''                 comment '操作人姓名',
  create_time                  datetime                                comment '创建时间',
  update_time                  datetime                                comment '更新时间',
  primary key (triage_id),
  key idx_triage_patient (patient_id),
  key idx_triage_create_time (create_time),
  key idx_triage_recommended (recommended_department_id)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_general_ci comment = 'AI智能导诊记录表';
