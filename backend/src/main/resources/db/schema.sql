-- =============================================================
-- TripMate 数据库初始化脚本
-- 适用：MySQL 8.0（本地与生产）、H2 MySQL 兼容模式（自动化测试）
-- 字符集：由数据库级配置保证 utf8mb4 / utf8mb4_unicode_ci
-- 使用说明：
--   1. 本脚本用于空库一次性初始化，重复执行会因对象已存在而失败
--   2. 表间存在环形外键（travel_plan ↔ itinerary_version、planning_session ↔ travel_plan），
--      因此先建全部表，再统一添加外键约束
--   3. 每张表显式声明 ENGINE=InnoDB：本机 MySQL 的默认存储引擎为 MyISAM，
--      而 MyISAM 会静默忽略外键，必须显式指定
--   4. updated_at 的自动更新由应用层维护（MyBatis-Plus 自动填充），
--      不使用 ON UPDATE CURRENT_TIMESTAMP，以便同一脚本可在 H2 测试库执行
-- =============================================================

CREATE TABLE users (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  username   VARCHAR(50)  NOT NULL,
  password   VARCHAR(255) NOT NULL,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';

CREATE TABLE attraction (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  name             VARCHAR(255)  NOT NULL COMMENT '景点名称',
  address          VARCHAR(500)  DEFAULT NULL COMMENT '景点详细地址',
  longitude        DECIMAL(10, 6) NOT NULL COMMENT '经度',
  latitude         DECIMAL(9, 6)  NOT NULL COMMENT '纬度',
  provider         VARCHAR(100)  NOT NULL COMMENT '外部地图服务提供商',
  provider_poi_id  VARCHAR(100)  NOT NULL COMMENT '外部地图平台的 POI 唯一标识',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '景点信息表';

CREATE TABLE travel_plan (
  id                 BIGINT         NOT NULL AUTO_INCREMENT,
  user_id            BIGINT         NOT NULL COMMENT '所属用户 ID',
  title              VARCHAR(50)    NOT NULL COMMENT '计划标题',
  city               VARCHAR(50)    NOT NULL COMMENT '旅行城市',
  start_date         DATE           NOT NULL COMMENT '旅行开始日期',
  end_date           DATE           NOT NULL COMMENT '旅行结束日期',
  total_budget       DECIMAL(10, 2) NOT NULL COMMENT '总预算（人民币元）',
  current_version_id BIGINT         DEFAULT NULL COMMENT '当前正式行程版本 ID',
  created_at         DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at         DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '旅行计划表';

CREATE TABLE planning_session (
  id                  BIGINT      NOT NULL AUTO_INCREMENT,
  user_id             BIGINT      NOT NULL COMMENT '用户 ID',
  travel_plan_id      BIGINT      DEFAULT NULL COMMENT '关联的正式旅行计划 ID',
  status              VARCHAR(32) NOT NULL COMMENT '规划会话状态',
  original_requirement JSON       COMMENT '原始需求',
  current_requirement  JSON       COMMENT '当前需求',
  created_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '规划会话表';

CREATE TABLE itinerary_version (
  id                BIGINT   NOT NULL AUTO_INCREMENT,
  travel_plan_id    BIGINT   NOT NULL COMMENT '所属旅行计划 ID',
  source_session_id BIGINT   NOT NULL COMMENT '生成该版本的规划会话 ID',
  version_number    INT      NOT NULL COMMENT '旅行计划内的版本号',
  created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '版本创建时间',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '正式行程版本表';

CREATE TABLE itinerary_day (
  id          BIGINT NOT NULL AUTO_INCREMENT,
  version_id  BIGINT NOT NULL COMMENT '所属行程版本 ID',
  day_number  INT    NOT NULL COMMENT '行程第几天',
  travel_date DATE   NOT NULL COMMENT '出发日期',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '行程每日安排表';

CREATE TABLE itinerary_attraction (
  id             BIGINT NOT NULL AUTO_INCREMENT,
  day_id         BIGINT NOT NULL COMMENT '所属日期 ID',
  attraction_id  BIGINT NOT NULL COMMENT '景点 ID',
  sort_order     INT    NOT NULL COMMENT '排序序号',
  arrival_time   TIME   NOT NULL COMMENT '预计到达时间',
  visit_duration INT    NOT NULL COMMENT '游览时长（分钟）',
  notes          TEXT   COMMENT '备注',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '行程景点明细表';

CREATE TABLE planning_revision (
  id                   BIGINT      NOT NULL AUTO_INCREMENT,
  session_id           BIGINT      NOT NULL COMMENT '所属规划会话 ID',
  revision_no          INT         NOT NULL COMMENT '会话内修订版本号',
  change_type          VARCHAR(32) NOT NULL COMMENT '变更类型',
  user_input           TEXT        COMMENT '用户输入内容',
  requirement_snapshot JSON        COMMENT '需求快照',
  created_at           DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '规划修订记录表';

-- ===== 唯一约束与索引 =====
CREATE UNIQUE INDEX uk_users_username ON users (username);

CREATE UNIQUE INDEX uk_provider_poi ON attraction (provider, provider_poi_id);

CREATE INDEX idx_travel_plan_user_id ON travel_plan (user_id);
CREATE INDEX idx_travel_plan_current_version_id ON travel_plan (current_version_id);

CREATE INDEX idx_planning_session_user_id ON planning_session (user_id);
CREATE INDEX idx_planning_session_travel_plan_id ON planning_session (travel_plan_id);

CREATE UNIQUE INDEX uk_plan_version ON itinerary_version (travel_plan_id, version_number);
CREATE UNIQUE INDEX uk_source_session_id ON itinerary_version (source_session_id);
CREATE INDEX idx_itinerary_version_travel_plan_id ON itinerary_version (travel_plan_id);

CREATE UNIQUE INDEX uk_version_day ON itinerary_day (version_id, day_number);

CREATE UNIQUE INDEX uk_day_sort_order ON itinerary_attraction (day_id, sort_order);
CREATE INDEX idx_day_id ON itinerary_attraction (day_id);
CREATE INDEX idx_attraction_id ON itinerary_attraction (attraction_id);

CREATE UNIQUE INDEX uk_session_revision ON planning_revision (session_id, revision_no);

-- ===== 外键约束 =====
-- 每个 ALTER 只添加一个约束，保证 MySQL 与 H2 都可执行
ALTER TABLE travel_plan
  ADD CONSTRAINT fk_travel_plan_user
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE travel_plan
  ADD CONSTRAINT fk_travel_plan_current_version
    FOREIGN KEY (current_version_id) REFERENCES itinerary_version (id) ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE planning_session
  ADD CONSTRAINT fk_planning_session_user
    FOREIGN KEY (user_id) REFERENCES users (id);
ALTER TABLE planning_session
  ADD CONSTRAINT fk_planning_session_travel_plan
    FOREIGN KEY (travel_plan_id) REFERENCES travel_plan (id);

ALTER TABLE itinerary_version
  ADD CONSTRAINT fk_itinerary_version_travel_plan
    FOREIGN KEY (travel_plan_id) REFERENCES travel_plan (id) ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE itinerary_version
  ADD CONSTRAINT fk_itinerary_version_source_session
    FOREIGN KEY (source_session_id) REFERENCES planning_session (id) ON UPDATE CASCADE;

ALTER TABLE itinerary_day
  ADD CONSTRAINT fk_itinerary_day_version
    FOREIGN KEY (version_id) REFERENCES itinerary_version (id) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE itinerary_attraction
  ADD CONSTRAINT fk_itinerary_attraction_day
    FOREIGN KEY (day_id) REFERENCES itinerary_day (id) ON DELETE CASCADE;
ALTER TABLE itinerary_attraction
  ADD CONSTRAINT fk_itinerary_attraction_attraction
    FOREIGN KEY (attraction_id) REFERENCES attraction (id);

ALTER TABLE planning_revision
  ADD CONSTRAINT fk_planning_revision_session
    FOREIGN KEY (session_id) REFERENCES planning_session (id) ON DELETE CASCADE;
