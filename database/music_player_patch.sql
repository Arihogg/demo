-- ============================================================
-- FRAME 帧评 · FRAME RADIO 音乐播放器增量升级补丁
-- ------------------------------------------------------------
-- 适用场景：
--   组员本地已经有旧版 gameatlas 数据库（游戏资料能打开），
--   但运行新版后播放器提示“电台暂时离线”，通常就是缺少 music_track 表。
--
-- 执行效果：
--   1. 如果还没有 gameatlas 数据库，则创建它；
--   2. 在 gameatlas 中创建 music_track 表（已存在则不动原有表结构）；
--   3. 写入 / 更新 4 首 CC BY 4.0 背景音乐及完整署名；
--   4. 不修改、不重建、不清空 game、genre、game_score 等已有游戏资料。
--
-- 使用方式（任选其一）：
--   A. Navicat / DataGrip / MySQL Workbench：打开 gameatlas 连接，执行本文件；
--   B. 命令行（在项目根目录）：
--        mysql -h 127.0.0.1 -u root -p --default-character-set=utf8mb4 < database/music_player_patch.sql
--      Windows PowerShell 若重定向中文异常，可用：
--        cmd /c "mysql -h 127.0.0.1 -u root -p --default-character-set=utf8mb4 < database\music_player_patch.sql"
--
-- 注意：本文件可重复执行；执行前请确认连接的是自己的本地 gameatlas。
-- 如果数据库是全新的（连 game 表也没有），请使用完整的 database/schema.sql + database/seed.sql。
-- ============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS gameatlas
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gameatlas;

-- 1. 音乐表：字段、索引、注释与 database/schema.sql 保持一致 ----------------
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

-- 2. 4 首 FreeVibeVault 曲目（CC BY 4.0） --------------------------------
-- 与 database/seed.sql 第 6 段一致；按 id 或 slug 已存在时会更新为最新资料。
START TRANSACTION;

INSERT INTO music_track
(id, slug, title, artist, vibe, description, instruments, audio_url, cover_url,
 duration_seconds, bpm, musical_key, license_code, license_url, source_url, attribution,
 released_at, display_order, active)
VALUES
(1, 'quiet-reflections', 'Quiet Reflections from a Taxi Window', 'FreeVibeVault', '雨夜出租车 · 钢琴与大提琴', '刷鼓、钢琴与大提琴把雨夜的车窗拉成慢镜头。适合在读一段长简介的时候，让思绪往窗外飘一会儿。', '爵士钢琴 / 大提琴 / 颤音琴 / 刷鼓', '/audio/quiet-reflections.mp3', '/images/music/quiet-reflections.jpg', 177, 67, 'D Major', 'CC BY 4.0', 'https://creativecommons.org/licenses/by/4.0/', 'https://freevibevault.com/track/o3dlwvg0dx3rvigd5daupnnm', '"Quiet Reflections from a Taxi Window" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).', '2026-05-12', 1, 1),
(2, 'tokyo-rooftop', 'Underneath the Stars on a Tokyo Rooftop', 'FreeVibeVault', '东京屋顶 · 星空与钢琴', '钢琴与大提琴没有催促什么，只是让城市在远处轻声嗡鸣。适合翻到一篇长文的末尾，再发一会儿呆。', '爵士钢琴 / 大提琴 / 刷鼓', '/audio/tokyo-rooftop.mp3', '/images/music/tokyo-rooftop.jpg', 224, 67, 'D Major', 'CC BY 4.0', 'https://creativecommons.org/licenses/by/4.0/', 'https://freevibevault.com/track/o3s0kkkaw7v9kj3s49a3rguz', '"Underneath the Stars on a Tokyo Rooftop" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).', '2026-05-12', 2, 1),
(3, 'taxi-drifts', 'Taxi Drifts', 'FreeVibeVault', '天亮前的出租车 · 长笛与尼龙弦', '爵士钢琴、长笛与尼龙弦吉他挤在一辆清晨的出租车里，节奏慢慢向前，像城市还没完全醒来。', '爵士钢琴 / 长笛 / 尼龙弦吉他 / 低音提琴 / 刷鼓', '/audio/taxi-drifts.mp3', '/images/music/taxi-drifts.jpg', 168, 71, 'D# Minor', 'CC BY 4.0', 'https://creativecommons.org/licenses/by/4.0/', 'https://freevibevault.com/track/ybryq5xd7umnwp7w41ov71t4', '"Taxi Drifts" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).', '2026-05-16', 3, 1),
(4, 'receipt-in-the-slot', 'Receipt in the Slot', 'FreeVibeVault', '深夜街角 · 口琴与钢片琴', '钢琴、刷鼓与低音轻轻托着口琴和钢片琴。像在自动贩卖机旁画到一半的稿子，留白比线条更让人安心。', '爵士钢琴 / 口琴 / 钢片琴 / 低音提琴 / 刷鼓', '/audio/receipt-in-the-slot.mp3', '/images/music/receipt-in-the-slot.jpg', 207, 70, 'C Major', 'CC BY 4.0', 'https://creativecommons.org/licenses/by/4.0/', 'https://freevibevault.com/track/p345hryxj8fttzr74a3yja7c', '"Receipt in the Slot" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).', '2026-06-24', 4, 1)
ON DUPLICATE KEY UPDATE
  title = VALUES(title), artist = VALUES(artist), vibe = VALUES(vibe), description = VALUES(description),
  instruments = VALUES(instruments), audio_url = VALUES(audio_url), cover_url = VALUES(cover_url),
  duration_seconds = VALUES(duration_seconds), bpm = VALUES(bpm), musical_key = VALUES(musical_key),
  license_code = VALUES(license_code), license_url = VALUES(license_url), source_url = VALUES(source_url),
  attribution = VALUES(attribution), released_at = VALUES(released_at), display_order = VALUES(display_order), active = VALUES(active);

COMMIT;

-- 3. 执行结果自检：正常应看到 4 行曲目，且 active 全为 1 ----------------------
SELECT id, slug, title, artist, duration_seconds, license_code, active
FROM music_track
ORDER BY display_order, id;

SELECT COUNT(*) AS active_music_tracks
FROM music_track
WHERE active = 1;
