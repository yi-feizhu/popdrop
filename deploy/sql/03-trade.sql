-- PopDrop 交易库
USE popdrop_trade;

CREATE TABLE IF NOT EXISTS t_brand (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  brand_name  VARCHAR(64)     NOT NULL,
  logo_url    VARCHAR(255)    NOT NULL DEFAULT '',
  description VARCHAR(255)    NOT NULL DEFAULT '',
  status      TINYINT         NOT NULL DEFAULT 1,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_brand_name (brand_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='品牌';

CREATE TABLE IF NOT EXISTS t_product (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  brand_id    BIGINT UNSIGNED NOT NULL,
  name        VARCHAR(128)    NOT NULL,
  subtitle    VARCHAR(255)    NOT NULL DEFAULT '',
  category    VARCHAR(32)     NOT NULL DEFAULT '' COMMENT '潮玩盲盒/中国积木/手办等',
  main_image  VARCHAR(255)    NOT NULL DEFAULT '',
  images      JSON            NULL COMMENT '轮播图',
  description TEXT            NULL,
  status      TINYINT         NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_brand_id (brand_id),
  KEY idx_status_create (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品';

CREATE TABLE IF NOT EXISTS t_product_sku (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  product_id     BIGINT UNSIGNED NOT NULL,
  sku_code       VARCHAR(64)     NOT NULL,
  spec           VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '规格',
  price          DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  original_price DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  stock          INT             NOT NULL DEFAULT 0,
  image          VARCHAR(255)    NOT NULL DEFAULT '',
  status         TINYINT         NOT NULL DEFAULT 1,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sku_code (sku_code),
  KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品SKU';

CREATE TABLE IF NOT EXISTS t_drop_event (
  id                   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  event_no             VARCHAR(32)     NOT NULL,
  product_id           BIGINT UNSIGNED NOT NULL,
  title                VARCHAR(128)    NOT NULL,
  cover_image          VARCHAR(255)    NOT NULL DEFAULT '',
  sale_type            VARCHAR(16)     NOT NULL COMMENT 'PRIORITY/LOTTERY/FLASH',
  status               TINYINT         NOT NULL DEFAULT 0 COMMENT '0待发布 1预约中 2报名中 3开售中 4已结束 5已取消',
  sale_start           DATETIME        NOT NULL,
  sale_end             DATETIME        NOT NULL,
  draw_time            DATETIME        NULL COMMENT '摇号时间',
  order_expire_minutes INT             NOT NULL DEFAULT 15,
  pay_deadline_minutes INT             NOT NULL DEFAULT 30,
  coupon_supported     TINYINT         NOT NULL DEFAULT 1,
  total_stock          INT             NOT NULL DEFAULT 0,
  sort                 INT             NOT NULL DEFAULT 0,
  created_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_event_no (event_no),
  KEY idx_status_sale_start (status, sale_start),
  KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发售场次';

CREATE TABLE IF NOT EXISTS t_drop_event_sku (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  event_id       BIGINT UNSIGNED NOT NULL,
  sku_id         BIGINT UNSIGNED NOT NULL,
  total_stock    INT             NOT NULL DEFAULT 0,
  available_stock INT            NOT NULL DEFAULT 0,
  sold_stock     INT             NOT NULL DEFAULT 0,
  limit_per_user INT             NOT NULL DEFAULT 1,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_event_sku (event_id, sku_id),
  KEY idx_event_id (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='场次SKU库存';

CREATE TABLE IF NOT EXISTS t_lottery_entry (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  event_id      BIGINT UNSIGNED NOT NULL,
  user_id       BIGINT UNSIGNED NOT NULL,
  status        TINYINT         NOT NULL DEFAULT 0 COMMENT '0已报名 1已中签 2未中签 3已购买 4已放弃',
  entry_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  win_time      DATETIME        NULL,
  pay_deadline  DATETIME        NULL,
  order_no      VARCHAR(32)     NULL,
  seed          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '可复现随机种子',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_event_user (event_id, user_id),
  KEY idx_event_status (event_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='抽签报名';

CREATE TABLE IF NOT EXISTS t_order (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no        VARCHAR(32)     NOT NULL,
  user_id         BIGINT UNSIGNED NOT NULL,
  event_id        BIGINT UNSIGNED NULL,
  order_source    VARCHAR(16)     NOT NULL COMMENT 'NORMAL/LOTTERY/FLASH/PRIORITY',
  dedup_key       VARCHAR(64)     NULL COMMENT '限量订单防重，取消/关闭后置NULL',
  status          TINYINT         NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已取消 3已退款 4已完成',
  total_amount    DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  discount_amount DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  pay_amount      DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  coupon_id       BIGINT UNSIGNED NULL COMMENT 'user_coupon_id 快照',
  coupon_name     VARCHAR(128)    NOT NULL DEFAULT '',
  delivery_type   TINYINT         NOT NULL DEFAULT 1 COMMENT '0自提 1快递',
  receiver_name   VARCHAR(32)     NOT NULL DEFAULT '',
  receiver_phone  VARCHAR(20)     NOT NULL DEFAULT '',
  receiver_region VARCHAR(128)    NOT NULL DEFAULT '',
  receiver_detail VARCHAR(255)    NOT NULL DEFAULT '',
  expire_time     DATETIME        NOT NULL,
  pay_time        DATETIME        NULL,
  cancel_time     DATETIME        NULL,
  close_reason    VARCHAR(64)     NOT NULL DEFAULT '',
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  UNIQUE KEY uk_dedup_key (dedup_key),
  KEY idx_user_create (user_id, created_at),
  KEY idx_status_expire (status, expire_time),
  KEY idx_event_id (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单';

CREATE TABLE IF NOT EXISTS t_order_item (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no      VARCHAR(32)     NOT NULL,
  product_id    BIGINT UNSIGNED NOT NULL,
  sku_id        BIGINT UNSIGNED NOT NULL,
  product_name  VARCHAR(128)    NOT NULL,
  sku_spec      VARCHAR(64)     NOT NULL DEFAULT '',
  product_image VARCHAR(255)    NOT NULL DEFAULT '',
  price         DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  quantity      INT             NOT NULL DEFAULT 1,
  total_amount  DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_sku (order_no, sku_id),
  KEY idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单明细';

CREATE TABLE IF NOT EXISTS t_payment_record (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no   VARCHAR(32)     NOT NULL,
  trade_no   VARCHAR(64)     NOT NULL,
  user_id    BIGINT UNSIGNED NOT NULL,
  amount     DECIMAL(10,2)   NOT NULL,
  pay_type   VARCHAR(16)     NOT NULL DEFAULT 'MOCK',
  status     TINYINT         NOT NULL DEFAULT 1 COMMENT '0处理中 1成功 2失败 3已退款',
  pay_time   DATETIME        NOT NULL,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_trade_no (trade_no),
  UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付流水';

CREATE TABLE IF NOT EXISTS t_redemption_code (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no     VARCHAR(32)     NOT NULL,
  user_id      BIGINT UNSIGNED NOT NULL,
  code         VARCHAR(32)     NOT NULL,
  status       TINYINT         NOT NULL DEFAULT 0 COMMENT '0未核销 1已核销 2已作废',
  redeem_time  DATETIME        NULL,
  operator_id  BIGINT UNSIGNED NULL,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  UNIQUE KEY uk_code (code),
  KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='自提核销码';

CREATE TABLE IF NOT EXISTS t_reconcile_diff (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  biz_type     VARCHAR(32)     NOT NULL COMMENT 'ORDER_PAY',
  biz_no       VARCHAR(32)     NOT NULL COMMENT '订单号',
  order_amount DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  pay_amount   DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  diff_amount  DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
  status       TINYINT         NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理',
  remark       VARCHAR(255)    NOT NULL DEFAULT '',
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_biz (biz_type, biz_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单-支付对账差异';
