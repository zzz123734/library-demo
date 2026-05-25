# 项目设计说明（提交前必读）

## 一、为什么选「图书借阅」？

| 需求 | 借阅场景如何承载 |
|------|------------------|
| 有写操作、要一致性 | 减库存 + 写借阅记录必须同时成功或回滚 |
| 有读多写少 | 图书详情适合 Redis 缓存 |
| 有并发风险 | 热门书抢借 → 分布式锁 |
| 可异步化 | 借阅成功后的通知不必阻塞接口 → MQ |

场景足够简单，但每个技术点都能「讲清楚为什么用」。

---

## 二、架构分层

```
┌─────────────────────────────────────────────────────────┐
│  Client (Postman / curl)                                 │
└───────────────────────────┬─────────────────────────────┘
                            ▼
┌─────────────────────────────────────────────────────────┐
│  AuthInterceptor          ← 拦截器：统一鉴权             │
└───────────────────────────┬─────────────────────────────┘
                            ▼
┌─────────────────────────────────────────────────────────┐
│  BookController           ← MVC：Controller 层           │
└───────────────────────────┬─────────────────────────────┘
                            ▼
┌─────────────────────────────────────────────────────────┐
│  BookService / BorrowService  ← 依赖注入 + @Transactional │
│       ↑ LogAspect (AOP 环绕通知)                         │
└───────┬───────────────────────────────┬─────────────────┘
        ▼                               ▼
┌───────────────┐              ┌────────────────────────┐
│  MySQL        │              │  Redis + Redisson       │
│  book         │              │  缓存 / 数据结构 / 锁   │
│  borrow_record│              └────────────────────────┘
└───────────────┘                          │
        │                                  ▼
        │              ┌────────────────────────────────┐
        └──────────────│  RocketMQ: 借阅通知 Topic       │
                       │  Producer → Consumer            │
                       └────────────────────────────────┘
```

---

## 三、各知识点设计细节

### 1. Spring Boot

| 知识点 | 实现要点 | 自测方式 |
|--------|----------|----------|
| **MVC** | `controller` 只处理 HTTP；`service` 业务；`mapper` 数据访问 | 看包结构是否三层分离 |
| **依赖注入** | `@RequiredArgsConstructor` + `final` 字段注入 | 去掉构造器看启动是否失败 |
| **事务** | `BorrowService.borrow()` 上 `@Transactional` | 故意让 insert 失败，看 stock 是否回滚 |
| **AOP** | `LogAspect` 切 `service` 包 | 调接口看日志 `[AOP]` |
| **拦截器** | `AuthInterceptor` 注册在 `/api/**` | 不带 `X-User-Id` 应返回 401 |

### 2. 数据库

- **基本 SQL**：`schema.sql` 建表 + `BookMapper.decreaseStock` 更新语句
- **索引**：`idx_book_title`、`idx_user_book` — 可在 `EXPLAIN` 中观察
- **事务概念**：InnoDB + Spring 声明式事务；借阅方法内多步写操作同一事务

建议扩展练习（不必做完）：按 `user_id` 查借阅记录的慢查询优化。

### 3. Redis

| 类型 | 演示位置 | 业务含义 |
|------|----------|----------|
| String | `BookService` 缓存图书 JSON | Cache-Aside |
| Hash | `RedisDemoService` | 用户信息字段 |
| List | `RedisDemoService` | 简单操作日志 |
| Set | `RedisDemoService` | 标签去重 |
| ZSet | `RedisDemoService` | 图书热度排行 |
| 分布式锁 | `BorrowService` + Redisson | 防止并发超借 |

### 4. RocketMQ

- **核心概念**：NameServer、Broker、Topic、Producer Group、Consumer Group（见 `application.yml`）
- **生产者**：`BorrowMessageProducer.syncSend`
- **消费者**：`BorrowMessageConsumer` 实现 `RocketMQListener`

消息流：借阅成功 → 发 `BorrowMessage` → Consumer 打日志模拟发通知。

---

## 四、接口清单

| 方法 | 路径 | Header | 说明 |
|------|------|--------|------|
| GET | `/api/health` | 无 | 健康检查 |
| GET | `/api/books` | `X-User-Id` | 图书列表 |
| GET | `/api/books/{id}` | `X-User-Id` | 详情（缓存） |
| POST | `/api/borrow` | `X-User-Id` | 借阅 |
| GET | `/api/redis/demo` | 无 | Redis 五结构演示 |

---

## 五、可选加分项（不强制）

- [ ] 归还图书接口 + 库存回滚
- [ ] 单元测试：`BorrowService` mock Mapper
- [ ] Docker Compose 一键起 MySQL + Redis + RocketMQ
- [ ] Swagger / Knife4j API 文档

---

## 六、常见问题

**Q: 没有 RocketMQ 能启动吗？**  
A: 需启动 NameServer 与 Broker，否则 Producer 可能报错。本地可先注释 `BorrowMessageProducer` 调用做 MySQL+Redis 部分自测。

**Q: 分布式锁和数据库事务有什么区别？**  
A: 锁解决跨请求的并发互斥；事务保证单次请求内多条 SQL 的原子性。两者常一起用。

**Q: 为什么 MQ 在事务里发送？**  
A: 本 Demo 为简化学习。生产环境应使用「事务消息」或「事务提交后再发」避免不一致。
