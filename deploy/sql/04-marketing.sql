-- PopDrop 营销库
USE popdrop_marketing;

CREATE TABLE IF NOT EXISTS t_coupon_template (
  id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  template_code       VARCHAR(64)     NOT NULL,
  name                VARCHAR(128)    NOT NULL,
  type                TINYINT         NOT NULL COMMENT '0满减 1折扣 2立减',
  source              TINYINT         NOT NULL DEFAULT 0 COMMENT '0店铺 1平台',
  target              TINYINT         NOT NULL DEFAULT 1 COMMENT '0商品 1全场',
  goods               JSON            NULL COMMENT '适用商品',
  discount_amount     DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  discount_rate       DECIMAL(4,2)    NOT NULL DEFAULT 0.00,
  max_discount_amount DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  threshold_amount    DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  valid_start         DATETIME        NOT NULL,
  valid_end           DATETIME        NOT NULL,
  valid_days          INT             NOT NULL DEFAULT 0,
  stock               INT             NOT NULL DEFAULT 0,
  receive_count       INT             NOT NULL DEFAULT 0,
  per_user_limit      INT             NOT NULL DEFAULT 1,
  status              TINYINT         NOT NULL DEFAULT 0 COMMENT '0草稿 1进行中 2已结束 3已终止',
  description         VARCHAR(255)    NOT NULL DEFAULT '',
  created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_template_code (template_code),
  KEY idx_status_time (status, valid_start, valid_end)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='券模板';

CREATE TABLE IF NOT EXISTS t_user_coupon (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id        BIGINT UNSIGNED NOT NULL,
  template_id    BIGINT UNSIGNED NOT NULL,
  coupon_code    VARCHAR(64)     NOT NULL,
  receive_count  INT             NOT NULL DEFAULT 1 COMMENT '同模板领取序号',
  status         TINYINT         NOT NULL DEFAULT 0 COMMENT '0未使用 1锁定 2已使用 3已过期',
  receive_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  valid_start    DATETIME        NOT NULL,
  valid_end      DATETIME        NOT NULL,
  use_time       DATETIME        NULL,
  lock_time      DATETIME        NULL,
  order_no       VARCHAR(32)     NULL,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_coupon_code (coupon_code),
  UNIQUE KEY uk_user_template_receive_count (user_id, template_id, receive_count),
  KEY idx_user_status_expire (user_id, status, valid_end),
  KEY idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户券';

CREATE TABLE IF NOT EXISTS t_coupon_task (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  task_name    VARCHAR(128)    NOT NULL,
  template_id  BIGINT UNSIGNED NOT NULL,
  target_type  TINYINT         NOT NULL DEFAULT 0 COMMENT '0全部用户 1指定用户 2指定标签',
  target_value TEXT            NULL COMMENT '用户ID列表或标签',
  total_count  INT             NOT NULL DEFAULT 0,
  success_count INT            NOT NULL DEFAULT 0,
  fail_count   INT             NOT NULL DEFAULT 0,
  status       TINYINT         NOT NULL DEFAULT 0 COMMENT '0待执行 1执行中 2已完成 3部分失败 4已终止',
  operator_id  BIGINT UNSIGNED NULL,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status_create (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='批量发券任务';

CREATE TABLE IF NOT EXISTS t_coupon_task_fail (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  task_id    BIGINT UNSIGNED NOT NULL,
  user_id    BIGINT UNSIGNED NOT NULL,
  reason     VARCHAR(255)    NOT NULL DEFAULT '',
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发券失败明细';

CREATE TABLE IF NOT EXISTS t_coupon_template_log (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  template_id BIGINT UNSIGNED NOT NULL,
  operator_id BIGINT UNSIGNED NULL,
  action      VARCHAR(32)     NOT NULL COMMENT 'CREATE/UPDATE/START/STOP',
  before_json JSON            NULL,
  after_json  JSON            NULL,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_template_id (template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='券模板操作日志';

CREATE TABLE IF NOT EXISTS t_coupon_template_remind (
  id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id             BIGINT UNSIGNED NOT NULL,
  event_id            BIGINT UNSIGNED NOT NULL,
  remind_time_minutes INT             NOT NULL DEFAULT 0 COMMENT '提前分钟数',
  status              TINYINT         NOT NULL DEFAULT 0 COMMENT '0待提醒 1已提醒 2已取消',
  created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_event (user_id, event_id),
  KEY idx_remind_status (status, remind_time_minutes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='开售提醒';

CREATE TABLE IF NOT EXISTS t_user_coupon_log (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_coupon_id BIGINT UNSIGNED NOT NULL,
  user_id        BIGINT UNSIGNED NOT NULL,
  action         VARCHAR(32)     NOT NULL COMMENT 'RECEIVE/LOCK/UNLOCK/USE/EXPIRE',
  order_no       VARCHAR(32)     NULL,
  remark         VARCHAR(255)    NOT NULL DEFAULT '',
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_coupon_id (user_coupon_id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户券流水';
