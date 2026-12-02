# PopDrop 接口契约 v1

> 版本：v1.0 ｜ 日期：2026-11-28 ｜ 配套文档：[PRD.md](./PRD.md) · [domain-model.md](./domain-model.md)

## 1. 通用约定

### 1.1 基础信息

| 项 | 约定 |
|---|---|
| 接入地址 | `http://{gateway-host}:10000` |
| 协议 | HTTP/1.1，生产环境由 Nginx 终止 TLS |
| 数据格式 | JSON，UTF-8 |
| 时间格式 | ISO-8601，带时区，例如 `2026-12-01T19:30:00+08:00` |
| 金额格式 | 字符串十进制，保留 2 位，例如 `"349.00"`，避免浮点精度问题 |
| C 端前缀 | `/api/**` |
| 后台前缀 | `/api/admin/**` |
| 内部接口 | `/internal/**`，不经网关暴露 |
| 请求标识 | 响应体 `requestId`，同时回写 `X-Request-Id` |

### 1.2 统一响应

```json
{
  "code": "0",
  "message": "success",
  "data": {},
  "requestId": "3f6c0f5e8b7a4d1e"
}
```

- `code = "0"` 表示业务成功。
- 业务失败仍返回 HTTP 200，由 `code` 区分；网关层鉴权失败返回 401/403，限流返回 429。
- 服务端异常返回 HTTP 5xx，同时保留统一响应结构。

### 1.3 错误码

错误码使用字符串分段：`A` 客户端、`B` 服务端、`C` 第三方依赖。

| 错误码 | 含义 | 前端处理 |
|---|---|---|
| `A0001` | 参数校验失败 | 提示 `message` |
| `A0002` | 未登录或 Token 失效 | 清理 token，跳登录 |
| `A0003` | 无权限 | 提示无权限 |
| `A0004` | 重复提交 | 提示稍后再试 |
| `A0101` | 用户不存在 | 提示 |
| `A0102` | 账号或密码错误 | 提示 |
| `A0201` | 商品不存在 | 返回列表 |
| `A0301` | 发售场次不存在 | 返回日历 |
| `A0302` | 场次未开始 | 展示倒计时 |
| `A0303` | 场次已结束 | 展示已结束 |
| `A0304` | 已售罄 | 展示售罄 |
| `A0305` | 超出限购 | 提示限购数量 |
| `A0306` | 重复报名 | 跳结果页 |
| `A0307` | 报名已截止 | 提示 |
| `A0401` | 库存不足 | 提示售罄 |
| `A0402` | 重复下单 | 跳已有订单 |
| `A0501` | 优惠券不存在 | 提示 |
| `A0502` | 优惠券不可用 | 提示原因 |
| `A0503` | 已达到领取上限 | 提示已领取 |
| `A0504` | 优惠券已使用或已锁定 | 刷新券包 |
| `A0601` | 订单不存在 | 返回订单列表 |
| `A0602` | 订单状态不允许当前操作 | 提示 |
| `A0603` | 订单已超时关闭 | 提示 |
| `A0701` | 核销码无效 | 提示 |
| `A0702` | 核销码已核销 | 展示核销时间 |
| `B0001` | 系统繁忙 | 提示稍后重试 |
| `B0101` | 数据库异常 | 提示稍后重试 |
| `B0201` | 缓存异常 | 提示稍后重试 |
| `B0301` | 消息发送失败 | 提示稍后重试 |
| `B0401` | 下游服务不可用 | 提示稍后重试 |
| `C0001` | 模拟支付异常 | 提示重新支付 |

### 1.4 鉴权

- C 端登录成功返回 `accessToken`，JWT Claims：`sub=userId`、`role=user`、`iat`、`exp`、`jti`。
- 后台登录成功返回独立 `accessToken`，Claims：`sub=adminId`、`role=admin`。
- 请求头：`Authorization: Bearer <accessToken>`。
- 网关校验签名与过期时间，剥离客户端伪造的 `X-User-Id`、`X-User-Role`，从 JWT 注入。
- 服务内保留第二道拦截器，解析 JWT 写入 `UserContext`，请求结束清理 ThreadLocal。
- `/api/admin/**` 在网关统一校验 `role=admin`，不能只靠前端隐藏菜单。
- 前端 C 端与后台 token 分开存储：`popdrop_token`、`popdrop_admin_token`。

