# PopDrop · 潮玩限量发售平台

> 基于 Spring Boot 3 + Spring Cloud Alibaba + Vue 3 的潮玩限量发售全栈项目。
> 核心玩法：**优先购 → 抽签 → 余量抢购**。

PopDrop 面向潮玩与收藏玩具场景：品牌方在运营后台创建限量发售活动，玩家通过优先购、抽签或余量抢购获得购买资格，领券后用券下单，最终到店核销或快递收货。

项目为个人学习实践项目，使用全新代码与提交历史，不包含任何第三方项目源码。

当前阶段：**Phase 1 工程骨架进行中（D1–D5 已完成）**，已交付中间件、建库建表、父工程、`popdrop-framework` 与 `popdrop-user`；下一步 D6 网关。

## 架构

```mermaid
flowchart LR
    C1[C 端 Vue3] --> G[popdrop-gateway :10000]
    C2[运营后台 Vue3] --> G

    G --> U[popdrop-user :10060]
    G --> T[popdrop-trade :10020]
    G --> M[popdrop-marketing :10040]
    G --> S[popdrop-settlement :10030]
    G --> A[popdrop-admin :10010]

    U --> DB[(MySQL 8<br/>单实例多 Schema)]
    T --> DB
    M --> DB
    S --> DB
    A --> DB

    U & T & M & S --> R[(Redis 7.2)]
    T & M & S --> MQ[(RocketMQ 5.2)]
    U & T & M & S & A -. 注册/发现 .-> N[Nacos 2.3]
```

## 技术栈

| 层 | 技术 |
|---|---|
| 语言 | Java 17 |
| 应用框架 | Spring Boot 3.0.7 |
| 微服务 | Spring Cloud 2022.0.3 + Spring Cloud Alibaba 2022.0.0.0 |
| 注册中心 | Nacos 2.3.x |
| 网关 | Spring Cloud Gateway 2022.0.3 |
| 持久层 | MyBatis-Plus 3.5.7（`mybatis-plus-spring-boot3-starter`） |
| 数据库 | MySQL 8.0.x（单实例、每服务一个 Schema） |
| 缓存 | Redis 7.2.x + Redisson 3.27.2 |
| 消息队列 | RocketMQ 5.2.x + rocketmq-spring-boot-starter 2.3.0 |
| 接口文档 | Knife4j 4.3.0（springdoc 2.0.4） |
| Excel | EasyExcel 4.0.1 |
| 前端 | Vue 3.5 + Vite 5 + Vue Router 4.5 + Pinia 2 + Element Plus 2.9 + Axios + ECharts 5 + Sass |
| 压测 | JMeter 5.6 |

明确不引入：分库分表 / ShardingSphere、Elasticsearch、Canal、XXL-Job、Seata。

## 服务划分

| 服务 | 端口 | Schema | 职责 |
|---|---|---|---|
| `popdrop-gateway` | 10000 | — | 路由、鉴权、限流、访问日志 |
| `popdrop-user` | 10060 | `popdrop_user` | 注册登录、JWT、用户、地址 |
| `popdrop-trade` | 10020 | `popdrop_trade` | 商品、发售、抽签、抢购、订单、支付、核销 |
| `popdrop-marketing` | 10040 | `popdrop_marketing` | 券模板、领券、批量发券、提醒、通知 |
| `popdrop-settlement` | 10030 | `popdrop_settlement` | 用券试算、优惠计算 |
| `popdrop-admin` | 10010 | `popdrop_admin` | 运营后台、操作日志 |
| `popdrop-web` | — | — | Vue3 C 端 + 运营后台 |

## 目录结构

```text
popdrop/
├── popdrop-framework/     # 公共返回、异常、缓存、幂等、MQ 发送模板
├── popdrop-gateway/       # 网关
├── popdrop-user/          # 用户服务
├── popdrop-trade/         # 交易与发售
├── popdrop-marketing/     # 营销与券
├── popdrop-settlement/    # 结算
├── popdrop-admin/         # 运营后台接口
├── popdrop-web/           # Vue3 前端
├── docs/                  # 文档、原型、截图、开发日志
├── deploy/                # docker-compose、Nginx、SQL、JMeter
└── pom.xml
```

## 原型预览

原型为静态 HTML，不进入生产代码：

- [C 端首页](docs/prototype/index.html)
- [C 端商城](docs/prototype/mall.html)
- [C 端购物车](docs/prototype/cart.html)
- [C 端个人中心](docs/prototype/profile.html)
- [C 端券包](docs/prototype/coupons.html)
- [后台登录](docs/prototype/admin-login.html)
- [后台数据概览](docs/prototype/admin-dashboard.html)
- [后台发售管理](docs/prototype/admin-drop.html)

| 首页（桌面） | 商城（桌面） | 购物车（桌面） |
|---|---|---|
| ![首页](docs/screenshots/home.png) | ![商城](docs/screenshots/mall-desktop.png) | ![购物车](docs/screenshots/cart-desktop.png) |

| 首页（移动） | 商城（移动） | 购物车（移动） |
|---|---|---|
| ![首页移动](docs/screenshots/home-mobile.png) | ![商城移动](docs/screenshots/mall-mobile.png) | ![购物车移动](docs/screenshots/cart-mobile.png) |

