-- PopDrop 后台库
USE popdrop_admin;

CREATE TABLE IF NOT EXISTS t_admin_user (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username        VARCHAR(32)     NOT NULL,
  password_hash   VARCHAR(100)    NOT NULL,
  nickname        VARCHAR(32)     NOT NULL DEFAULT '',
  role            VARCHAR(32)     NOT NULL DEFAULT 'ADMIN',
  status          TINYINT         NOT NULL DEFAULT 1,
  last_login_time DATETIME        NULL,
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='运营账号';

CREATE TABLE IF NOT EXISTS t_operation_log (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  admin_id      BIGINT UNSIGNED NOT NULL,
  admin_name    VARCHAR(32)     NOT NULL DEFAULT '',
  module        VARCHAR(32)     NOT NULL,
  action        VARCHAR(32)     NOT NULL,
  biz_id        VARCHAR(64)     NULL,
  request_json  JSON            NULL,
  response_json JSON            NULL,
  ip            VARCHAR(64)     NOT NULL DEFAULT '',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_admin_create (admin_id, created_at),
  KEY idx_biz_id (biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='后台操作日志';
