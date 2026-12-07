# TripMate 项目协作规范

## 1. 项目概述

**项目名称：** TripMate

**项目定位：** AI 智能旅行规划与足迹记录助手。

**产品形态：** 前后端分离的 Web 应用。

**目标用户：** 普通游客，第一阶段主要面向中国大陆用户。

### 核心功能

1. **AI 旅行规划**：通过自然语言交互收集用户需求，生成单城市多日旅行计划，支持用户修改和确认。
2. **旅行足迹地图**：记录用户到访的城市和省份，支持省份点亮及地图展示。
3. **旅行记忆相册**：记录旅行中的照片和文字，逐步完善旅行记忆。

### 产品边界

- 第一阶段只支持中国大陆的单城市深度游。
- AI 负责需求理解、规划建议和行程调整。
- Java 后端负责业务规则、数据校验、预算计算和数据持久化。
- 用户确认前，AI 生成的行程仅作为草稿，不直接覆盖正式计划。
- 不引入不必要的微服务和复杂 Multi-Agent 架构。

## 2. 技术栈

| 类别 | 技术 |
|---|---|
| 后端语言 | Java 21 |
| 后端框架 | Spring Boot 4.2.0 |
| AI 框架 | Spring AI |
| 大语言模型 | DeepSeek API |
| ORM | MyBatis-Plus 3.5.18.1（已接入，唯一 ORM） |
| 数据库 | MySQL 8.0.12 |
| 缓存 | Redis（按需接入） |
| 前端框架 | Vue 3 + TypeScript + Vite |
| UI 组件库 | Element Plus |
| AI 工具协议 | MCP |
| 地图服务 | 高德地图（计划接入） |
| 天气服务 | 和风天气（计划接入） |
| 构建工具 | Maven |
| 部署 | Docker（计划接入） |

**注意：** 表中标注为计划接入的技术尚未完成集成。修改代码前，应先检查项目实际依赖和配置，不得假定这些组件已经可用。

## 3. 项目目录结构与模块职责

### 3.1 整体目录结构

```text
TripMate/
├── CLAUDE.md
├── backend/                      # 已存在 — Spring Boot 后端工程
│       ├── pom.xml
│       └── src/
│           ├── main/
│           │   ├── java/com/tripmate/
│           │   └── resources/
│           └── test/
├── docs/                         # 规划中 — 项目文档
└── frontend/                     # 规划中 — Vue 3 前端工程
```

以上为整体规划。新增目录和文件前，应先检查实际工程结构，不要为了匹配示例而擅自移动已有文件。

### 3.2 后端业务模块（目标规划）

后端采用模块化单体架构，各模块位于 `com.tripmate` 包下。以下为目标模块划分，并非全部已实现。

| 模块 | 核心职责 |
|---|---|
| common | 公共配置、统一响应、异常处理、通用工具类 |
| user | 用户注册、登录、身份认证和权限管理 |
| planning | 规划会话、需求管理、草稿管理、版本管理、行程校验和正式保存 |
| ai | Agent 编排、Prompt 管理、需求分析、景点推荐、行程生成与修改 |
| mcp | MCP Client 连接管理、工具发现、工具注册和工具筛选 |
| map | 地图服务适配、地理编码、景点数据和路线查询 |
| footprint | 城市打卡、省份点亮和旅行足迹记录 |

### 3.3 关键组件职责（目标规划）

以下为计划中的核心组件，均尚未实现。

**PlanningService**
- 管理旅行规划的业务流程。
- 创建和维护 PlanningSession。
- 接收 AI 生成的行程草稿。
- 调用行程校验逻辑。
- 管理用户确认和正式保存流程。

**TravelAgentService**
- 负责 AI 任务协调。
- 调用需求分析、景点推荐和行程生成等组件。
- 根据用户意图组织工具调用。
- 将 AI 生成结果交给业务层处理。

**McpClientManager**
- 管理 MCP Client 与 MCP Server 的连接。
- 负责连接配置和生命周期管理。

**McpToolRegistry**
- 管理可用 MCP 工具及其元数据。
- 支持工具发现和注册。

**ItineraryValidator**
- 使用确定性业务规则校验行程。
- 检查景点数量、日期安排、预算等约束。
- 不依赖大语言模型判断业务规则是否通过。

### 3.4 模块协作原则

1. 各模块应保持职责清晰，避免跨模块直接操作对方的数据访问层。
2. 模块之间优先通过 Service 接口协作。
3. Controller 负责接收请求和返回响应，不承载复杂业务逻辑。
4. AI 模块不直接操作数据库，不绕过业务层修改正式计划。
5. MCP 负责外部工具接入，不承担核心业务决策。
6. 数据库事务由业务 Service 层根据实际业务边界管理。
7. 不为了形式上的分层而创建没有实际职责的类或接口。

