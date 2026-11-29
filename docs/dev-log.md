# 开发日志

## 2026-11-28 · D1 需求与领域模型

### 今日完成

- 阅读《PopDrop 技术架构文档》全文，重点核对 3.3.1 版本兼容、第 4 章数据库、第 7 章核心链路、第 9 章前端与附录 A。
- 输出一页 PRD：定位、角色、首发范围、核心链路、功能清单、业务规则、非功能指标、验收标准与里程碑。
- 输出领域模型：ER 图、5 个 Schema 的表归属、唯一约束、状态机、跨服务同步/异步协作。
- 修正原设计中的订单唯一索引问题：最终采用 `t_order.dedup_key` 唯一索引，取消/关闭置 NULL，订单明细落 `t_order_item`。
- 本地初始化 Git 仓库，建立按天提交轨迹（GitHub 远程仓库按计划 D3 再建）。

### 遇到的问题

1. 本机默认 `java` 为 JDK 21，项目要求 Java 17；已定位到 `C:\Program Files\Java\jdk-17.0.1`，后续 Maven 与 IDE 统一指向该 JDK。
2. 中间件专用虚拟机尚未创建。计划单独新建一台 Linux VM，安装 Docker 后以 docker-compose 启动 MySQL、Redis、Nacos、RocketMQ。
3. 架构文档中 `t_order` 的 `uk (user_id, event_id, sku_id, source)` 与「限购大于 1」「取消后再次下单」冲突，最终改为 `t_order.dedup_key`（早期 `active_flag` 方案已废弃）。
4. 前端工程目录名存在两种说法（`popdrop-web/` 与 `frontend/`），已确认统一为 `popdrop-web/`。
5. 文档提到对账差异表 `t_reconcile_diff`，已确认放 `popdrop_trade`，首版只做订单-支付两方对账。

### 明日计划（D2）

- 产出 C 端 6 页 HTML 高保真静态原型：首页、发售日历、商品详情、发售/抽签详情、确认订单、我的券包。
- 统一白黄潮玩风设计 Token，原型只做静态展示，不进入生产代码。
- 准备 AI 生成占位素材清单（1:1 商品图、16:9 Banner、1:1 图标，图中不带文字）。

## 2026-11-28 · D2 C 端静态原型

### 今日完成

- 定义白黄潮玩风设计 Token：色板、圆角、阴影、字体、间距，落在 `docs/prototype/styles/tokens.css`。
- 完成 C 端 6 页静态高保真原型：
  - 首页、发售日历、商品详情、发售/抽签详情、确认订单、我的券包。
- 统一桌面顶部导航与移动端底部 5 Tab，商品网格桌面 4 列、平板 2 列、手机 2 列。
- 生成 15 张 AI 原创占位素材（1 张 16:9 Banner、6 张 1:1 商品图、8 张 1:1 分类图标），存放于 `popdrop-web/public/assets/`，图片不含文字与 Logo。
- 用本地静态服务器 + 浏览器逐页验证：6 页均可打开、图片无破损、导航正常。
- 验证交互：确认订单切换优惠券实时更新金额；券包 Tab 切换正常；390px 视口下底部 Tab 显示。

### 遇到的问题

1. 图片生成器会在右下角附带浅色水印，已通过裁边处理，商品主体未受影响。
2. 浏览器验证使用 960px 视口，落在大屏平板断点，商品为 2 列；桌面 4 列由 `>=1024px` 媒体查询保证。
3. 原型页面的商品图目前多页复用同一组素材，D3 后台原型完成后统一整理素材映射。

### 明日计划（D3）

- 后台 3 页静态原型：登录、数据概览、发售管理。
- 编写 `docs/api-contract.md`，覆盖 C 端与后台核心接口、统一响应、错误码、鉴权约定。
- 创建 GitHub 远程仓库说明与首次推送步骤，补齐根 README、LICENSE。

## 2026-11-28 · D3 后台原型与接口契约

### 今日完成

- 完成后台 3 页静态原型：登录、数据概览、发售管理，统一浅灰背景 + 白色侧边栏 + 黄色主按钮。
- 后台登录页支持表单提交跳转看板，发售管理页提供筛选栏、6 行场次表格、库存进度条、状态标签与分页。
- 编写 `docs/api-contract.md`：统一响应、错误码、JWT 鉴权、分页、幂等、C 端/后台/内部接口、MQ 消息与场次配置。
- 补齐根 `README.md` 与 `LICENSE`，加入架构图、技术栈、服务划分、原型截图、Roadmap 与素材声明。
- 修复 C 端首页 Hero 图片右侧接缝：调整渐变遮罩范围，过渡更自然。
- 使用 Edge headless 在 1440px 下截图验证 C 端首页 4 列商品与后台 3 页布局，并保存到 `docs/screenshots/`。

