# 项目约束：DDD 分层 CRUD 后端

> **这个文件是什么**：给 AI 的**工程约束**（Cursor 里叫 rules，Claude Code 里是 CLAUDE.md，DSH 会自动读取项目根的 AGENTS.md）。
> 它和需求文档是两份东西，缺一不可：
>
> - **需求文档**回答「建什么」：业务规则、接口契约、验收标准
> - **本文件**回答「怎么建」：分层依赖、聚合边界、命名、禁止事项、完成定义
>
> 只给需求文档 → 结构会崩坏；只给本文件 → AI 不知道要建什么。

---

## 0. 开工前先填这张表（**必填，否则不要开始写代码**）

| 占位符 | 填写 | 说明 |
| --- | --- | --- |
| `<项目名>` | ______ | 例如 `order-hub` |
| `<根包>` | ______ | 例如 `com.example.order`，下面所有分层都在它之下 |
| `<聚合根>` | ______ | 例如 `Order`。**一个需求通常只需要一个聚合** |
| `<子实体>` | ______ | 聚合内部的实体，例如 `OrderItem`。没有就填「无」 |
| `<值对象>` | ______ | 例如 `Money`、`OrderId`。至少要有金额和 ID 类 |
| `<不变量>` | ______ | 「哪些数据必须永远同时正确」，逐条列出（见 §3.2） |

> 本文档后续用 `Order` / `OrderItem` / `Money` 举例，**它们只是示例，不是要求你的业务叫这些名字**。
> 换业务时把名字替换掉，规则本身不要动。

> **本仓库的填写结果**：见 `需求文档.md` §0 —— 项目 `minishop`、根包 `com.minishop`、
> 三个聚合 `Product` / `Cart` / `Order`、不变式 I1–I21。

---

## 1. 技术栈（不要擅自替换）

- Java 17、Spring Boot 3.2.12、Spring Cloud 2023.0.3、Spring Cloud Alibaba 2023.0.3.4
- 注册 / 配置中心：Nacos Server 3.3.0（客户端 nacos-client 2.4.3，随 SCA BOM 带入）
- 服务间调用：OpenFeign + Spring Cloud LoadBalancer
- 持久化：MySQL 8.0 + MyBatis（**注解式 SQL**）+ Flyway（**必须加 `org.flywaydb:flyway-mysql`**，否则 MySQL 8 启动报 Unsupported Database）
- 接口文档：Knife4j 4.5.0（`knife4j-openapi3-jakarta-spring-boot-starter`）
- Lombok（**只用于 `XxxData` / 配置类**）、MapStruct（请求对象 → 命令）
- 构建：Maven **多模块**。测试：JUnit 5 + AssertJ + MockMvc + ArchUnit

精确版本矩阵见 `需求文档.md` §4.3，**不要自行升降版本**。Nacos 3.3.0 默认开启客户端鉴权，
应用必须配 `spring.cloud.nacos.username` / `password`，否则注册与拉配置都会 403。

**不再使用 H2**：除纯单元测试外，持久化一律 MySQL 8.0，测试里也不要引内存库。

## 2. 分层与依赖方向（硬约束）

```
interfaces (web)  ──┐
                    ├──> application ──> domain
infrastructure ─────┘                     ▲
        └──────────── 实现 domain 的端口 ──┘
```

| 包 | 允许依赖 | 禁止出现 |
| --- | --- | --- |
| `domain.model` / `domain.repository` / `domain.exception` | 只有 JDK | Spring、MyBatis、Lombok、JPA 注解、任何 DTO |
| `application` | `domain`、自己的 `command`/`dto`/`port` | MyBatis Mapper、DO、`HttpServletRequest` |
| `infrastructure` | `domain`、`application.port` | 业务规则判断（业务 if 分支） |
| `interfaces.web` | `application`、`domain.exception` | **`domain.model`（含聚合根）**、`domain.repository`、Mapper、DO |

违反以上任一条，`LayeredArchitectureTest` 会失败——**这是有意的，请勿为了让测试通过而放宽断言**。

> 本仓库是**多模块**：每个服务模块内部各自有 `interfaces / application / domain / infrastructure`
> 四层，上面的依赖规则**逐模块生效**。模块划分与跨模块依赖见 §8.1。

## 3. 写代码前必须先确认的三件事

1. **业务规则写在哪**：任何「什么情况下不允许做什么」的判断，一律进**聚合根的方法**里，不进 Service、更不进 Controller。
2. **聚合边界是什么**：一句话能说清「哪些对象必须同时一致」。
   判据是**不变式**：哪些数据必须永远同时正确，它们就该在同一个聚合里，并在同一个事务里被修改。
   边界画完还要过一遍「太大没有」：如果一个用例要加载上千行、或改一个字段要锁住大量无关数据，就必须重新设计。
3. **这个改动碰了哪几层**：先列出要改/新增的文件清单，再动手写代码。