### 3.5 代码组织约定

- Controller：HTTP 接口层。
- Service：业务逻辑层。
- Mapper：数据库访问层。
- Entity：数据库实体。
- DTO：接口请求和响应对象。
- Config：配置类。
- Exception：异常定义及处理。
- 不要求每个模块都机械地创建以上全部目录，应根据实际需求组织代码。

## 4. 编码规范

### 4.1 基本原则

1. 遵循单一职责原则，保持代码结构清晰。
2. 优先采用简单、可维护的实现，避免过度设计。
3. 不重复造轮子，优先使用项目已有的技术和组件。
4. 不引入与当前任务无关的依赖。
5. 不擅自升级或降级项目技术版本。
6. 新增功能时，应考虑异常处理、参数校验和边界情况。

### 4.2 Java 编码规范

- 使用 Java 21 语法和特性。
- 类名使用 UpperCamelCase。
- 方法名、变量名使用 lowerCamelCase。
- 常量使用全大写下划线命名。
- Controller 不承载复杂业务逻辑。
- Service 负责业务处理和事务管理。
- Mapper 负责数据库访问。
- 合理使用 DTO，避免直接将数据库 Entity 暴露给前端。
- 不在代码中硬编码 API Key、数据库密码等敏感信息。
- 不随意捕获并忽略异常。
- 避免使用无意义的空 catch 块。

### 4.3 数据库规范

- 数据库使用 MySQL 8.0.12。
- 表名、字段名统一使用 snake_case。
- 新增表和字段时，先检查现有 ER 图和数据字典。
- 合理设计主键、外键、唯一约束和索引。
- 修改数据库结构时，必须提供对应 SQL 或迁移脚本。
- 不擅自删除、清空或修改已有业务数据。
- 涉及多表写入时，明确事务边界。
- 不将外部 API 调用放在数据库事务中。

### 4.4 接口与异常处理

- 接口路径统一使用 /api 前缀。
- 请求参数应进行必要的校验。
- 接口响应格式应保持统一。
- 使用明确的业务异常表达可预期的业务错误。
- 不向客户端返回数据库密码、API Key、堆栈信息等内部敏感信息。

## 5. AI 编程协作规则

### 5.1 修改前

对于涉及多个文件、业务流程或架构调整的任务：

1. 先阅读相关代码和现有文档。
2. 分析当前实现与需求之间的差异。
3. 说明拟修改的文件、修改原因和实现方案。
4. 识别潜在影响及兼容性问题。
5. 等待用户确认后再实施。

对于简单、明确且影响范围较小的任务，可以直接实施，但必须遵循现有架构和规范。

### 5.2 修改过程中

- 只修改完成当前任务所必需的文件。
- 不擅自重构无关代码。
- 不擅自修改公共接口、数据库结构和技术版本。
- 不删除已有功能、配置或测试。
- 不使用虚构的 API、依赖或方法。
- 不确定技术方案时，先查阅官方文档或项目现有实现。
- 发现需求与现有架构冲突时，先说明问题，不要自行改变架构。

### 5.3 修改完成后

必须说明：

1. 修改了哪些文件。
2. 每项修改的目的。
3. 核心实现逻辑。
4. 执行了哪些测试。
5. 测试结果及是否有尚未解决的问题。

不得声称执行过实际未运行的测试。

### 5.4 每轮交付格式

每轮完成后按以下固定结构回复，不得缺项：

1. **问题**：这一轮暴露或需要解决的具体问题。
2. **推荐方案**：默认给出 2 个方案、标注推荐项及理由，由用户拍板。
3. **我们的操作**：改了哪些文件、各自做了什么，便于用户逐项核对。
4. **设计说明**：采纳方案的优点，以及放弃其他方案的原因，可直接用于面试表述。
5. **边界讨论**：涉及的边界条件、失败路径、并发与数据一致性问题。
6. **三问自检**：给出三个自测问题并附参考答案，供用户闭卷自测。

### 5.5 测试要求

- 新增业务逻辑时，考虑对应的单元测试。
- 修改已有功能时，检查是否影响相关测试。
- 后端修改至少执行必要的 Maven 编译或测试。
- 不得为了让测试通过而删除或弱化原有测试。
- 外部服务不可用时，应明确说明测试限制，不得伪造成功结果。

## 6. Git 协作规范

- 使用 Git 管理项目版本。
- 每次提交应围绕一个清晰的功能或修改目标。
- Commit Message 应简洁明确。
- 不提交编译产物、日志、临时文件和本地敏感配置。
- 不擅自执行 git reset --hard、强制推送或其他可能造成数据丢失的操作。
- 修改前注意检查工作区状态，避免覆盖用户未提交的修改。

