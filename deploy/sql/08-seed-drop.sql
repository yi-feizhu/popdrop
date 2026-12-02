-- PopDrop 发售场次演示数据
-- 说明：
--   1. 只插入数据，不改表结构；
--   2. 每个商品对应一个场次，每个场次配置两个 SKU；
--   3. 日期分布在 2026-12-02 ~ 2026-12-07，便于日历页直接看到效果。
USE popdrop_trade;

INSERT INTO t_drop_event
  (id, event_no, product_id, title, cover_image, sale_type, status,
   sale_start, sale_end, draw_time, order_expire_minutes, pay_deadline_minutes,
   coupon_supported, total_stock, sort)
VALUES
  (1001, 'PD20261202001', 2001, '奶油熊 · 黄帽兜限定发售', '/images/product-01.jpg',
   'LOTTERY', 2, '2026-12-02 20:00:00', '2026-12-02 22:00:00', '2026-12-02 21:00:00',
   15, 30, 0, 420, 1),
  (1002, 'PD20261203001', 2002, '宇航小鹿 · 薄荷舱优先购', '/images/product-02.jpg',
   'PRIORITY', 3, '2026-12-03 19:30:00', '2026-12-03 23:00:00', NULL,
   15, 30, 1, 350, 2),
  (1003, 'PD20261204001', 2003, '云朵精灵 · 晚安款余量抢购', '/images/product-03.jpg',
   'FLASH', 1, '2026-12-04 20:00:00', '2026-12-04 23:59:59', NULL,
   15, 30, 1, 280, 3),
  (1004, 'PD20261205001', 2004, '机械小狗 · 初代余量抢购', '/images/product-04.jpg',
   'FLASH', 3, '2026-12-05 20:00:00', '2026-12-05 23:59:59', NULL,
   15, 30, 1, 220, 4),
  (1005, 'PD20261206001', 2005, '星屿漫游 · 隐藏款抽签', '/images/product-06.jpg',
   'LOTTERY', 4, '2026-12-06 20:00:00', '2026-12-06 22:00:00', '2026-12-06 21:00:00',
   15, 30, 0, 80, 5),
  (1006, 'PD20261207001', 2006, '迷你萌粒盲盒优先购', '/images/product-05.jpg',
   'PRIORITY', 2, '2026-12-07 20:00:00', '2026-12-07 23:00:00', NULL,
   15, 30, 1, 540, 6)
ON DUPLICATE KEY UPDATE
  product_id = VALUES(product_id),
  title = VALUES(title),
  cover_image = VALUES(cover_image),
  sale_type = VALUES(sale_type),
  status = VALUES(status),
  sale_start = VALUES(sale_start),
  sale_end = VALUES(sale_end),
  draw_time = VALUES(draw_time),
  order_expire_minutes = VALUES(order_expire_minutes),
  pay_deadline_minutes = VALUES(pay_deadline_minutes),
  coupon_supported = VALUES(coupon_supported),
  total_stock = VALUES(total_stock),
  sort = VALUES(sort);

INSERT INTO t_drop_event_sku
  (event_id, sku_id, total_stock, available_stock, sold_stock, limit_per_user)
VALUES
  (1001, 5001, 300, 300, 0, 1),
  (1001, 5002, 120, 120, 0, 1),
  (1002, 5003, 260, 260, 0, 1),
  (1002, 5004, 90, 90, 0, 1),
  (1003, 5005, 200, 200, 0, 1),
  (1003, 5006, 80, 80, 0, 1),
  (1004, 5007, 150, 150, 0, 1),
  (1004, 5008, 70, 70, 0, 1),
  (1005, 5009, 60, 60, 0, 1),
  (1005, 5010, 20, 20, 0, 1),
  (1006, 5011, 500, 500, 0, 1),
  (1006, 5012, 40, 40, 0, 1)
ON DUPLICATE KEY UPDATE
  total_stock = VALUES(total_stock),
  available_stock = VALUES(available_stock),
  sold_stock = VALUES(sold_stock),
  limit_per_user = VALUES(limit_per_user);
