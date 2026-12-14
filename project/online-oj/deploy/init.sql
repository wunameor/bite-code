/*
要求：
1. 都是以 tb 开头
2. 都是小写字母
3. 不同单词之间用下划线分割
*/

-- 管理员表的创建
create table if not exists tb_sys_user (
    user_id     bigint       not null                           comment 'id（主键）', -- 不能用 auto_increment 自增，因为使用分布式，可能会有重复的问题
    user_name   varchar(30)  not null                           comment '管理员名称',
    password    varchar(255) not null                           comment '密码哈希（BCrypt），禁止存明文',
    status      tinyint      not null default 1                 comment '状态：1 启用，0 禁用',
    create_by   bigint       not null default 0                 comment '创建人，0 表示系统初始化',
    create_time datetime     not null default current_timestamp comment '创建时间',
    update_by   bigint                                           comment '更新人',
    update_time datetime     not null default current_timestamp
                             on update current_timestamp         comment '更新时间',
    primary key (user_id),
    unique key `uk_user_name` (user_name)
) engine = InnoDB
  default charset = utf8mb4
  collate = utf8mb4_0900_ai_ci
  comment = '后台管理员表';
