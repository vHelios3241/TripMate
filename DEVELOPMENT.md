# 开发环境与运行说明

本文档说明如何在本机把 TripMate 后端跑起来，以及日常开发使用到的命令。产品与架构规范见 [CLAUDE.md](CLAUDE.md)。

## 1. 环境要求

| 组件 | 版本 |
|---|---|
| JDK | 21 |
| Maven | 3.9+（也可使用仓库自带的 `mvnw`） |
| MySQL | 8.0 |

## 2. 首次准备

1. 创建数据库并初始化表结构（字符集 utf8mb4）：

   ```sql
   CREATE DATABASE tripmate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
   ```

   然后执行建表脚本：

   ```bash
   mysql -u root -p tripmate < backend/src/main/resources/db/schema.sql
   ```

   注意：脚本显式声明 `ENGINE=InnoDB`。本机 MySQL 默认存储引擎若为 MyISAM，外键会被静默忽略。

2. 准备本地配置。复制模板并填入本机账号口令：

   ```text
   backend/src/main/resources/application-local.example.yaml
   → backend/src/main/resources/application-local.yaml
   ```

   `application-local.yaml` 已被 `.gitignore` 忽略，不会进入版本库。**不要把真实口令写进 `application.yaml`。**

3. 可选：通过环境变量覆盖配置。

   | 变量 | 作用 |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | 激活的 profile，默认 `local` |
   | `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | 数据库连接 |
   | `JWT_SECRET` | JWT 签名密钥，生产环境必须设置 |

## 3. 启动

```bash
cd backend
mvn clean compile
mvn spring-boot:run
```

验证服务已启动：

```text
GET http://localhost:8080/api/health
预期返回：TripMate backend is running!
```

## 4. 接口鉴权约定

- 公开接口：`/api/auth/**`、`/api/health`。
- 其余接口均需在请求头携带令牌：

  ```text
  Authorization: Bearer <token>
  ```

- 未携带有效令牌访问受保护接口时，返回 HTTP 401，响应体与全局响应结构一致：

  ```json
  { "code": 401, "message": "未授权", "data": null }
  ```

- 令牌由 `POST /api/auth/login` 签发，默认有效期 2 小时。

## 5. 测试

```bash
cd backend
mvn test
```

测试使用 H2 内存库（`test` profile），启动时自动执行 `db/schema.sql`，不会读写本地 `tripmate` 库，因此可以放心反复运行。

## 6. 常见问题

| 现象 | 排查方向 |
|---|---|
| 启动报数据源连接失败 | 检查 MySQL 是否启动、`application-local.yaml` 是否已创建、账号口令是否正确 |
| 注册接口返回 500 | 检查 `users` 表是否存在，确认已执行 `db/schema.sql` |
| 受保护接口始终 401 | 检查请求头格式是否为 `Bearer <token>`，以及令牌是否已过期 |