### 3.1 聚合边界的四条硬规则（不要绕过）

| 规则 | 正确做法（示例） | 违反的后果 |
| --- | --- | --- |
| 外部只能持有聚合根 | `Order.items()` 返回 `Collections.unmodifiableList` | 外部能直接改集合，聚合内部被偷改 |
| 只有根能改内部状态 | `OrderItem.changeQuantity()` **包级可见**，只有 `Order.changeQuantity()` 是 public | 绕过状态校验，非法状态也能改数据 |
| **聚合内部对象不得有独立仓储 / Mapper** | 只有 `OrderRepository` + `OrderMapper`；子表 Mapper 只被 `OrderRepositoryAdapter` 使用，不对外暴露 | 边界名存实亡，不变式会被绕过 |
| **一次事务只改一个聚合** | 每个用例只加载并保存一个聚合 | 跨聚合事务导致锁竞争，边界失效 |

跨聚合的一致性**不使用**分布式事务：同事务内只改一个聚合；同服务内跨聚合走领域事件 + 最终一致。

> **本次范围**：事件发布只有日志实现即可，**不建 outbox 表、不接 MQ**。outbox 只是**演进方向**。
>
> **跨服务**（不同进程、不同库）的一致性另有一套规则，见 §8.2：同步调用 + 幂等键 + 补偿，
> **同样不用** Seata / MQ / 分布式事务。

### 3.2 不变式清单（现场必须先写出来）

把「必须永远同时正确」的事实逐条列成编号清单，后面每条都要有对应测试：

| 编号 | 不变式（示例） |
| --- | --- |
| I1 | 订单总额 = 各行小计之和 |
| I2 | 数量 ∈ [1, 999] |
| I3 | 同一订单内商品不可重复 |
| I4 | 订单行数 ∈ [1, 50] |
| I5 | 已支付 / 已发货后不可修改数量 |
| I6 | 状态迁移只允许 `CREATED → PAID → SHIPPED`，不可跳级、不可回退 |

### 3.3 逐层实现顺序（**不要一次生成整个模块**）

| 批次 | 内容 | 完成标志 |
| --- | --- | --- |
| 第 1 批 | `domain`：聚合根 + 子实体 + 值对象 + 仓储接口 + 领域异常 **+ 纯单元测试** | `mvn test` 绿（不起 Spring） |
| 第 2 批 | `application`：Command / View / 端口 / 应用服务（只编排） | `mvn test` 绿 |
| 第 3 批 | `infrastructure`：DO + Mapper + 仓储适配器 + 端口实现 | `mvn test` 绿 |
| 第 4 批 | `interfaces.web`：Request / Response / Mapper / Controller / 异常处理 **+ MockMvc 测试** | `mvn test` 绿 |
| 第 5 批 | 架构断言 + 端到端验证 | 全部绿 |

每批写完**先跑测试、先读 diff，再进入下一批**。新增聚合时同理：先说明它包含什么、根是谁、与已有聚合用哪个 ID 关联，再动手写。

## 4. 命名与风格

- 聚合根：**充血模型**，行为方法用业务语言（`markPaid()` 而不是 `setStatus()`）
- 值对象：不可变 `record` 或 `final class`，**构造时校验**并抛领域异常
- 仓储接口在 `domain.repository`，实现叫 `XxxRepositoryAdapter` 放在 `infrastructure.persistence`
- 领域端口按「谁需要它」决定归属：**只在领域内部使用**的放 `domain`，
  **应用层编排需要**的放 `application.port`，实现一律在 `infrastructure`
- `@Transactional` 落在**应用服务的用例方法**上（查询用 `readOnly = true`）
- DO 叫 `XxxData`，**只出现在 `infrastructure`**
- 请求 / 响应叫 `XxxRequest` / `XxxResponse`；应用层出参叫 `XxxView`
- **校验分工**：格式校验（非空 / 长度 / 范围）在 Request 上加 `jakarta.validation` 注解；
  业务校验在领域层。**两处都不许重复实现**，接口层通过后领域层仍要独立成立
- 错误体统一为 `ErrorResponse`（timestamp / status / error / message / **businessCode** / path），
  `businessCode` 必须取自 `需求文档.md` §10 的错误码表，**不要在代码里现编字符串**
- `@Valid` 失败、请求体无法解析、路径变量类型不符**一律映射为 400**（不要掉进兜底 500）
- 下游服务不可用统一映射为 **503**，不要映射成 400 或 500
- 领域异常 → HTTP 语义：参数非法 **400**、状态不允许 **409**、聚合不存在 **404**

## 5. 每个功能的完成定义（DoD）

1. 领域规则有**纯单元测试**（不含 Spring 上下文）
2. 端到端路径有 MockMvc 测试，且覆盖**失败分支**（400 / 404 / 409 / 503 至少各一条）
3. `mvn -q test` 全绿
4. 新增或修改的分层依赖仍满足 `LayeredArchitectureTest`
5. 口头说得出：这个改动碰了哪几层、为什么这么分层

