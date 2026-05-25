# 入职预习 Demo：简易图书借阅系统

> 面向待入职同学的学习项目，覆盖 Spring Boot、MySQL、Redis、RocketMQ 入门知识点。  
> 业务不追求复杂度，但每个技术点都有**可运行的代码**与**注释说明**。

## 业务场景

用户借阅图书：扣减库存、生成借阅记录、缓存图书信息、异步发送「借阅成功」通知。

```
客户端 → 拦截器(鉴权) → Controller(MVC) → Service(事务+DI)
                              ↓
                    MySQL(库存/记录) + Redis(缓存/锁/数据结构)
                              ↓
                    RocketMQ(异步通知消费者)
```

## 知识点对照表

| 要求 | 本项目中的体现 | 关键文件 |
|------|----------------|----------|
| MVC | REST 分层：Controller / Service / Mapper | `controller/*`, `service/*` |
| 依赖注入 | `@Autowired` / 构造器注入 Service、Mapper | `BookController`, `BorrowService` |
| 事务 | `@Transactional` 借阅：减库存 + 插记录 同一事务 | `BorrowService.borrow()` |
| AOP | 环绕通知记录 Service 方法耗时与入参 | `aspect/LogAspect` |
| 拦截器 | 校验请求头 `X-User-Id`，未带则 401 | `interceptor/AuthInterceptor` |
| SQL / 索引 / 事务 | 建表脚本含索引；借阅演示 InnoDB 事务 | `sql/schema.sql` |
| Redis 概念 | 缓存、过期、数据结构示例 | `redis/RedisDemoService` |
| 分布式锁 | 借阅时对 `bookId` 加锁，防并发超借 | `BorrowService` + Redisson |
| RocketMQ | 借阅成功后发消息，消费者模拟发通知 | `mq/*` |

## 技术栈

- Java 17
- Spring Boot 3.3.x
- MyBatis-Plus + MySQL 8
- Redis + Redisson（分布式锁）
- RocketMQ 5.x（rocketmq-spring-boot-starter）

## 环境准备

1. JDK 17+
2. MySQL 8：执行 `sql/schema.sql`
3. Redis 6+
4. RocketMQ：本地 NameServer + Broker，或 Docker Compose（见下方）

### Docker 快速启动（可选）

```bash
# MySQL
docker run -d --name mysql-demo -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=library_db mysql:8

# Redis
docker run -d --name redis-demo -p 6379:6379 redis:7

# RocketMQ（docker compose 已包含 namesrv + broker）
docker compose up -d rmqnamesrv rmqbroker
```

修改 `application.yml` 中的连接信息后即可启动。

### RocketMQ Topic（首次部署执行一次）

```bash
# Windows（在 RocketMQ 的 bin 目录，或已配置 mqadmin 到 PATH）
scripts\create-topic.bat

# Docker 方式
docker exec -it rmqbroker sh mqadmin updateTopic -n 127.0.0.1:9876 -t library-borrow-topic -c DefaultCluster
```

## 启动

**默认已开启 RocketMQ**（`app.mq.enabled: true`，NameServer `127.0.0.1:9876`）：

```bash
cd onboarding-demo
mvn spring-boot:run
```

无 RocketMQ 时改用 local 配置档：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

启动成功日志应包含：`Started LibraryApplication`。Consumer 在应用启动后异步注册，若 Broker 未就绪会打 WARN 但不影响 Web 服务。

### 常见错误：connect to null failed

表示 NameServer 能连上，但 **Broker 地址为空**（未注册或 brokerIP1 配置错误）。

**Docker 部署**（推荐，已内置 brokerIP1）：
```bash
cd onboarding-demo
docker compose up -d rmqnamesrv rmqbroker
```

**手动部署 Broker** 时，在 `broker.conf` 增加：
```properties
brokerIP1=127.0.0.1
autoCreateTopicEnable=true
namesrvAddr=127.0.0.1:9876
```

然后重启 Broker，再重启 Spring Boot 应用。

## API 示例

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/books` | 图书列表 |
| GET | `/api/books/{id}` | 图书详情（走 Redis 缓存） |
| POST | `/api/borrow` | 借阅图书（需 Header: `X-User-Id: 1`），成功后发 MQ 通知 |
| GET | `/api/redis/demo` | Redis 五种数据结构演示 |
| GET | `/api/health` | 健康检查（拦截器放行） |

借阅请求体：

```json
{
  "bookId": 1
}
```

## 目录结构

```
onboarding-demo/
├── pom.xml
├── sql/schema.sql
└── src/main/java/com/example/library/
    ├── LibraryApplication.java
    ├── config/          # Web、Redis、RocketMQ 配置
    ├── controller/
    ├── service/
    ├── mapper/
    ├── entity/
    ├── dto/
    ├── aspect/          # AOP
    ├── interceptor/     # 拦截器
    ├── mq/              # 生产者 / 消费者
    ├── redis/           # Redis 数据结构演示
    └── common/          # 统一响应、异常
```

## 学习建议（按顺序）

1. 读 `sql/schema.sql`，理解表设计与索引
2. 从 `BookController` → `BorrowService` 跟一遍借阅流程
3. 看 `LogAspect`、`AuthInterceptor` 理解横切关注点
4. 调试 `RedisDemoService` 理解五种结构
5. 启动 RocketMQ 后借阅一本书，观察消费者日志

## 提交要求

入职前一周周三下班前：将本项目 push 到 GitHub 或 Gitee，并把仓库链接发给 HR/导师。