## 7. 当前项目开发状态

### 7.1 已完成

- Spring Boot 后端基础工程创建（Spring Boot 4.2.0 + Java 21）。
- Maven 环境配置，项目可正常编译启动。
- 基础健康检查接口 /api/health。
- MySQL 数据库 tripmate 创建及数据源配置（密码已外置到 application-local.yaml）。
- MyBatis-Plus 3.5.18.1 集成（已移除冗余的 Spring Data JPA 依赖）。
- 统一响应封装 Result、业务异常 BusinessException / ErrorCode、全局异常处理 GlobalExceptionHandler。
- 用户注册与登录接口 /api/auth/register、/api/auth/login（参数校验 + BCrypt 加密）。
- JWT 令牌签发、解析与有效性校验（JwtService）。
- Spring Security 无状态鉴权链：JwtAuthenticationFilter 解析 Bearer 令牌，公开接口放行，未认证请求统一返回 401。
- 8 个实体与对应 Mapper：User、TravelPlan、ItineraryVersion、ItineraryDay、ItineraryAttraction、Attraction、PlanningSession、PlanningRevision。
- 单元测试：注册、登录、JWT 校验、Security 过滤器链、UserMapper CRUD。
- 数据库账号口令已从 application.yaml 移除，仅保留在 application-local.yaml；默认激活 local profile。
- 数据库建表脚本 schema.sql 已入库，单元测试使用 H2 内存库隔离。
- 项目基础协作规范 CLAUDE.md、运行说明 DEVELOPMENT.md。

**当前代码结构（按实际源码）：**

| 包 / 模块 | 实际内容 |
|---|---|
| com.tripmate | 启动类 TripmateBackendApplication |
| com.tripmate.common | Result 统一响应、BusinessException、ErrorCode、GlobalExceptionHandler、HealthController |
| com.tripmate.auth | JwtService、JwtAuthenticationFilter |
| com.tripmate.config | SecurityConfig、JwtProperties、PasswordConfig |
| com.tripmate.user | AuthController、UserService / UserServiceImpl、注册与登录 DTO |
| com.tripmate.entity | 8 个数据库实体 |
| com.tripmate.mapper | 8 个 MyBatis-Plus Mapper |

### 7.2 尚未完成

- Vue 3 前端工程。
- 核心业务 Service（规划会话、草稿、版本管理、行程校验）尚未实现。
- Spring AI 集成。
- DeepSeek API 集成。
- MCP Client 和 MCP Server 接入。
- 地图服务与天气服务接入。
- Redis 集成。
- 旅行规划、足迹地图等业务功能。

以上状态应随着实际开发进度更新，不得将计划中的功能描述为已经实现。

## 8. 项目运行方式

### 8.1 后端启动

进入后端工程目录：

```bash
cd backend
```

使用 Maven 编译：

```bash
mvn clean compile
```

启动 Spring Boot：

```bash
mvn spring-boot:run
```

### 8.2 健康检查

后端默认端口为 8080。

访问：

```text
http://localhost:8080/api/health
```

预期返回：

```text
TripMate backend is running!
```

### 8.3 数据库

- 数据库名称：tripmate
- 数据库类型：MySQL 8.0.12
- 本地地址：localhost:3306
- 字符集：utf8mb4

数据库账号和密码从本地配置或环境变量读取，不得写入公开文档。

- 通用配置位于 `application.yaml`，其中不包含任何明文口令。
- 本地口令放在 `application-local.yaml`（已被 .gitignore 忽略），模板见 `application-local.example.yaml`。
- 也可通过环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET` 覆盖。
- 默认激活的 profile 为 `local`，可通过 `SPRING_PROFILES_ACTIVE` 切换。

## 9. 安全与配置管理

1. 数据库密码、DeepSeek API Key、地图服务密钥等敏感信息必须通过环境变量或本地私有配置管理。
2. 不得将真实密钥写入 Git 跟踪的配置文件。
3. 不得在日志中输出完整密钥、密码或其他敏感信息。
4. 新增外部服务时，应提供不包含真实密钥的配置示例。
5. 修改 .gitignore 时，应确保本地敏感配置不会被提交。
6. 不得擅自执行删除数据库、清空数据、批量更新等高风险操作。
7. 涉及真实数据的操作必须先说明影响范围并获得用户确认。

## 10. 开发决策原则

当实现方式存在多种选择时，优先考虑：

1. 是否符合当前产品需求。
2. 是否符合现有项目架构。
3. 是否容易理解、测试和维护。
4. 是否避免不必要的技术复杂度。
5. 是否有利于后续扩展。

不要为了展示技术栈而引入不必要的技术。

项目的首要目标是完成一个功能完整、架构合理、可以实际运行的 AI 旅行规划应用。