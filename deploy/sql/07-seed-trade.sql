-- PopDrop 交易库演示数据
-- 说明：
--   1. 只插入数据，不改表结构；
--   2. 商品封面写 t_product.main_image，SKU 图片写 t_product_sku.image；
--   3. 图片为 AI 原创占位素材，文件位于 popdrop-trade/src/main/resources/static/images/。
USE popdrop_trade;

INSERT INTO t_brand (id, brand_name, logo_url, description, status)
VALUES
  (3001, 'POPLAB', '', '原创潮玩厂牌，主打星屿漫游系列', 1),
  (3002, 'NOVA TOY', '', '太空主题收藏玩具品牌', 1),
  (3003, 'MOMO STUDIO', '', '软萌治愈系潮玩工作室', 1),
  (3004, 'ROBO LAB', '', '机械与科幻主题模型品牌', 1)
ON DUPLICATE KEY UPDATE
  brand_name = VALUES(brand_name),
  description = VALUES(description),
  status = VALUES(status);

INSERT INTO t_product (id, brand_id, name, subtitle, category, main_image, images, description, status, created_at)
VALUES
  (2001, 3001, '奶油熊 · 黄帽兜限定款', '星屿漫游系列', '手办', '/images/product-01.jpg',
   '["/images/product-01.jpg","/images/product-02.jpg","/images/product-03.jpg"]', '奶油熊黄帽兜限定配色，收藏级手办', 1, '2026-11-25 10:00:00'),
  (2002, 3002, '宇航小鹿 · 薄荷舱', '薄荷航行系列', '手办', '/images/product-02.jpg',
   '["/images/product-02.jpg","/images/product-03.jpg","/images/product-04.jpg"]', '薄荷绿宇航服小鹿，附可拆卸头盔', 1, '2026-11-26 10:00:00'),
  (2003, 3003, '云朵精灵 · 晚安款', '云朵晚安系列', '毛绒', '/images/product-03.jpg',
   '["/images/product-03.jpg","/images/product-04.jpg","/images/product-05.jpg"]', '晚安款云朵精灵，抱枕级毛绒材质', 1, '2026-11-27 10:00:00'),
  (2004, 3004, '机械小狗 · 初代', '机械萌宠系列', '模型', '/images/product-04.jpg',
   '["/images/product-04.jpg","/images/product-05.jpg","/images/product-06.jpg"]', '初代机械小狗，关节可动', 1, '2026-11-28 10:00:00'),
  (2005, 3001, '星屿漫游 · 隐藏款', '星屿漫游系列', '手办', '/images/product-06.jpg',
   '["/images/product-06.jpg","/images/product-01.jpg","/images/product-02.jpg"]', '星屿漫游系列隐藏款，限量编号', 1, '2026-11-29 10:00:00'),
  (2006, 3003, '迷你萌粒盲盒', '迷你萌粒系列', '盲盒', '/images/product-05.jpg',
   '["/images/product-05.jpg","/images/product-06.jpg","/images/product-01.jpg"]', '迷你萌粒盲盒，随机款式', 1, '2026-11-30 10:00:00')
ON DUPLICATE KEY UPDATE
  brand_id = VALUES(brand_id),
  name = VALUES(name),
  subtitle = VALUES(subtitle),
  category = VALUES(category),
  main_image = VALUES(main_image),
  images = VALUES(images),
  description = VALUES(description),
  status = VALUES(status),
  created_at = VALUES(created_at);

INSERT INTO t_product_sku (id, product_id, sku_code, spec, price, original_price, stock, image, status)
VALUES
  (5001, 2001, 'PD2001-01', '黄帽兜 / 标准 21cm', 399.00, 499.00, 300, '/images/product-01.jpg', 1),
  (5002, 2001, 'PD2001-02', '黄帽兜 / 迷你 12cm', 359.00, 459.00, 120, '/images/product-01.jpg', 1),
  (5003, 2002, 'PD2002-01', '薄荷绿 / 标准 21cm', 459.00, 559.00, 260, '/images/product-02.jpg', 1),
  (5004, 2002, 'PD2002-02', '薄荷绿 / 迷你 12cm', 419.00, 519.00, 90, '/images/product-02.jpg', 1),
  (5005, 2003, 'PD2003-01', '晚安款 / 标准 21cm', 289.00, 359.00, 200, '/images/product-03.jpg', 1),
  (5006, 2003, 'PD2003-02', '晚安款 / 迷你 12cm', 249.00, 319.00, 80, '/images/product-03.jpg', 1),
  (5007, 2004, 'PD2004-01', '初代黄 / 标准 18cm', 529.00, 629.00, 150, '/images/product-04.jpg', 1),
  (5008, 2004, 'PD2004-02', '初代银 / 标准 18cm', 569.00, 669.00, 70, '/images/product-04.jpg', 1),
  (5009, 2005, 'PD2005-01', '隐藏款 / 标准 21cm', 699.00, 799.00, 60, '/images/product-06.jpg', 1),
  (5010, 2005, 'PD2005-02', '隐藏款 / 珍藏版', 899.00, 999.00, 20, '/images/product-06.jpg', 1),
  (5011, 2006, 'PD2006-01', '随机款 / 迷你 6cm', 59.00, 79.00, 500, '/images/product-05.jpg', 1),
  (5012, 2006, 'PD2006-02', '整盒 12 只 / 迷你 6cm', 649.00, 799.00, 40, '/images/product-05.jpg', 1)
ON DUPLICATE KEY UPDATE
  product_id = VALUES(product_id),
  sku_code = VALUES(sku_code),
  spec = VALUES(spec),
  price = VALUES(price),
  original_price = VALUES(original_price),
  stock = VALUES(stock),
  image = VALUES(image),
  status = VALUES(status);
