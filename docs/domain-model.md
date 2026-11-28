# PopDrop 领域模型与数据边界

> 版本：v0.1 ｜ 日期：2026-11-28 ｜ 配套文档：[PRD.md](./PRD.md)

## 1. 领域模型图

```mermaid
erDiagram
    BRAND ||--o{ PRODUCT : "拥有"
    PRODUCT ||--o{ PRODUCT_SKU : "包含"
    PRODUCT ||--o{ DROP_EVENT : "发起"
    DROP_EVENT ||--o{ DROP_EVENT_SKU : "配置库存"
    PRODUCT_SKU ||--o{ DROP_EVENT_SKU : "映射"
    DROP_EVENT ||--o{ LOTTERY_ENTRY : "接收报名"
    USER ||--o{ LOTTERY_ENTRY : "报名"
    USER ||--o{ ORDER : "下单"
    DROP_EVENT ||--o{ ORDER : "产生"
    ORDER ||--o{ ORDER_ITEM : "包含"
    ORDER ||--|| PAYMENT_RECORD : "对应支付"
    ORDER ||--o| REDEMPTION_CODE : "生成核销码"
    USER ||--o{ USER_ADDRESS : "维护"
    USER ||--o{ USER_COUPON : "持有"
    COUPON_TEMPLATE ||--o{ USER_COUPON : "发放"
    USER_COUPON ||--o{ COUPON_SETTLEMENT : "参与结算"
    ORDER ||--o{ COUPON_SETTLEMENT : "产生抵扣"
    USER ||--o{ COUPON_TEMPLATE_REMIND : "订阅"
    DROP_EVENT ||--o{ COUPON_TEMPLATE_REMIND : "关联"
    COUPON_TEMPLATE ||--o{ COUPON_TASK : "批量发放"
    ADMIN_USER ||--o{ OPERATION_LOG : "操作"
```

## 2. Schema 归属

单 MySQL 实例、5 个 Schema；服务只读写自己的库，禁止跨库 JOIN。

| Schema | 归属服务 | 表 |
|---|---|---|
| `popdrop_user` | popdrop-user | `t_user`、`t_user_address` |
| `popdrop_trade` | popdrop-trade | `t_brand`、`t_product`、`t_product_sku`、`t_drop_event`、`t_drop_event_sku`、`t_lottery_entry`、`t_order`、`t_order_item`、`t_payment_record`、`t_redemption_code` |
| `popdrop_marketing` | popdrop-marketing | `t_coupon_template`、`t_user_coupon`、`t_coupon_task`、`t_coupon_task_fail`、`t_coupon_template_log`、`t_coupon_template_remind`、`t_user_coupon_log` |
| `popdrop_settlement` | popdrop-settlement | `t_coupon_settlement` |
| `popdrop_admin` | popdrop-admin | `t_admin_user`、`t_operation_log` |

跨 Schema 展示一律用字段冗余：订单快照券名称/优惠金额/收货地址，列表页不回查其他服务。

## 3. 核心表与唯一约束

| 表 | 关键约束 | 说明 |
|---|---|---|
| `t_user` | `uk_phone` | 手机号唯一，支持用户名或手机号登录 |
| `t_user_address` | `idx_user_id` | 默认地址由业务保证唯一 |
| `t_brand` | `uk_brand_name` | 品牌名唯一 |
| `t_product` | `idx_brand_id`、`idx_status_create` | 商品列表按状态与时间筛选 |
| `t_product_sku` | `uk_sku_code` | SKU 编码唯一 |
| `t_drop_event` | `idx_status_sale_start`、`idx_product_id` | 支撑发售日历 |
| `t_drop_event_sku` | `uk_event_sku` | 场次 × SKU 唯一 |
| `t_lottery_entry` | `uk_event_user`、`idx_event_status` | 防重复报名，支撑开奖扫描 |
| `t_order` | `pk_order_no`、`uk_dedup_key`、`idx_user_create`、`idx_status_expire` | 订单主表，`dedup_key` 防重复下单，支撑我的订单与关单扫描 |
| `t_order_item` | `uk_order_sku`、`idx_order_no` | 订单明细，支持购物车多 SKU，一单多行 |
| `t_payment_record` | `uk_trade_no`、`uk_order_no` | 支付回调幂等 |
| `t_redemption_code` | `uk_order_no`、`uk_code` | 一单一码，防重复核销 |
| `t_coupon_template` | `uk_template_code`、`idx_status_time` | 券模板 |
| `t_user_coupon` | `uk_user_template_receive_count`、`idx_user_status_expire` | 允许同一模板多次领取，次数递增 |
| `t_coupon_task` | `idx_status_create` | 批量发券任务 |
| `t_coupon_task_fail` | `idx_task_id` | 失败明细 |
| `t_coupon_template_remind` | `uk_user_event` | 一人一场一条提醒 |
| `t_coupon_settlement` | `uk_order_no`、`idx_user_coupon_id` | 一单一结 |
| `t_admin_user` | `uk_username` | 运营账号 |
| `t_operation_log` | `idx_admin_create`、`idx_biz_id` | 操作日志 |