### 遇到的问题

1. 浏览器子代理截图能力受限，改用本机 Edge headless 截图复核视觉。
2. 远程 GitHub 仓库已创建，但仓库地址尚未提供，暂未配置 `origin`。
3. 中间件 Linux VM 尚未创建，D4 先交付 compose 与初始化 SQL，VM 就绪后再联调。

### 明日计划（D4）

- 编写 `deploy/docker-compose.yml`、`deploy/.env.example`、`deploy/nginx/popdrop.conf`。
- 编写 `deploy/sql/popdrop.sql`：5 个 Schema、全部表、索引与初始化数据。
- 确认 VM 固定 IP 与 SSH 方式，启动 MySQL / Redis / Nacos / RocketMQ 并验证连通。
- 配置 GitHub 远程仓库并完成首次推送。

## 2026-11-28 · D3 补充：C 端个人中心重做

### 今日完成

- 新增 `docs/prototype/profile.html` 与 `styles/profile.css`，把「我的」从券包列表改成真正的个人中心。
- 页面结构：黄色渐变头部 + 三格数字 + 两个快捷卡 + 我的订单 + 最近抽签 + 券包摘要 + 更多功能 + 退出登录。
- 桌面端左右两栏，左栏 360px 个人信息与快捷入口可 sticky；移动端单栏并按顺序堆叠。
- 保留 `coupons.html` 券包页不动，仅把券包作为个人中心的一个入口。
- 更新所有 C 端页面的顶部头像与底部「我的」Tab，统一跳转到 `profile.html`。
- 数字进入页面从 0 滚动到目标值；抽签卡、订单状态、快捷卡、功能图标支持点击占位反馈。
- 退出登录增加二次确认弹窗。
- 使用 Puppeteer + 本机 Edge 在 1440px 与 390px 下截图，验证 `scrollWidth` 与视口一致，无横向滚动。

### 遇到的问题

1. Edge headless 的 `--window-size=390` 会被 Windows 最小窗口宽度限制为约 489px，导致截图被裁切；改用 Puppeteer 设置真实 390px 视口后解决。
2. 静态原型无法做到 Vue Router 的无刷新 Tab 切换；当前用页面跳转，Phase 6 迁移到 Vue 时改为路由切换。

### 交付截图

- `docs/screenshots/profile-desktop.png`
- `docs/screenshots/profile-mobile.png`

## 2026-11-28 · D3 补充：独立商城与购物车

### 今日完成

- 新增 `mall.html`：顶部搜索、8 个分类圆形入口、桌面左侧分类栏、移动端横向胶囊、综合/销量/价格排序、16 个商品、加购「+」按钮。
- 新增 `cart.html` 与 `scripts/cart.js`：localStorage 购物车、顶部与底部角标、勾选/全选、数量步进、删除、合计、编辑模式、空购物车、去结算。
- 商品详情页新增「加入购物车」与数量步进器，「立即购买」写入 `popdrop_checkout` 后进入确认订单。
- 确认订单页读取 `popdrop_checkout`，支持多商品展示、动态商品金额、券门槛判断与实付计算。
- 统一所有页面顶部导航为：首页 → 商城 → 发售日历 → 活动 → 购物车（角标）→ 铃铛 → 头像。
- 统一移动端底部 Tab 为：首页 → 商城 → 发售日历 → 活动 → 购物车；「我的」「券包」改从头像与个人中心进入。
- 删除全部 `index.html#hot` 链接，商城入口统一指向 `mall.html`。
- 首页四个热门商品卡与商城商品卡的「+」均接入购物车。

### 遇到的问题

1. PowerShell 5 批量替换时按 GBK 读取脚本，导致导航中文乱码；改用 Python 以 UTF-8 重写导航块修复。
2. 商城移动端分类胶囊的 min-content 把页面撑到 628px；给 `.mall-layout > *` 与 `.mall-content` 加 `min-width: 0` 后恢复 390px。
3. 移动端结算条最初隐藏「已选 N 件」，与验收要求不符；已恢复显示并验证不拥挤。

### 验证结果

- 9 个页面在 1440px 与 390px 下 `scrollWidth === innerWidth`，无横向滚动。
- 顶部与底部导航顺序一致，当前页 active 正确；所有页面均引入 `cart.js`，无 `#hot` 链接。
- 商城 16 个商品、8 个分类；销量排序首个为「迷你萌粒盲盒」，筛选「迷你萌粒」剩 3 件。
- 加购后角标 3 → 4；购物车合计 ¥806 → ¥1205；去结算后确认页展示 3 件商品、合计 ¥1155。
- 全选后 3 件、合计 ¥747；清空购物车后空状态显示、结算条与角标隐藏。