### 1.5 分页

请求参数：

| 参数 | 类型 | 默认 | 说明 |
|---|---|---|---|
| `current` | int | 1 | 页码，从 1 开始 |
| `size` | int | 10 | 每页条数，最大 50 |

响应 `data`：

```json
{
  "records": [],
  "total": 128,
  "current": 1,
  "size": 10
}
```

### 1.6 幂等

- 写接口支持 `Idempotency-Key` 请求头，建议 UUID。
- 抢购、下单、领券、核销同时要求业务 `requestId`，服务端写 Redis `SET NX` 24 小时，并由数据库唯一索引兜底。
- 重复请求：若已有结果则返回原结果，否则返回 `A0004`。

### 1.7 网关路由

| 前缀 | 目标服务 |
|---|---|
| `/api/user/**` | popdrop-user |
| `/api/product/**`、`/api/drop/**`、`/api/lottery/**`、`/api/order/**`、`/api/redemption/**` | popdrop-trade |
| `/api/coupon/**` | popdrop-marketing |
| `/api/settlement/**` | popdrop-settlement |
| `/api/admin/**` | popdrop-admin |
| `/internal/**` | 不路由，服务间直连 |

## 2. 枚举

### 2.1 订单来源 `order_source`

API 字段名为 `orderSource`，数据库列为 `order_source`，与券模板的 `source` 区分。

| API 值 | DB 值 | 说明 |
|---|---|---|
| `NORMAL` | 0 | 商城普通购买 |
| `LOTTERY` | 1 | 抽签中签订单 |
| `FLASH` | 2 | 余量抢购 |
| `PRIORITY` | 3 | 优先购 |

### 2.2 订单状态 `status`

| DB 值 | 含义 |
|---|---|
| 0 | 待支付 |
| 1 | 已支付 |
| 2 | 已取消 |
| 3 | 已退款 |
| 4 | 已完成 |

### 2.3 发售与抽签

| 枚举 | 值 |
|---|---|
| `saleType` | `PRIORITY` 优先购、`LOTTERY` 抽签、`FLASH` 余量抢购 |
| `dropStatus` | 0 待发布、1 预约中、2 报名中、3 开售中、4 已结束、5 已取消 |
| `lotteryStatus` | 0 已报名、1 已中签、2 未中签、3 已购买、4 已放弃 |

### 2.4 优惠券

| 枚举 | 值 |
|---|---|
| `couponType` | 1 满减、2 折扣、3 免运费、4 资格券 |
| `userCouponStatus` | 0 未使用、1 锁定、2 已使用、3 已过期 |
| `couponScopeType` | 1 全场、2 品牌、3 商品/系列、4 指定场次 |

### 2.5 履约

| 枚举 | 值 |
|---|---|
| `deliveryType` | 0 到店自提、1 快递 |
| `redemptionStatus` | 0 未核销、1 已核销、2 已作废 |

## 3. C 端接口

### 3.1 用户与地址

#### POST `/api/user/register`

请求：

```json
{
  "phone": "13800000000",
  "password": "********",
  "nickname": "小满"
}
```

响应 `data`：

```json
{
  "accessToken": "eyJhbGciOi...",
  "expiresIn": 7200,
  "user": {
    "id": 10001,
    "phone": "138****0000",
    "nickname": "小满",
    "avatar": null,
    "memberLevel": 1
  }
}
```

#### POST `/api/user/login`

请求：

```json
{ "account": "13800000000", "password": "********" }
```

响应同注册。`account` 支持手机号或用户名。

#### POST `/api/user/logout`

需要登录。响应 `data = null`。

#### GET `/api/user/me`

需要登录。返回当前用户信息。

#### 地址管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/user/address` | 地址列表 |
| POST | `/api/user/address` | 新增地址 |
| PUT | `/api/user/address/{id}` | 修改地址 |
| DELETE | `/api/user/address/{id}` | 删除地址 |
| PUT | `/api/user/address/{id}/default` | 设为默认 |

新增/修改请求：

```json
{
  "receiverName": "林小满",
  "receiverPhone": "13800000000",
  "province": "广东省",
  "city": "广州市",
  "district": "天河区",
  "detail": "体育西路 88 号 1203 室",
  "defaultFlag": true
}
```

### 3.2 商品

#### GET `/api/product/page`