## 6. 与 AI 协作的约定

- 一次只让 AI 做一个有边界的小步（例如「只加 domain 层的数量校验」），不要一次要求「实现整个订单模块」。
- **动手前先要计划**：让 AI 输出「打算改哪几个文件、各自职责、聚合边界是什么」，确认后才让它写代码。
- 每次生成后必须：读 diff → 跑测试 → 检查分层约束 → 再进入下一步。
- 报错时把**报错原文**贴回去让它自己修，而不是自己动手改。
- 不要接受「顺手加的」东西：新增依赖、新注解、新工具类都要能说出理由。
- 如果需要变更本文件的约束，先说明原因并同步更新本文件，不要静默绕过。

## 7. 明确不做（防止顺手扩需求）

以下内容**除非需求文档明确要求，否则不要实现**：

- 分页 / 列表查询 / 搜索
- 鉴权、限流、审计日志
- 并发控制（乐观锁 / 版本号）
- 分布式事务、MQ、缓存
- 需求里没提到的实体和接口

---

## 8. 多模块工程结构与跨服务一致性

### 8.1 模块划分（Maven 多模块，一个仓库）

| 模块 | 内容 | 允许依赖 |
| --- | --- | --- |
| 根 `pom.xml` | `packaging=pom`，只做版本管理与 `dependencyManagement` | — |
| `minishop-common` | **仅纯 JDK**：`ErrorResponse`、`ErrorCode` | 无 |
| `minishop-product-service` | `com.minishop.product` 下四层，含 `Product` 聚合 | `minishop-common` |
| `minishop-order-service` | `com.minishop.order` 下四层，含 `Cart`、`Order` 聚合 | `minishop-common` |

**硬规则**：

1. `minishop-common` **只允许**被 `interfaces.web` 依赖。`domain` / `application` 依赖它会让
   「domain 只有 JDK」失效，ArchUnit 断言 A1 直接失败
2. `Money` 等值对象**在每个服务的 `domain.model` 各存一份**，不要抽到 common
3. 服务之间**不共享业务代码**（除 common 的两个错误类）。想复用时先想「是不是该独立成服务」，
   而不是顺手抽公共 jar
4. **禁止跨库 JOIN**：每个服务只连自己的库；需要对方数据走 Feign
5. 每个服务模块内部的四层依赖规则**独立判定**，不因为跨模块就放宽

### 8.2 跨服务一致性（不使用分布式事务）

适用场景：`order-service` 下单要扣 `product-service` 的库存。

| 规则 | 内容 |
| --- | --- |
| R1 | **远程写操作必须有幂等键**。每次业务动作生成唯一 `requestId`，服务端靠唯一索引 / 主键冲突去重 |
| R2 | **先远程、后本地**。远程副作用成功后，才提交本地事务；远程失败则本地什么都不改 |
| R3 | **本地失败必须补偿**。远程已成功但本地事务抛异常时，反向调用撤销副作用，且**必须换一个 `requestId` 后缀**，不能复用原键 |
| R4 | **补偿先于状态变更**。需要「撤销远程副作用 + 改本地状态」时，先撤销、后改状态——撤销是幂等的可重试，状态是终态不可重试 |
| R5 | 跨服务调用在 `application.port` 定义接口（如 `StockPort`），`infrastructure.feign` 的 `XxxAdapter` 实现它。`application` 层**不许**出现 Feign 注解或 `FeignClient` 类型 |
| R6 | 适配器把远程异常**翻译成应用层异常**（如 `StockServiceUnavailableException`），最终映射为 **503** |
| R7 | 超时显式配置；重试默认**关闭**。重试的可行性由幂等键保证，不由「重试几次」保证 |
| R8 | 补偿路径**必须有测试**：Mock 端口成功 + Mock 仓储抛异常 → 断言补偿被调用；Mock 补偿抛异常 → 断言本地状态未变更 |

> 本节是 §3.1「一次事务只改一个聚合」在跨进程场景下的延续：不用 Seata、不用 MQ、不用 outbox，
> 靠**幂等 + 补偿 + 可重试**收敛。需求文档 §7 的 I20 / I21 就是 R3 / R4 的具体化。

### 8.3 新增服务或聚合前的自检清单

1. 它的不变式能用编号写出来吗？写不出来，说明它不该是聚合
2. 它需要别的服务的数据吗？需要就在 `application.port` 建端口，**不要在 `domain` 里建**
3. 它和已有聚合的一致性靠 ID 还是靠事件？靠 ID 就只需一个事务
4. 跨服务调用有幂等键吗？没有就先设计键，再写代码
5. 这个改动会让 `minishop-common` 多一个类吗？会就先想清楚谁依赖它、会不会把 common 变成垃圾桶