### 交付截图

- `docs/screenshots/home.png`、`home-mobile.png`
- `docs/screenshots/mall-desktop.png`、`mall-mobile.png`
- `docs/screenshots/cart-desktop.png`、`cart-mobile.png`

## 2026-11-28 · D3 补充：订单/支付契约与中间件准备

### 已确认

- 订单来源字段统一为 `order_source`（API `orderSource`）：`NORMAL=0 / LOTTERY=1 / FLASH=2 / PRIORITY=3`，与券模板 `source` 区分。
- 订单模型改为 `t_order` + `t_order_item`，支持购物车多 SKU；同一订单同一 SKU 由 `uk_order_sku` 防重。
- 限量订单防重改为 `t_order.dedup_key` 唯一索引：抽签 `L:{userId}:{eventId}`，取消/关闭/退款置 NULL，不再使用 `(user_id, event_id, sku_id, source)`。
- `delivery_type`：0 到店自提、1 快递；仅自提订单支付成功生成核销码。
- 模拟支付统一走 `PaymentSuccessService.handlePaid`，Controller 不造码；先校验状态与 `expire_time`，按 `trade_no`/`order_no` 幂等，重复支付返回同一核销码。
- 内部接口统一 `/internal/**` + `X-Internal-Token`；网关拒绝外部访问；token 从环境变量读取；`popdrop-framework` 增加 `InternalAuthFilter`。
- LICENSE 使用 MIT，版权人 `yi-feizhu`。

### 已完成

- 本地仓库已关联 `origin git@github.com:yi-feizhu/popdrop.git`，`main` 已推送。
- 新增 `deploy/docker-compose.yml`：MySQL 8.0.36、Redis 7.2.5、Nacos 2.3.2、RocketMQ 5.2.0。
- 新增 `deploy/.env.example`、`deploy/rocketmq/broker.conf.template`、`deploy/sql/01-databases.sql`（5 个 Schema）。
- 更新 `docs/api-contract.md`、`docs/domain-model.md`、`docs/PRD.md` 的订单/支付/内部接口约定。
- 已创建 `D:\VMs\popdrop-middleware`（4C / 8G / 40G），用自动安装 ISO 完成 Ubuntu 22.04.5 安装，用户 `popdrop`，已注入 SSH 公钥。
- VM 当前已关机，网络模式为 NAT，等待 VMware NAT Service 启动后继续。

### 遇到的问题

- 桥接 WLAN 无法获取 DHCP，`enp0s18` 无链路；已切换 VM 网络为 NAT。
- Windows 10 Home、当前 shell 非管理员；`VMware NAT Service` 处于 Stopped，启动需要管理员权限，UAC 被取消。

### 下一步

- 以管理员身份启动 `VMware NAT Service`，启动 VM 并确认 DHCP 或配置固定 IP。
- 安装 Docker 与 compose，启动 MySQL、Redis、Nacos、RocketMQ 并验证连通。
- 补齐 5 个 Schema 的完整表结构与索引。

## 2026-11-28 · D4 中间件部署与建表

### 今日完成

- 修复 VMware 虚拟网络：禁用 VMnet1/VMnet8 上的雷神 NDIS 过滤器，`VMnet8` 恢复 `192.168.30.1`，`VMware NAT Service` 设为自动启动。
- VM 通过 NAT 联网，配置为固定内网地址并启用 SSH 密钥登录；账号密码保存在本地凭据文件，未入库。
- VM 安装 Docker 29.10.1 + Compose v5.8.1，配置国内镜像加速。
- MySQL 8.0.36、Redis 7.2.5、Nacos 2.3.2 以 Docker 启动，三个容器均为 healthy。
- RocketMQ 5.2.0 因 Docker Hub 不可达、镜像站缺少最后一个大层，改用官方二进制包 + systemd 运行，NameServer 9876、Broker 10911 正常注册为 `V5_2_0`。
- 补齐 `deploy/sql/02-user.sql` 至 `06-admin.sql`：用户 2 表、交易 11 表、营销 7 表、结算 1 表、后台 2 表，共 23 张表。
- 验证结果：MySQL 5 个 Schema 建表成功；Redis `PONG`；Nacos readiness `OK`；RocketMQ `clusterList` 显示 `DefaultCluster / broker-a / V5_2_0`；Windows 到 3306/6379/8848/9876/10911 端口全部连通。