### 3.1 订单防重与多 SKU 明细

订单来源字段统一命名为 `order_source`，与券模板的 `source` 区分；取值 `NORMAL`、`LOTTERY`、`FLASH`、`PRIORITY`。

`t_order` 不再直接保存 `sku_id`，商品明细落 `t_order_item`，支持购物车一次提交多个 SKU。

限量订单防重使用 `t_order.dedup_key` 唯一索引，不再使用 `(user_id, event_id, sku_id, source)`：

```sql
order_source varchar(16) NOT NULL,
dedup_key varchar(64) NULL,
UNIQUE KEY uk_dedup_key (dedup_key)
```

- 抽签订单：`dedup_key = L:{userId}:{eventId}`。
- 抢购 / 优先购可按需使用 `F:{userId}:{eventId}`、`P:{userId}:{eventId}`。
- 取消、关闭、退款时把 `dedup_key` 置 NULL；MySQL 唯一索引允许多个 NULL，用户可以再次下单。
- 同一订单的多个 SKU 落 `t_order_item`，`uk_order_sku (order_no, sku_id)` 防同一 SKU 重复行。
- 限购数量通过 `t_order_item.quantity` 表达，不靠多笔订单。

### 3.2 订单地址快照

`t_order` 增加 `delivery_type`、`receiver_name`、`receiver_phone`、`receiver_region`、`receiver_detail`。下单时从 user 服务取地址并快照，后续订单列表不跨库查询。

`delivery_type`：`0` 到店自提、`1` 快递。只有 `delivery_type=0` 的自提订单在支付成功后生成核销码；快递订单不生成核销码。

### 3.3 支付成功与核销码

支付成功统一走 `PaymentSuccessService.handlePaid(orderNo, tradeNo, payTime)`，Controller 只调用服务，不直接造核销码。

处理顺序：

1. 校验订单存在、状态为待支付、`expire_time > now()`；已支付直接按幂等返回。
2. 以 `t_payment_record.uk_trade_no`、`uk_order_no` 保证支付回调幂等；重复支付返回同一支付结果与同一核销码。
3. 更新订单状态为已支付，发送 `popdrop-order-paid` 消息，核销券。
4. 仅自提订单生成核销码，`t_redemption_code.uk_order_no` 与 `uk_code` 双重兜底；快递订单核销码为 NULL。
5. 订单取消/关闭时释放 `dedup_key`、回滚库存、释放券。

## 4. 状态机

### 4.1 发售场次 `t_drop_event.status`

| 值 | 状态 | 允许流转 |
|---|---|---|
| 0 | 待发布 | → 1 预约中、→ 5 已取消 |
| 1 | 预约中 | → 2 报名中、→ 3 开售中、→ 5 已取消 |
| 2 | 报名中 | → 3 开售中、→ 5 已取消 |
| 3 | 开售中 | → 4 已结束 |
| 4 | 已结束 | 终态 |
| 5 | 已取消 | 终态 |

### 4.2 抽签报名 `t_lottery_entry.status`

| 值 | 状态 | 说明 |
|---|---|---|
| 0 | 已报名 | 等待摇号 |
| 1 | 已中签 | 写入 `win_time`、`pay_deadline` |
| 2 | 未中签 | 可进入候补队列 |
| 3 | 已购买 | 中签后支付成功 |
| 4 | 已放弃 | 支付超时，名额释放给候补 |

### 4.3 订单 `t_order.status`

| 值 | 状态 | 允许流转 |
|---|---|---|
| 0 | 待支付 | → 1 已支付、→ 2 已取消 |
| 1 | 已支付 | → 4 已完成、→ 3 已退款 |
| 2 | 已取消 | 终态 |
| 3 | 已退款 | 终态 |
| 4 | 已完成 | 终态 |

