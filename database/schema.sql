-- ============================================================
-- FRAME 游戏资料库 · 表结构
-- 数据库：gameatlas / MySQL 8.0+ / InnoDB / utf8mb4
-- 说明：
--   1. 游戏与类型、平台、标签、公司、主创全部采用「多对多」关系，
--      所以一部游戏可以有多个开发商、发行商、主创与分类，后续加字段不会破坏现有查询。
--   2. 评分单独放在 game_score，每一种评分来源是一行数据；
--      以后接入 Steam 好评率、OpenCritic 或玩家评分时，不需要改 game 主表。
--   3. 所有筛选与排序字段均有索引；列表查询使用分页，避免一次加载全表。
-- ============================================================

CREATE DATABASE IF NOT EXISTS gameatlas
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gameatlas;

CREATE TABLE IF NOT EXISTS game (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '游戏主键',
  slug            VARCHAR(100)    NOT NULL COMMENT 'URL 友好的唯一标识，如 elden-ring',
  title           VARCHAR(160)    NOT NULL COMMENT '原始标题',
  title_zh        VARCHAR(160)    NOT NULL COMMENT '中文标题',
  tagline         VARCHAR(240)    NOT NULL COMMENT '一句话钩子',
  summary         VARCHAR(600)    NOT NULL COMMENT '列表与分享卡片使用的短简介',
  description     TEXT            NOT NULL COMMENT '详情页正文，段落之间用空行分隔',
  release_date    DATE            NOT NULL COMMENT 'PC 版发售日期',
  release_year    SMALLINT UNSIGNED NOT NULL COMMENT '发售年份（冗余字段，便于分组和索引）',
  cover_url       VARCHAR(255)    NOT NULL COMMENT '本地封面路径',
  hero_url        VARCHAR(255)    DEFAULT NULL COMMENT '本地横版头图路径',
  accent_color    CHAR(7)         NOT NULL DEFAULT '#D8FF3E' COMMENT '详情页主题强调色',
  average_hours   SMALLINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '主线平均时长，单位：小时',
  popularity      TINYINT UNSIGNED NOT NULL DEFAULT 50 COMMENT '编辑热度 0-100，用于“综合推荐”排序',
  featured        TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否进入首页本周焦点',
  featured_rank   TINYINT UNSIGNED DEFAULT NULL COMMENT '焦点顺序，数字越小越靠前',
  created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_game_slug (slug),
  KEY idx_game_release_date (release_date),
  KEY idx_game_release_year (release_year),
  KEY idx_game_popularity (popularity, release_date),
  KEY idx_game_featured (featured, featured_rank)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏主表';

CREATE TABLE IF NOT EXISTS genre (
  id              INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug            VARCHAR(60)     NOT NULL,
  name            VARCHAR(60)     NOT NULL COMMENT '中文分类名',
  name_en         VARCHAR(80)     NOT NULL COMMENT '英文分类名',
  description     VARCHAR(255)    NOT NULL,
  accent_color    CHAR(7)         NOT NULL DEFAULT '#D8FF3E',
  display_order   TINYINT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_genre_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏类型字典';

CREATE TABLE IF NOT EXISTS platform (
  id              INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug            VARCHAR(60)     NOT NULL,
  name            VARCHAR(80)     NOT NULL,
  short_name      VARCHAR(30)     NOT NULL,
  display_order   TINYINT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_platform_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台字典';

CREATE TABLE IF NOT EXISTS tag (
  id              INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug            VARCHAR(60)     NOT NULL,
  name            VARCHAR(60)     NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tag_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内容标签字典';

CREATE TABLE IF NOT EXISTS company (
  id              INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug            VARCHAR(100)    NOT NULL,
  name            VARCHAR(160)    NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_company_slug (slug),
  KEY idx_company_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='开发商与发行商共用实体表';

CREATE TABLE IF NOT EXISTS creator (
  id              INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug            VARCHAR(100)    NOT NULL,
  name            VARCHAR(160)    NOT NULL COMMENT '制作人 / 总监 / 主创姓名',
  PRIMARY KEY (id),
  UNIQUE KEY uk_creator_slug (slug),
  KEY idx_creator_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='制作人、总监和核心创作者';

CREATE TABLE IF NOT EXISTS game_score (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  game_id         BIGINT UNSIGNED NOT NULL,
  source_code     VARCHAR(32)     NOT NULL COMMENT '评分来源，如 METACRITIC / IGN',
  score           DECIMAL(5,1)    NOT NULL COMMENT '原始分值',
  scale           SMALLINT UNSIGNED NOT NULL DEFAULT 100 COMMENT '满分，如 100 或 10',
  review_count    INT UNSIGNED    NOT NULL DEFAULT 1 COMMENT '纳入的评测数量',
  platform_label  VARCHAR(40)     NOT NULL DEFAULT 'PC' COMMENT '分数对应的评测平台 / 版本',
  source_url      VARCHAR(500)    NOT NULL COMMENT '评分来源页面',
  score_date      DATE            NOT NULL COMMENT '数据整理日期',
  created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_game_score_source (game_id, source_code),
  KEY idx_game_score_lookup (source_code, score),
  CONSTRAINT fk_game_score_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='多来源评分（每来源一行）';

CREATE TABLE IF NOT EXISTS game_genre (
  game_id         BIGINT UNSIGNED NOT NULL,
  genre_id        INT UNSIGNED    NOT NULL,
  PRIMARY KEY (game_id, genre_id),
  KEY idx_game_genre_genre (genre_id, game_id),
  CONSTRAINT fk_game_genre_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_game_genre_genre FOREIGN KEY (genre_id) REFERENCES genre (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏—类型';

CREATE TABLE IF NOT EXISTS game_platform (
  game_id         BIGINT UNSIGNED NOT NULL,
  platform_id     INT UNSIGNED    NOT NULL,
  PRIMARY KEY (game_id, platform_id),
  KEY idx_game_platform_platform (platform_id, game_id),
  CONSTRAINT fk_game_platform_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_game_platform_platform FOREIGN KEY (platform_id) REFERENCES platform (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏—平台';

CREATE TABLE IF NOT EXISTS game_tag (
  game_id         BIGINT UNSIGNED NOT NULL,
  tag_id          INT UNSIGNED    NOT NULL,
  PRIMARY KEY (game_id, tag_id),
  KEY idx_game_tag_tag (tag_id, game_id),
  CONSTRAINT fk_game_tag_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_game_tag_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏—标签';

CREATE TABLE IF NOT EXISTS game_company (
  game_id         BIGINT UNSIGNED NOT NULL,
  company_id      INT UNSIGNED    NOT NULL,
  role            ENUM('DEVELOPER', 'PUBLISHER') NOT NULL COMMENT 'DEVELOPER=开发商，PUBLISHER=发行商',
  PRIMARY KEY (game_id, company_id, role),
  KEY idx_game_company_lookup (company_id, role, game_id),
  CONSTRAINT fk_game_company_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_game_company_company FOREIGN KEY (company_id) REFERENCES company (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏—公司（区分开发商 / 发行商）';

CREATE TABLE IF NOT EXISTS game_creator (
  game_id         BIGINT UNSIGNED NOT NULL,
  creator_id      INT UNSIGNED    NOT NULL,
  role_label      VARCHAR(80)     NOT NULL DEFAULT '主创' COMMENT '在本作中的具体身份，如 游戏总监',
  display_order   TINYINT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (game_id, creator_id),
  KEY idx_game_creator_lookup (creator_id, game_id),
  CONSTRAINT fk_game_creator_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_game_creator_creator FOREIGN KEY (creator_id) REFERENCES creator (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏—主创，并记录其在本作中的角色';

CREATE TABLE IF NOT EXISTS editorial_collection (
  id              INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug            VARCHAR(100)    NOT NULL,
  title           VARCHAR(120)    NOT NULL,
  subtitle        VARCHAR(200)    NOT NULL,
  description     VARCHAR(500)    NOT NULL,
  accent_color    CHAR(7)         NOT NULL DEFAULT '#2C45FF',
  display_order   TINYINT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_collection_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='编辑主题片单';

CREATE TABLE IF NOT EXISTS collection_game (
  collection_id   INT UNSIGNED    NOT NULL,
  game_id         BIGINT UNSIGNED NOT NULL,
  display_order   TINYINT UNSIGNED NOT NULL DEFAULT 0,
  note            VARCHAR(200)    NOT NULL COMMENT '编辑给这部作品的短推荐语',
  PRIMARY KEY (collection_id, game_id),
  KEY idx_collection_game_game (game_id),
  CONSTRAINT fk_collection_game_collection FOREIGN KEY (collection_id) REFERENCES editorial_collection (id) ON DELETE CASCADE,
  CONSTRAINT fk_collection_game_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='片单收录的游戏';

CREATE TABLE IF NOT EXISTS music_track (
  id                INT UNSIGNED    NOT NULL AUTO_INCREMENT,
  slug              VARCHAR(100)    NOT NULL COMMENT 'URL / 前端播放器使用的唯一标识',
  title             VARCHAR(180)    NOT NULL COMMENT '曲名',
  artist            VARCHAR(160)    NOT NULL COMMENT '作者署名',
  vibe              VARCHAR(160)    NOT NULL COMMENT '中文氛围注脚，如“雨夜出租车 · 钢琴与大提琴”',
  description       VARCHAR(600)    NOT NULL COMMENT '编辑撰写的听感说明',
  instruments       VARCHAR(255)    NOT NULL COMMENT '主要乐器',
  audio_url         VARCHAR(255)    NOT NULL COMMENT '站内静态音频路径',
  cover_url         VARCHAR(255)    NOT NULL COMMENT '站内静态封面路径',
  duration_seconds  SMALLINT UNSIGNED NOT NULL COMMENT '音频时长，单位：秒',
  bpm               SMALLINT UNSIGNED DEFAULT NULL,
  musical_key       VARCHAR(30)     DEFAULT NULL,
  license_code      VARCHAR(40)     NOT NULL DEFAULT 'CC BY 4.0',
  license_url       VARCHAR(255)    NOT NULL,
  source_url        VARCHAR(500)    NOT NULL COMMENT '原始曲目页面，便于署名与核查',
  attribution       VARCHAR(600)    NOT NULL COMMENT '完整署名文本，CC BY 要求保留',
  released_at       DATE            DEFAULT NULL,
  display_order     TINYINT UNSIGNED NOT NULL DEFAULT 0,
  active            TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否出现在播放器播放列表中',
  created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_music_track_slug (slug),
  KEY idx_music_track_active (active, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='FRAME 电台曲目与版权署名';

CREATE TABLE IF NOT EXISTS app_user (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username        VARCHAR(40)     NOT NULL COMMENT '登录名，站点内唯一',
  password_hash   VARCHAR(100)    NOT NULL COMMENT 'BCrypt 密码哈希，禁止保存明文',
  role            VARCHAR(20)     NOT NULL DEFAULT 'USER' COMMENT 'USER=普通用户，ADMIN=管理员',
  enabled         TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '账号是否可用',
  created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_app_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点注册用户';

-- 兼容旧数据库：如果 app_user 已经存在但缺少 role 列，则补上。
SET @app_user_role_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'app_user' AND COLUMN_NAME = 'role'
);
SET @app_user_role_sql := IF(@app_user_role_exists = 0,
  'ALTER TABLE app_user ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT ''USER'' COMMENT ''USER=普通用户，ADMIN=管理员'' AFTER password_hash',
  'SELECT 1');
PREPARE app_user_role_stmt FROM @app_user_role_sql;
EXECUTE app_user_role_stmt;
DEALLOCATE PREPARE app_user_role_stmt;

CREATE TABLE IF NOT EXISTS user_rating (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  game_id         BIGINT UNSIGNED NOT NULL,
  user_id         BIGINT UNSIGNED NOT NULL,
  score           TINYINT UNSIGNED NOT NULL COMMENT '玩家评分，1–10 分',
  created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_rating_game (user_id, game_id),
  KEY idx_user_rating_game (game_id),
  CONSTRAINT fk_user_rating_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_user_rating_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
  CONSTRAINT ck_user_rating_score CHECK (score BETWEEN 1 AND 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='玩家对游戏的评分，每个用户每部游戏一条';

CREATE TABLE IF NOT EXISTS user_comment (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  game_id         BIGINT UNSIGNED NOT NULL,
  user_id         BIGINT UNSIGNED NOT NULL,
  parent_id       BIGINT UNSIGNED DEFAULT NULL COMMENT '所属一级评论 ID；一级评论为 NULL，所有楼中楼回复共用同一 parent_id',
  reply_to_id     BIGINT UNSIGNED DEFAULT NULL COMMENT '直接回复的评论 ID，用于展示回复 @用户',
  content         VARCHAR(1000)   NOT NULL COMMENT '评论正文，展示时由模板转义',
  created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_comment_game (game_id, created_at),
  KEY idx_user_comment_user (user_id, created_at),
  KEY idx_user_comment_parent (parent_id, created_at, id),
  KEY idx_user_comment_reply_to (reply_to_id),
  CONSTRAINT fk_user_comment_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE,
  CONSTRAINT fk_user_comment_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_user_comment_parent FOREIGN KEY (parent_id) REFERENCES user_comment (id) ON DELETE CASCADE,
  CONSTRAINT fk_user_comment_reply_to FOREIGN KEY (reply_to_id) REFERENCES user_comment (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='玩家评论与楼中楼回复';

-- 兼容旧数据库：补齐回复字段、索引和外键；已有评论的 parent_id 保持 NULL，自动成为一级评论。
SET @user_comment_parent_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user_comment' AND COLUMN_NAME = 'parent_id'
);
SET @user_comment_parent_sql := IF(@user_comment_parent_exists = 0,
  'ALTER TABLE user_comment ADD COLUMN parent_id BIGINT UNSIGNED DEFAULT NULL COMMENT ''所属一级评论 ID'' AFTER user_id',
  'SELECT 1');
PREPARE user_comment_parent_stmt FROM @user_comment_parent_sql;
EXECUTE user_comment_parent_stmt;
DEALLOCATE PREPARE user_comment_parent_stmt;

SET @user_comment_reply_to_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user_comment' AND COLUMN_NAME = 'reply_to_id'
);
SET @user_comment_reply_to_sql := IF(@user_comment_reply_to_exists = 0,
  'ALTER TABLE user_comment ADD COLUMN reply_to_id BIGINT UNSIGNED DEFAULT NULL COMMENT ''直接回复的评论 ID'' AFTER parent_id',
  'SELECT 1');
PREPARE user_comment_reply_to_stmt FROM @user_comment_reply_to_sql;
EXECUTE user_comment_reply_to_stmt;
DEALLOCATE PREPARE user_comment_reply_to_stmt;

SET @user_comment_parent_index_exists := (
  SELECT COUNT(*) FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user_comment' AND INDEX_NAME = 'idx_user_comment_parent'
);
SET @user_comment_parent_index_sql := IF(@user_comment_parent_index_exists = 0,
  'ALTER TABLE user_comment ADD KEY idx_user_comment_parent (parent_id, created_at, id)',
  'SELECT 1');
PREPARE user_comment_parent_index_stmt FROM @user_comment_parent_index_sql;
EXECUTE user_comment_parent_index_stmt;
DEALLOCATE PREPARE user_comment_parent_index_stmt;

SET @user_comment_reply_index_exists := (
  SELECT COUNT(*) FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user_comment' AND INDEX_NAME = 'idx_user_comment_reply_to'
);
SET @user_comment_reply_index_sql := IF(@user_comment_reply_index_exists = 0,
  'ALTER TABLE user_comment ADD KEY idx_user_comment_reply_to (reply_to_id)',
  'SELECT 1');
PREPARE user_comment_reply_index_stmt FROM @user_comment_reply_index_sql;
EXECUTE user_comment_reply_index_stmt;
DEALLOCATE PREPARE user_comment_reply_index_stmt;

SET @user_comment_parent_fk_exists := (
  SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'user_comment'
    AND CONSTRAINT_NAME = 'fk_user_comment_parent' AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);
SET @user_comment_parent_fk_sql := IF(@user_comment_parent_fk_exists = 0,
  'ALTER TABLE user_comment ADD CONSTRAINT fk_user_comment_parent FOREIGN KEY (parent_id) REFERENCES user_comment (id) ON DELETE CASCADE',
  'SELECT 1');
PREPARE user_comment_parent_fk_stmt FROM @user_comment_parent_fk_sql;
EXECUTE user_comment_parent_fk_stmt;
DEALLOCATE PREPARE user_comment_parent_fk_stmt;

SET @user_comment_reply_fk_exists := (
  SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'user_comment'
    AND CONSTRAINT_NAME = 'fk_user_comment_reply_to' AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);
SET @user_comment_reply_fk_sql := IF(@user_comment_reply_fk_exists = 0,
  'ALTER TABLE user_comment ADD CONSTRAINT fk_user_comment_reply_to FOREIGN KEY (reply_to_id) REFERENCES user_comment (id) ON DELETE SET NULL',
  'SELECT 1');
PREPARE user_comment_reply_fk_stmt FROM @user_comment_reply_fk_sql;
EXECUTE user_comment_reply_fk_stmt;
DEALLOCATE PREPARE user_comment_reply_fk_stmt;

CREATE TABLE IF NOT EXISTS comment_like (
  comment_id      BIGINT UNSIGNED NOT NULL COMMENT '被点赞的一级评论或回复 ID',
  user_id         BIGINT UNSIGNED NOT NULL COMMENT '点赞用户 ID',
  created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (comment_id, user_id),
  KEY idx_comment_like_user (user_id, comment_id),
  CONSTRAINT fk_comment_like_comment FOREIGN KEY (comment_id) REFERENCES user_comment (id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_like_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='玩家评论点赞，每个用户对每条评论最多一条';