| 参数 | 类型 | 说明 |
|---|---|---|
| `keyword` | string | 商品名/副标题模糊匹配 |
| `brandId` | long | 品牌筛选 |
| `category` | string | 分类筛选 |
| `sort` | string | `hot` / `new` / `price_asc` / `price_desc` |
| `current` / `size` | int | 分页 |

响应记录：

```json
{
  "id": 2001,
  "brandId": 3001,
  "brandName": "POPLAB",
  "name": "奶油熊 · 黄帽兜限定款",
  "subtitle": "星屿漫游系列",
  "coverUrl": "https://cdn.example.com/product-01.jpg",
  "category": "手办",
  "minPrice": "399.00",
  "maxPrice": "599.00",
  "status": 1
}
```

#### GET `/api/product/{id}`

返回商品详情、轮播图、SKU 列表与最近一场发售摘要。

### 3.3 发售

#### GET `/api/drop/calendar?from=2026-11-28&to=2026-12-04`

响应：

```json
{
  "days": [
    {
      "date": "2026-12-01",
      "events": [
        {
          "eventId": 1001,
          "title": "奶油熊 · 黄帽兜限定发售",
          "brandName": "POPLAB",
          "saleType": "LOTTERY",
          "dropStatus": 3,
          "saleStartTime": "2026-12-01T20:00:00+08:00",
          "coverUrl": "https://cdn.example.com/product-01.jpg"
        }
      ]
    }
  ]
}
```

#### GET `/api/drop/upcoming?limit=4`

返回即将开售场次，按 `saleStartTime` 升序。

#### GET `/api/drop/{eventId}`

响应：

```json
{
  "eventId": 1001,
  "title": "奶油熊 · 黄帽兜限定发售",
  "brandId": 3001,
  "brandName": "POPLAB",
  "productId": 2001,
  "productName": "奶油熊 · 黄帽兜限定款",
  "saleType": "LOTTERY",
  "dropStatus": 3,
  "priorityStartTime": "2026-12-01T19:30:00+08:00",
  "lotteryStartTime": "2026-12-01T20:00:00+08:00",
  "lotteryEndTime": "2026-12-01T21:00:00+08:00",
  "saleStartTime": "2026-12-01T21:30:00+08:00",
  "saleEndTime": "2026-12-01T23:59:59+08:00",
  "couponSupported": false,
  "payTimeoutMinutes": 5,
  "lotteryPayTimeoutMinutes": 30,
  "participantCount": 1286,
  "skus": [
    {
      "skuId": 5001,
      "skuName": "黄帽兜 / 标准 21cm",
      "price": "399.00",
      "totalStock": 300,
      "availableStock": 68,
      "limitPerUser": 1
    }
  ]
}
```

#### POST `/api/drop/{eventId}/remind`

请求：

```json
{ "remindType": "SALE", "advanceMinutes": 10 }
```

`remindType`：`SALE` 开售提醒、`RESTOCK` 补货提醒。

#### DELETE `/api/drop/{eventId}/remind?remindType=SALE`

取消订阅。

### 3.4 抽签

#### POST `/api/lottery/{eventId}/entry`

需要登录。请求 `{ "requestId": "uuid" }`。

响应：

```json
{
  "entryNo": "L202612010001",
  "status": 0,
  "estimatedDrawTime": "2026-12-01T21:00:00+08:00"
}
```

#### GET `/api/lottery/{eventId}/result`

响应：

```json
{
  "status": 1,
  "winTime": "2026-12-01T21:00:05+08:00",
  "payDeadline": "2026-12-01T21:30:05+08:00",
  "orderNo": null
}
```

#### GET `/api/lottery/my`

分页返回当前用户报名记录。

### 3.5 抢购

#### POST `/api/drop/{eventId}/purchase`

需要登录。请求：

```json
{
  "skuId": 5001,
  "quantity": 1,
  "requestId": "8f1c2d7e-6a3b-4c1d-9e2f-0a1b2c3d4e5f"
}
```

响应（HTTP 200，异步排队）：

```json
{
  "requestId": "8f1c2d7e-6a3b-4c1d-9e2f-0a1b2c3d4e5f",
  "status": "QUEUED",
  "orderNo": null
}
```

`status`：`QUEUED` 排队中、`SUCCESS` 已创建订单、`SOLD_OUT` 售罄、`LIMITED` 超限购。

#### GET `/api/drop/purchase/result?requestId=...`