### 遇到的问题

1. 重启 Windows 后 `VMware NAT Service` 又变成 Stopped，已将其启动类型改为 Automatic。
2. Docker Hub 在 VM 内被拒绝连接，三个国内镜像站中仅前两个可用；RocketMQ 镜像最后的大层始终拉不下来，改为二进制部署。
3. RocketMQ 默认 JVM 参数为 4G/8G，已下调为 NameServer 1G、Broker 2G，适配 8G 内存的 VM。

### 下一步（D5）

- 创建父 POM 与 `popdrop-framework` 基础模块。
- 搭建 `popdrop-user` 服务：注册、登录、JWT、双拦截器，注册到 Nacos。
- 搭建 `popdrop-gateway`：路由到 user，验证网关连通。

### 环境备忘

| 项 | 值 |
|---|---|
| JDK | `C:\Program Files\Java\jdk-17.0.1`（17.0.1） |
| Maven | 3.9.14 |
| Node / npm | v25.9.0 / 11.12.1 |
| Git | 2.54.0，全局身份已配置 |
| 前端构建 | Vite 5（Node 18+） |
| 中间件 | Ubuntu 22.04.5 VM + Docker：MySQL 8.0.36、Redis 7.2.5、Nacos 2.3.2、RocketMQ 5.2.0 |

## 2026-11-29 · D5 父工程、framework 与用户服务

### 今日完成

- 新建父 POM：`spring-boot-starter-parent` 3.0.7 为父，导入 Spring Cloud 2022.0.3 与 Spring Cloud Alibaba 2022.0.0.0 BOM，统一 MyBatis-Plus 3.5.7、Knife4j 4.3.0、jjwt 0.11.5。
- 新建 `popdrop-framework`：统一响应 `Result`/`ResultCode`（`code` 为字符串，成功 `"0"`）、`RequestContext`、`BizException`、`GlobalExceptionHandler`、`RequestIdFilter`、`InternalAuthFilter`、`JwtProperties`/`JwtUtil`/`LoginUser`/`UserContext`、`UserAuthInterceptor`/`AdminAuthInterceptor`。
- 新建 `popdrop-user`：注册、登录、`/users/me`，MyBatis-Plus 分页，BCrypt 密码，Nacos 注册，Knife4j 文档。
- 端口对齐架构文档：user 固定 `10060`，网关 `10000`，后续服务按 `10010/10020/10030/10040` 分配。
- 配置全部走环境变量：`MYSQL_*`、`NACOS_ADDR`、`POPDROP_JWT_SECRET`、`POPDROP_INTERNAL_TOKEN`，仓库只保留 `application-example.yaml`。

### 验证结果

- `mvn -q -DskipTests package` 通过，服务启动成功。
- `/actuator/health` 返回 UP；Nacos 实例 `192.168.30.1:10060` healthy，服务列表含 `popdrop-user`。
- 注册 `demo` 成功；登录返回 JWT，`expiresIn=7200`；`/users/me` 带 token 返回用户信息。
- 无 token 访问 `/users/me` → HTTP 401 `A0002`；非法 token 同样 401。
- malformed JSON 请求体 → `A0001`「请求体格式错误」；重复注册 → `A0103`；错误密码 → `A0102`；参数校验失败 → `A0001`。
- 中文昵称入库后用 `HEX(nickname)` 校验为正确 UTF-8，终端乱码仅影响 PowerShell 5 显示。

### 遇到的问题

1. framework 捕获 `DuplicateKeyException` 需要 `spring-tx`，已在 framework POM 补依赖。
2. `spring-boot-maven-plugin` 版本曾被解析成 `1.0.0-SNAPSHOT`，改为根 POM 的 `${spring-boot.version}` 后解决。
3. PowerShell 5 下 `Invoke-RestMethod` 把 UTF-8 当 Latin-1 显示，导致中文昵称乱码，已用数据库 HEX 验证数据正确。
4. 非法 JSON 原本落到通用异常返回 `B0001`，补 `HttpMessageNotReadableException` 处理器后返回 `A0001`。
5. 首次实现 user 端口误用默认 `8081`，已按架构文档改为 `10060` 并重新验证 Nacos 注册。

### 明日计划（D6）

- 新建 `popdrop-gateway`，路由 `/api/user/**` 到 `popdrop-user`，走 Nacos 服务发现。
- 网关统一鉴权、透传 `X-Request-Id`、剥离伪造的 `X-User-Id`。
- 验证经网关完成注册、登录、`/users/me` 的完整闭环。
