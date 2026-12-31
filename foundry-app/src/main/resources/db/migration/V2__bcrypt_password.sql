-- 升级到 BCrypt 密码哈希：BCrypt 密文 60 字符，原 sys_user.password varchar(50) 长度不足
-- 已有数据库执行本脚本一次即可（幂等：已达 100 长度时无需再执行）
ALTER TABLE sys_user MODIFY COLUMN password varchar(100) DEFAULT '' COMMENT '用户密码（BCrypt）';