轮询排队结果，建议 500ms 一次，最多 10 秒：

```json
{
  "requestId": "8f1c...",
  "status": "SUCCESS",
  "orderNo": "PD202612010001",
  "message": "下单成功"
}
```

### 3.6 结算试算

#### POST `/api/settlement/preview`

需要登录。请求：

```json
{
  "eventId": 1001,
  "items": [
    { "skuId": 5001, "quantity": 1 }
  ],
  "userCouponId": 9001
}
```

响应：

```json
{
  "originAmount": "399.00",
  "discountAmount": "50.00",
  "payAmount": "349.00",
  "couponSupported": true,
  "items": [
    { "skuId": 5001, "unitPrice": "399.00", "quantity": 1, "itemAmount": "399.00" }
  ],
  "selectedCoupon": {
    "userCouponId": 9001,
    "name": "满 300 减 50",
    "type": 1
  },
  "availableCoupons": []
}
```

#### GET `/api/settlement/coupons?eventId=1001&skuId=5001&amount=399.00`

返回当前用户在该订单下可用的券列表。

### 3.7 订单

#### POST `/api/order`

需要登录。请求：

```json
{
  "eventId": 1001,
  "items": [
    { "skuId": 5001, "quantity": 1 },
    { "skuId": 5002, "quantity": 1 }
  ],
  "userCouponId": 9001,
  "addressId": 7001,
  "deliveryType": 0,
  "orderSource": "FLASH",
  "requestId": "0b7e6f5d-4c3a-4b2a-8f1e-9d0c1b2a3f4e"
}
```

响应：

```json
{
  "orderNo": "PD202612010001",
  "originAmount": "858.00",
  "discountAmount": "50.00",
  "payAmount": "808.00",
  "status": 0,
  "deliveryType": 0,
  "items": [
    { "skuId": 5001, "skuName": "黄帽兜 / 标准 21cm", "quantity": 1, "itemAmount": "399.00" },
    { "skuId": 5002, "skuName": "薄荷绿 / 标准 21cm", "quantity": 1, "itemAmount": "459.00" }
  ],
  "expireTime": "2026-12-01T21:45:00+08:00"
}
```

规则：

- `orderSource=LOTTERY` 必须有中签记录，且场次 `couponSupported=false` 时不可用折扣券。
- `orderSource=PRIORITY` 必须持有有效优先购资格券。
- `orderSource=FLASH` 必须处于开售窗口。
- `deliveryType=0` 到店自提，支付成功生成核销码；`deliveryType=1` 快递，不生成核销码。
- 订单主表 `t_order` + 明细 `t_order_item`，支持购物车多 SKU；`t_order_item` 的 `uk_order_sku (order_no, sku_id)` 防重复行。
- 服务端生成 `t_order.dedup_key`：抽签订单为 `L:{userId}:{eventId}`，抢购/优先购可按需使用 `F:` / `P:` 前缀；`uk_dedup_key` 唯一索引兜底。
- 取消、关闭、退款时把 `dedup_key` 置 NULL，允许用户再次下单。

#### POST `/api/order/{orderNo}/pay`

需要登录。模拟支付，无需请求体。Controller 只调用统一的 `PaymentSuccessService.handlePaid(orderNo, tradeNo, payTime)`，不直接生成核销码。

响应：

```json
{
  "orderNo": "PD202612010001",
  "payAmount": "808.00",
  "payTime": "2026-12-01T21:31:00+08:00",
  "status": 1,
  "deliveryType": 0,
  "redemptionCode": "RD8F2C7A1B9E4D"
}
```

支付成功规则：

1. 先校验订单存在、`status=0`（待支付）、`expire_time > now()`；已支付订单按幂等直接返回历史结果。
2. 以 `t_payment_record.uk_trade_no`、`uk_order_no` 保证回调幂等；重复支付返回同一核销码，不重复生成。
3. 只有 `delivery_type=0`（到店自提）生成核销码；`delivery_type=1`（快递）返回 `redemptionCode: null`，不写 `t_redemption_code`。
4. 核销码生成以 `t_redemption_code.uk_order_no`、`uk_code` 双唯一索引兜底。
5. 支付成功后发送 `popdrop-order-paid` 消息，核销券、更新订单、写支付流水。

#### POST `/api/order/{orderNo}/cancel`

未支付订单可取消，返回最新状态。

