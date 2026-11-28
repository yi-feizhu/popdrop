-- PopDrop 用户库
USE popdrop_user;

CREATE TABLE IF NOT EXISTS t_user (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username      VARCHAR(32)     NOT NULL COMMENT '用户名',
  phone         VARCHAR(20)     NOT NULL COMMENT '手机号',
  password_hash VARCHAR(100)    NOT NULL COMMENT 'BCrypt 密码',
  nickname      VARCHAR(32)     NOT NULL DEFAULT '' COMMENT '昵称',
  avatar_url    VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '头像',
  member_level  TINYINT         NOT NULL DEFAULT 1 COMMENT '会员等级',
  member_title  VARCHAR(32)     NOT NULL DEFAULT '' COMMENT '会员称号',
  status        TINYINT         NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户';

CREATE TABLE IF NOT EXISTS t_user_address (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id        BIGINT UNSIGNED NOT NULL,
  receiver_name  VARCHAR(32)     NOT NULL,
  receiver_phone VARCHAR(20)     NOT NULL,
  region         VARCHAR(128)    NOT NULL COMMENT '省市区',
  detail         VARCHAR(255)    NOT NULL COMMENT '详细地址',
  is_default     TINYINT         NOT NULL DEFAULT 0,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收货地址';