| 个人中心（桌面） | 个人中心（移动） |
|---|---|
| ![个人中心桌面](docs/screenshots/profile-desktop.png) | ![个人中心移动](docs/screenshots/profile-mobile.png) |

| 后台登录 | 后台数据概览 | 后台发售管理 |
|---|---|---|
| ![后台登录](docs/screenshots/admin-login.png) | ![后台数据概览](docs/screenshots/admin-dashboard.png) | ![后台发售管理](docs/screenshots/admin-drop.png) |

## 文档

| 文档 | 说明 |
|---|---|
| [PRD](docs/PRD.md) | 首发范围、角色、核心链路、业务规则与验收标准 |
| [领域模型](docs/domain-model.md) | ER 图、Schema 归属、唯一约束、状态机 |
| [接口契约](docs/api-contract.md) | C 端、后台、内部接口、错误码、MQ 消息 |
| [开发日志](docs/dev-log.md) | 每日完成项、问题与计划 |

## 快速开始

### 环境要求

| 组件 | 版本 |
|---|---|
| JDK | 17 |
| Maven | 3.9+ |
| Node.js | 18+ |
| Docker | 24+（中间件运行在独立 Linux VM） |
| MySQL | 8.0.x |
| Redis | 7.2.x |
| Nacos | 2.3.x |
| RocketMQ | 5.2.x |

### 启动步骤

1. 在 Linux VM 启动中间件：`cd deploy && cp .env.example .env && docker compose up -d`。
   - 国内网络若无法拉取 RocketMQ 镜像，可只启动 `mysql redis nacos`，RocketMQ 5.2.0 用官方二进制包运行，端口保持 `9876/10911`。
2. 初始化数据库：MySQL 首次启动会自动执行 `deploy/sql/*.sql`；手动执行时按 `01-databases.sql` → `06-admin.sql` 顺序，创建 5 个 Schema 与 23 张表。
3. 打包后端：`mvn clean package -DskipTests`。
4. 启动服务，配置通过环境变量注入（D5 已可启动 `popdrop-user`）：

```powershell
$env:MYSQL_HOST='192.168.30.50'; $env:MYSQL_PORT='3306'
$env:MYSQL_USER='root'; $env:MYSQL_PASSWORD='<数据库密码>'
$env:NACOS_ADDR='192.168.30.50:8848'; $env:NACOS_NAMESPACE='public'
$env:POPDROP_JWT_SECRET='<至少 32 字符随机串>'
$env:POPDROP_INTERNAL_TOKEN='<随机串>'
java -jar popdrop-user/target/popdrop-user-1.0.0-SNAPSHOT.jar
```

5. 后续按 gateway → user → trade → marketing → settlement → admin 顺序启动。
6. 启动前端：`cd popdrop-web && npm install && npm run dev`。
7. 访问网关 `http://{gateway-host}:10000`，前端由 Vite 代理 `/api` 到网关。

> 当前仓库处于 Phase 1，服务与 `deploy/` 按天增量提交；D5 阶段可直连 `popdrop-user:10060` 自测接口。

## 设计亮点（规划并逐步落地）

1. **抢购四层防超卖**：Redis Lua 原子限购扣减 → MQ 异步下单 → DB 条件更新库存 → 唯一索引兜底。
2. **抽签公平性**：Redis Set 报名去重 + DB 唯一索引 + 可复现随机种子 + 异步分批摇号。
3. **券模板缓存**：布隆过滤器 + 空值缓存 + 双重判定锁 + HMSET/EXPIREAT 原子回填，TTL 统一用秒。
4. **MQ 可靠性**：统一消息包装、消费幂等注解、事务顺序显式 `@Order`、失败重试与死信补偿。
5. **JWT 双拦截**：网关校验 + 服务内解析，C 端与后台 token 分离，后台接口强制 `role=admin`。
6. **数据边界**：单 MySQL 多 Schema，服务只访问自己的库，跨服务用内部 API 或冗余字段。

## Roadmap

| 阶段 | 天数 | 目标 |
|---|---|---|
| Phase 0 | D1–D3 | PRD、领域模型、C 端与后台原型、接口契约 |
| Phase 1 | D4–D8 | 中间件、建库建表、父工程、framework、user、gateway |
| Phase 2 | D9–D13 | 商品、发售、库存、日历、提醒 |
| Phase 3 | D14–D19 | 抢购、异步下单、订单、支付、关单 |
| Phase 4 | D20–D23 | 抽签报名、摇号、中签、候补 |
| Phase 5 | D24–D28 | 领券、批量发券、试算、核销、退款 |
| Phase 6 | D29–D35 | C 端前端 |
| Phase 7 | D36–D39 | 后台前端与联调 |
| Phase 8 | D40–D45 | 压测、部署、文档、Release v1.0.0 |

## 素材说明

`popdrop-web/public/assets/` 下所有图片均为 **AI 生成的原创占位素材**，不使用任何真实 IP 或第三方版权素材，图片内不含文字与 Logo。上线前请替换为真实商品图与品牌授权素材，详见 [素材说明](popdrop-web/public/assets/README.md)。

## License

[MIT](LICENSE)