#### GET `/api/order/page?status=&current=&size=`

返回当前用户订单分页，按创建时间倒序。

#### GET `/api/order/{orderNo}`

返回订单详情：商品快照、券快照、地址快照、支付信息、核销码状态。

### 3.8 优惠券

#### GET `/api/coupon/center`

返回可领取券模板分页：

```json
{
  "records": [
    {
      "templateId": 6001,
      "name": "全场通用满减券",
      "couponType": 1,
      "thresholdAmount": "300.00",
      "discountAmount": "50.00",
      "maxDiscountAmount": null,
      "scopeType": 1,
      "validFrom": "2026-11-28T00:00:00+08:00",
      "validTo": "2026-12-31T23:59:59+08:00",
      "remainingStock": 860,
      "limitPerUser": 1,
      "received": false
    }
  ],
  "total": 6,
  "current": 1,
  "size": 10
}
```

#### POST `/api/coupon/receive`

需要登录。请求：

```json
{ "templateId": 6001, "requestId": "uuid" }
```

响应：

```json
{ "userCouponId": 9001, "status": 0 }
```

#### GET `/api/coupon/my?status=UNUSED&current=1&size=10`

`status`：`UNUSED`、`USED`、`EXPIRED`。

响应记录：

```json
{
  "userCouponId": 9001,
  "templateId": 6001,
  "name": "全场通用满减券",
  "couponType": 1,
  "thresholdAmount": "300.00",
  "discountAmount": "50.00",
  "validFrom": "2026-11-28T00:00:00+08:00",
  "validTo": "2026-12-31T23:59:59+08:00",
  "status": 0
}
```

### 3.9 核销码

#### GET `/api/redemption/{orderNo}`

需要登录，仅订单本人可查。

```json
{
  "orderNo": "PD202612010001",
  "code": "RD8F2C7A1B9E4D",
  "status": 0,
  "redeemTime": null,
  "qrContent": "popdrop://redeem?code=RD8F2C7A1B9E4D"
}
```

## 4. 运营后台接口

### 4.1 登录与看板

#### POST `/api/admin/login`

请求 `{ "account": "admin", "password": "********" }`。

响应：

```json
{
  "accessToken": "eyJhbGciOi...",
  "expiresIn": 7200,
  "admin": { "id": 1, "username": "admin", "role": "admin" }
}
```

#### GET `/api/admin/dashboard?date=2026-11-28`

响应：

```json
{
  "gmv": "1284600.00",
  "paidOrders": 3482,
  "redemptionRate": "86.40",
  "participantCount": 12860,
  "trend": [
    { "date": "2026-11-22", "gmv": "820000.00", "orders": 2210 }
  ],
  "hotEvents": [
    { "eventId": 1001, "title": "奶油熊 · 黄帽兜限定发售", "participantCount": 4286 }
  ]
}
```

### 4.2 品牌 / 商品 / SKU

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/admin/brand/page` | 品牌分页 |
| POST | `/api/admin/brand` | 新建品牌 |
| PUT | `/api/admin/brand/{id}` | 修改品牌 |
| DELETE | `/api/admin/brand/{id}` | 删除品牌 |
| GET | `/api/admin/product/page` | 商品分页 |
| POST | `/api/admin/product` | 新建商品 |
| PUT | `/api/admin/product/{id}` | 修改商品 |
| DELETE | `/api/admin/product/{id}` | 下架/删除 |
| GET | `/api/admin/product/{productId}/sku` | SKU 列表 |
| POST | `/api/admin/product/{productId}/sku` | 新建 SKU |
| PUT | `/api/admin/sku/{id}` | 修改 SKU |
| DELETE | `/api/admin/sku/{id}` | 删除 SKU |

商品创建关键字段：`brandId`、`name`、`subtitle`、`coverUrl`、`images`、`category`、`description`、`status`。

SKU 关键字段：`skuCode`、`skuName`、`specJson`、`price`、`status`。

### 4.3 发售管理

#### GET `/api/admin/drop-event/page`

参数：`keyword`、`status`、`saleType`、`date`、`current`、`size`。

#### POST `/api/admin/drop-event`

```json
{
  "brandId": 3001,
  "productId": 2001,
  "title": "奶油熊 · 黄帽兜限定发售",
  "saleType": "LOTTERY",
  "priorityStartTime": "2026-12-01T19:30:00+08:00",
  "lotteryStartTime": "2026-12-01T20:00:00+08:00",
  "lotteryEndTime": "2026-12-01T21:00:00+08:00",
  "saleStartTime": "2026-12-01T21:30:00+08:00",
  "saleEndTime": "2026-12-01T23:59:59+08:00",
  "couponSupported": false,
  "payTimeoutMinutes": 5,
  "lotteryPayTimeoutMinutes": 30,
  "ruleJson": {},
  "skus": [
    {
      "skuId": 5001,
      "totalStock": 300,
      "lotteryStock": 200,
      "saleStock": 100,
      "limitPerUser": 1,
      "price": "399.00"
    }
  ]
}
```

#### 发售操作

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/admin/drop-event/{id}` | 场次详情 |
| PUT | `/api/admin/drop-event/{id}` | 修改场次 |
| POST | `/api/admin/drop-event/{id}/publish` | 发布 |
| POST | `/api/admin/drop-event/{id}/terminate` | 终止 |
| POST | `/api/admin/drop-event/{id}/stock` | 库存追加 |

