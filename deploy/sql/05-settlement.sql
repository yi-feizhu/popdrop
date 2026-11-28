-- PopDrop 结算库
USE popdrop_settlement;

CREATE TABLE IF NOT EXISTS t_coupon_settlement (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no         VARCHAR(32)     NOT NULL,
  user_id          BIGINT UNSIGNED NOT NULL,
  user_coupon_id   BIGINT UNSIGNED NOT NULL,
  template_id      BIGINT UNSIGNED NOT NULL,
  coupon_name      VARCHAR(128)    NOT NULL DEFAULT '',
  discount_amount  DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  order_amount     DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  pay_amount       DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  status           TINYINT         NOT NULL DEFAULT 0 COMMENT '0待结算 1已结算 2已退款',
  settle_time      DATETIME        NULL,
  created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_user_coupon_id (user_coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='券结算';