### 4.4 用户券 `t_user_coupon.status`

| 值 | 状态 | 说明 |
|---|---|---|
| 0 | 未使用 | 可用 |
| 1 | 锁定 | 下单占用，未支付 |
| 2 | 已使用 | 支付成功核销 |
| 3 | 已过期 | 定时任务或查询时判定 |

取消/超时把 1 → 0；退款按规则把 2 → 0 或保持已使用。

### 4.5 核销码 `t_redemption_code.status`

| 值 | 状态 | 说明 |
|---|---|---|
| 0 | 未核销 | 可核销 |
| 1 | 已核销 | 条件更新 `status=0` 成功才生效 |
| 2 | 已作废 | 退款或订单取消后作废 |

### 4.6 券模板与发券任务

| 表 | 状态 |
|---|---|
| `t_coupon_template.status` | 0 草稿、1 进行中、2 已结束、3 已终止 |
| `t_coupon_task.status` | 0 待执行、1 执行中、2 已完成、3 部分失败、4 已终止 |

## 5. 跨服务协作与一致性

### 5.1 同步调用

| 调用方 | 被调方 | 用途 |
|---|---|---|
| trade | user | 下单时查询收货地址并快照 |
| trade | marketing | 查询券模板、锁定券、核销券、释放券 |
| trade | settlement | 用券试算 |
| admin | trade / marketing / user | 后台管理与查询 |

同步调用只用于强交互路径；失败重试两次后降级并记录补偿任务，不引入 Seata。

### 5.2 异步消息

| Topic | 生产方 | 消费方 | 用途 |
|---|---|---|---|
| `popdrop-order-create` | trade | trade | 抢购异步下单 |
| `popdrop-order-close` | trade | trade | 延时关单与库存回流 |
| `popdrop-order-paid` | trade | trade / marketing | 履约、核销券、通知 |
| `popdrop-lottery-draw` | admin / 定时任务 | trade | 触发摇号 |
| `popdrop-lottery-result` | trade | marketing | 中签/未中签通知 |
| `popdrop-coupon-distribute` | admin / marketing | marketing | 批量发券 |
| `popdrop-coupon-expire` | trade | trade | 券到期与释放 |
| `popdrop-remind` | trade / marketing | marketing | 开售/补货提醒 |

消息统一包装 `uuid`、`bizKey`、`timestamp`、`payload`；消费端幂等键写 Redis，事务回滚时删除幂等键允许重试。

### 5.3 本地消息表与补偿

- 需要跨服务保证的写操作（支付成功核销券、退款退券、发券）先写本地消息表，再由定时任务扫描未确认消息重投。
- 每日 `@Scheduled` 对账：订单实付、支付流水、券结算金额三方比对，差异落对账表并告警。

## 6. 关键设计决策

1. **服务数量固定 6 个**：抽签、订单都放在 trade，避免为低频能力拆服务。
2. **单 MySQL 多 Schema**：数据所有权隔离优先于物理实例隔离，先保证不串库。
3. **不做分库分表、ES、Canal、XXL-Job**：商品检索用 MySQL 复合索引；定时任务用 `@Scheduled` 与 RocketMQ 定时消息。
4. **抢购不用分布式锁做扣减**：Redis Lua 原子扣减 + 数据库条件更新 + 唯一索引 + 售罄标记四层兜底。
5. **券状态显式锁定**：下单锁券、支付核销、取消释放，所有变更带状态条件，重复消息不重复处理。
6. **订单快照**：券信息、优惠金额、地址在下单时快照，避免跨服务回查与历史数据漂移。
7. **缓存与数据库最终一致**：先更新库再删缓存；券模板用 Hash + Lua 合并 HMSET/EXPIREAT 回填，TTL 单位统一用秒。

## 7. 已确认项

1. 对账差异表放 `popdrop_trade`，首版只做订单-支付两方对账，完整三方对账放 v1.1。
2. 前端工程目录统一为 `popdrop-web/`。
3. 抽签中签订单默认不可用折扣券，由场次 `coupon_supported` 控制。
4. 取消/超时后允许再次下单，`t_order.dedup_key` 置 NULL。
5. 订单来源字段为 `order_source`，订单使用 `t_order` + `t_order_item` 支持多 SKU。