库存追加请求：

```json
{ "skuId": 5001, "quantity": 50, "stockType": "TOTAL" }
```

`stockType`：`TOTAL`、`LOTTERY`、`SALE`。

### 4.4 抽签管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/admin/lottery/entries?eventId=1001&status=&current=1&size=10` | 报名列表 |
| POST | `/api/admin/lottery/{eventId}/draw` | 手动触发摇号 |
| GET | `/api/admin/lottery/export?eventId=1001` | 导出结果 Excel |

摇号响应：

```json
{ "eventId": 1001, "drawBatchNo": "D202612012100", "status": "QUEUED" }
```

### 4.5 券模板与发券任务

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/admin/coupon-template/page` | 模板分页 |
| GET | `/api/admin/coupon-template/{id}` | 模板详情 |
| POST | `/api/admin/coupon-template` | 新建模板 |
| PUT | `/api/admin/coupon-template/{id}` | 修改模板 |
| POST | `/api/admin/coupon-template/{id}/terminate` | 终止 |
| POST | `/api/admin/coupon-template/{id}/increase` | 增量 |
| POST | `/api/admin/coupon-task` | 创建批量发券任务（multipart） |
| GET | `/api/admin/coupon-task/page` | 任务列表 |
| GET | `/api/admin/coupon-task/{id}` | 任务进度 |
| GET | `/api/admin/coupon-task/{id}/fail-export` | 导出失败明细 |

券模板关键字段：`name`、`couponType`、`thresholdAmount`、`discountAmount`、`discountRate`、`maxDiscountAmount`、`scopeType`、`scopeIds`、`validType`、`validStart`、`validEnd`、`validDays`、`totalStock`、`limitPerUser`。

批量发券任务表单字段：`taskName`、`templateId`、`file`（Excel，列：手机号/用户ID）。

### 4.6 订单 / 核销 / 日志

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/admin/order/page` | 订单分页（订单号、用户、状态、场次、时间范围） |
| GET | `/api/admin/order/{orderNo}` | 订单详情 |
| POST | `/api/admin/order/{orderNo}/refund` | 退款 |
| GET | `/api/admin/redemption/page` | 核销记录分页 |
| POST | `/api/admin/redemption/redeem` | 扫码核销 |
| GET | `/api/admin/operation-log/page` | 操作日志分页 |

核销请求：

```json
{ "code": "RD8F2C7A1B9E4D", "operator": "store-01" }
```

核销响应：

```json
{ "orderNo": "PD202612010001", "code": "RD8F2C7A1B9E4D", "status": 1, "redeemTime": "2026-12-02T10:15:00+08:00" }
```

## 5. 内部接口

内部接口仅供服务间调用，不经网关暴露：

- 网关显式拒绝外部访问 `/internal/**`，返回 403。
- 请求头携带 `X-Internal-Token`，值从环境变量 `POPDROP_INTERNAL_TOKEN` 读取。
- 内部接口不接收用户 JWT，只认内部 token。
- `popdrop-framework` 提供 `InternalAuthFilter` 统一校验；缺失或错误 token 返回 403。
- 服务间通过 Nacos 服务名直连，不经过网关。

| 方法 | 路径 | 调用方 | 说明 |
|---|---|---|---|
| GET | `/internal/user/address/{addressId}?userId=` | trade | 下单地址快照 |
| GET | `/internal/user/users/{userId}` | marketing / admin | 用户基础信息 |
| GET | `/internal/marketing/coupon-template/{templateId}` | trade / settlement | 券模板查询 |
| POST | `/internal/marketing/user-coupon/lock` | trade | 锁券 |
| POST | `/internal/marketing/user-coupon/redeem` | trade | 核销券 |
| POST | `/internal/marketing/user-coupon/release` | trade | 释放/退回券 |
| POST | `/internal/settlement/preview` | trade | 服务端试算 |
| POST | `/internal/marketing/user-coupon/available` | settlement / trade | 可用券列表 |

锁券请求：

```json
{
  "userId": 10001,
  "userCouponId": 9001,
  "orderNo": "PD202612010001",
  "originAmount": "399.00"
}
```

响应：

```json
{ "locked": true, "discountAmount": "50.00", "payAmount": "349.00" }
```

## 6. MQ 消息契约

统一包装：

```json
{
  "uuid": "2f6e5d4c-3b2a-4190-8f7e-6d5c4b3a2f10",
  "bizKey": "PD202612010001",
  "timestamp": 1796101860000,
  "payload": {}
}
```

| Topic | 生产方 | 消费方 | payload 关键字段 |
|---|---|---|---|
| `popdrop-order-create` | trade | trade | `requestId`、`userId`、`eventId`、`items`、`orderSource` |
| `popdrop-order-close` | trade | trade | `orderNo`、`userId`、`eventId`、`items`、`orderSource` |
| `popdrop-order-paid` | trade | trade / marketing | `orderNo`、`userId`、`eventId`、`items`、`deliveryType`、`userCouponId`、`payAmount`、`payTime` |
| `popdrop-lottery-draw` | admin / 定时任务 | trade | `eventId`、`drawSeed` |
| `popdrop-lottery-result` | trade | marketing | `eventId`、`userId`、`entryNo`、`result`、`payDeadline` |
| `popdrop-coupon-distribute` | admin / marketing | marketing | `taskId`、`templateId`、`userIds` |
| `popdrop-coupon-expire` | trade | trade | `userCouponId`、`userId` |
| `popdrop-remind` | trade / marketing | marketing | `userId`、`eventId`、`remindType`、`advanceMinutes` |

消费幂等：Redis `popdrop:idem:mq:{uuid}`，TTL 24 小时；事务回滚时删除幂等 key 允许重试。

## 7. 场次级配置

| 配置 | 默认 | 说明 |
|---|---|---|
| `payTimeoutMinutes` | 15 | 普通订单支付超时；抢购场次 5，演示环境 2 |
| `lotteryPayTimeoutMinutes` | 30 | 中签支付窗口；演示环境 3–5 |
| `couponSupported` | true | 抽签场次默认 false，商城/抢购默认 true |
| `limitPerUser` | 1 | 每人每场每 SKU 限购 |
| `maxCouponPerOrder` | 1 | 单笔订单最多用券数，v1 不支持叠加 |
| `lotteryAutoWaitlist` | false | v1 不自动候补 |
| `lotteryDrawDelayMinutes` | 1 | 报名截止后延迟触发摇号 |

## 8. v1 约定与后续变更

1. 抢购接口返回 HTTP 200 + `status=QUEUED`，前端轮询结果接口；不使用 202，便于前端统一处理。
2. 模拟支付统一走 `PaymentSuccessService.handlePaid`，Controller 不生成核销码；先校验 `status=0` 与 `expire_time > now()`，按 `trade_no` / `order_no` 幂等，重复支付返回同一核销码；只有 `delivery_type=0` 的自提订单生成核销码。
3. 核销码二维码内容为 `popdrop://redeem?code=...`，后台扫码后调用核销接口。
4. 订单来源 API 字段为 `orderSource`，DB 列为 `order_source`；订单使用 `t_order` + `t_order_item` 支持多 SKU；限量订单防重使用 `t_order.dedup_key`，取消/关闭后置 NULL。
5. 新增字段保持向后兼容；删除字段或修改语义时升级到 `/api/v2`。
6. 首版不做三方完整对账；trade 内部每日 02:00 比对 `t_order` 与 `t_payment_record`，差异写 `popdrop_trade.t_reconcile_diff`，唯一键 `(biz_type, biz_no)`。
