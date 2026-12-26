-- ============================================================
-- FRAME 游戏资料库 · 基础种子数据（24 部作品）
-- 中文简介为编辑撰写；Metacritic / IGN 分数为公开页面快照，
-- 分别标注评测平台与整理日期（2026-12-26）。再次执行会更新基础资料，
-- 不会删除尚未收录在种子中的其他游戏。
-- ============================================================
SET NAMES utf8mb4;
USE gameatlas;
START TRANSACTION;

-- 1. 字典表 -------------------------------------------------
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (1, 'action-rpg', '动作角色扮演', 'Action RPG', '高强度战斗与角色成长并重，用一套流派走完整个世界。', '#FF8C61', 1) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (2, 'rpg', '角色扮演', 'Role-Playing', '把选择、队伍与成长写成故事的核心。', '#C2A1FF', 2) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (3, 'action-adventure', '动作冒险', 'Action Adventure', '探索、解谜与动作场面的混合体。', '#70D7C6', 3) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (4, 'shooter', '第一人称射击', 'First-Person Shooter', '瞄准、位移与节奏感，一切发生在第一人称。', '#FF7D6B', 4) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (5, 'platformer', '平台跳跃', 'Platformer', '在精确的起落之间，感受操作的手感。', '#F6C95C', 5) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (6, 'roguelike', 'Roguelike', 'Roguelike', '随机与重复游玩，让每一次失败都有新变化。', '#EFE25A', 6) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (7, 'strategy', '策略卡牌', 'Strategy & Card', '构筑、推演与资源管理，用脑子赢下每一回合。', '#7CB8FF', 7) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO genre (id, slug, name, name_en, description, accent_color, display_order) VALUES (8, 'puzzle', '解谜探索', 'Puzzle & Exploration', '不靠提示，靠观察和灵光一现打开世界。', '#9DE1AC', 8) ON DUPLICATE KEY UPDATE name=VALUES(name), name_en=VALUES(name_en), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO platform (id, slug, name, short_name, display_order) VALUES (1, 'pc', 'PC', 'PC', 1) ON DUPLICATE KEY UPDATE name=VALUES(name), short_name=VALUES(short_name), display_order=VALUES(display_order);
INSERT INTO platform (id, slug, name, short_name, display_order) VALUES (2, 'ps5', 'PlayStation 5', 'PS5', 2) ON DUPLICATE KEY UPDATE name=VALUES(name), short_name=VALUES(short_name), display_order=VALUES(display_order);
INSERT INTO platform (id, slug, name, short_name, display_order) VALUES (3, 'xbox-series', 'Xbox Series X|S', 'Xbox', 3) ON DUPLICATE KEY UPDATE name=VALUES(name), short_name=VALUES(short_name), display_order=VALUES(display_order);
INSERT INTO platform (id, slug, name, short_name, display_order) VALUES (4, 'switch', 'Nintendo Switch', 'Switch', 4) ON DUPLICATE KEY UPDATE name=VALUES(name), short_name=VALUES(short_name), display_order=VALUES(display_order);
INSERT INTO platform (id, slug, name, short_name, display_order) VALUES (5, 'ps4', 'PlayStation 4', 'PS4', 5) ON DUPLICATE KEY UPDATE name=VALUES(name), short_name=VALUES(short_name), display_order=VALUES(display_order);
INSERT INTO platform (id, slug, name, short_name, display_order) VALUES (6, 'xbox-one', 'Xbox One', 'Xbox One', 6) ON DUPLICATE KEY UPDATE name=VALUES(name), short_name=VALUES(short_name), display_order=VALUES(display_order);
INSERT INTO tag (id, slug, name) VALUES (1, 'open-world', '开放世界') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (2, 'soulslike', '魂系') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (3, 'dark-fantasy', '黑暗奇幻') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (4, 'co-op', '合作') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (5, 'high-freedom', '高自由度') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (6, 'turn-based', '回合制') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (7, 'dnd', '龙与地下城') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (8, 'fantasy', '奇幻') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (9, 'western', '西部') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (10, 'narrative', '叙事驱动') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (11, 'realistic', '写实') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (12, 'multi-ending', '多结局') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (13, 'difficult', '高难度') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (14, 'indie', '独立') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (15, 'metroidvania', '银河恶魔城') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (16, 'hand-drawn', '手绘') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (17, 'pixel-art', '像素风') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (18, 'exploration', '探索') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (19, 'first-person', '第一人称') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (20, 'fast-paced', '快节奏') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (21, 'cyberpunk', '赛博朋克') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (22, 'sci-fi', '科幻') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (23, 'action', '动作') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (24, 'party', '群像') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (25, 'political', '政治') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (26, 'jrpg', '日系角色扮演') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (27, 'detective', '侦探') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (28, 'black-humor', '黑色幽默') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (29, 'father-son', '父子') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (30, 'one-take', '一镜到底') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (31, 'samurai', '武士') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (32, 'kurosawa', '黑泽明') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (33, 'rhythm', '节奏') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (34, 'music', '音乐') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (35, 'no-text', '无文字') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (36, 'ocean', '海洋') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (37, 'management', '模拟经营') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (38, 'card', '卡牌') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (39, 'psychological-horror', '心理恐怖') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (40, 'mystery', '悬疑') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (41, 'meta', '元游戏') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (42, 'greek-myth', '希腊神话') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (43, 'east-asian-myth', '东方神话') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (44, 'literary', '文学改编') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (45, 'sengoku', '战国') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (46, 'healing', '治愈') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (47, 'orchestral', '交响乐') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (48, 'french-art', '法式美学') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (49, 'relaxing', '松弛感') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (50, 'heavy-metal', '重金属') ON DUPLICATE KEY UPDATE name=VALUES(name);
INSERT INTO tag (id, slug, name) VALUES (51, 'deckbuilder', '牌组构筑') ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 2. 公司 / 主创 -------------------------------------------------
INSERT INTO company (id, slug, name) VALUES (1, 'fromsoftware', 'FromSoftware') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (2, 'bandai-namco-entertainment', 'Bandai Namco Entertainment') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (3, 'larian-studios', 'Larian Studios') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (4, 'rockstar-games', 'Rockstar Games') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (5, 'cd-projekt-red', 'CD PROJEKT RED') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (6, 'cd-projekt', 'CD PROJEKT') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (7, 'supergiant-games', 'Supergiant Games') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (8, 'team-cherry', 'Team Cherry') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (9, 'maddy-makes-games', 'Maddy Makes Games') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (10, 'id-software', 'id Software') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (11, 'bethesda-softworks', 'Bethesda Softworks') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (12, 'activision', 'Activision') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (13, 'game-science', 'Game Science') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (14, 'localthunk', 'LocalThunk') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (15, 'playstack', 'Playstack') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (16, 'shared-memory', 'Shared Memory') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (17, 'bigmode', 'Bigmode') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (18, 'atlus', 'ATLUS') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (19, 'sega', 'SEGA') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (20, 'hazelight-studios', 'Hazelight Studios') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (21, 'electronic-arts', 'Electronic Arts') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (22, 'za-um', 'ZA/UM') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (23, 'moon-studios', 'Moon Studios') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (24, 'xbox-game-studios', 'Xbox Game Studios') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (25, 'sandfall-interactive', 'Sandfall Interactive') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (26, 'kepler-interactive', 'Kepler Interactive') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (27, 'santa-monica-studio', 'Santa Monica Studio') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (28, 'playstation-pc-llc', 'PlayStation PC LLC') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (29, 'sucker-punch-productions', 'Sucker Punch Productions') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (30, 'tango-gameworks', 'Tango Gameworks') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (31, 'geometric-interactive', 'Geometric Interactive') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (32, 'annapurna-interactive', 'Annapurna Interactive') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (33, 'mintrocket', 'MINTROCKET') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (34, 'daniel-mullins-games', 'Daniel Mullins Games') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO company (id, slug, name) VALUES (35, 'devolver-digital', 'Devolver Digital') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (1, 'hidetaka-miyazaki', 'Hidetaka Miyazaki') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (2, 'swen-vincke', 'Swen Vincke') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (3, 'rob-nelson', 'Rob Nelson') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (4, 'konrad-tomaszkiewicz', 'Konrad Tomaszkiewicz') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (5, 'greg-kasavin', 'Greg Kasavin') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (6, 'ari-gibson', 'Ari Gibson') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (7, 'maddy-thorson', 'Maddy Thorson') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (8, 'hugo-martin', 'Hugo Martin') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (9, 'feng-ji', 'Feng Ji') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (10, 'localthunk', 'LocalThunk') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (11, 'billy-basso', 'Billy Basso') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (12, 'katsura-hashino', 'Katsura Hashino') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (13, 'josef-fares', 'Josef Fares') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (14, 'robert-kurvitz', 'Robert Kurvitz') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (15, 'thomas-mahler', 'Thomas Mahler') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (16, 'guillaume-broche', 'Guillaume Broche') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (17, 'cory-barlog', 'Cory Barlog') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (18, 'nate-fox', 'Nate Fox') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (19, 'adam-badowski', 'Adam Badowski') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (20, 'john-johanas', 'John Johanas') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (21, 'jeppe-carlsen', 'Jeppe Carlsen') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (22, 'jaeho-hwang', 'Jaeho Hwang') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);
INSERT INTO creator (id, slug, name) VALUES (23, 'daniel-mullins', 'Daniel Mullins') ON DUPLICATE KEY UPDATE slug=VALUES(slug), name=VALUES(name);

-- 3. 游戏主表 -------------------------------------------------
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (1, 'elden-ring', 'ELDEN RING', '艾尔登法环', '在交界地，每一次倒下都是新的起点。', 'FromSoftware 与乔治·R·R·马丁共同构筑的开放世界动作 RPG；在黄金律法崩坏的间隙里，骑马、探索、失败，再站起来。', '玩家扮演褪色者，穿越宁姆格福、湖之利耶尼亚与盖利德等风貌迥异的地区，收集卢恩、寻找大卢恩，并决定破碎时代的下一任王者。

本作将魂系高难战斗放进无边界的开放世界：没有任务箭头，只有远处的黄金树、地图碎片和好奇心。巨量武器、法术与骨灰搭配，让每种流派都能找到自己的解法。

这不仅是 FromSoftware 迄今规模最大的作品，也是过去十年最具影响力的动作游戏之一。', '2022-02-25', 2022, '/images/covers/elden-ring.jpg', '/images/heroes/elden-ring.jpg', '#DEA84B', 58, 98, 1, 2) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (2, 'baldurs-gate-3', 'Baldur''s Gate 3', '博德之门 3', '每一次掷骰，都在改写冒险的走向。', 'Larian 把 CRPG 的自由度推到台前：组队、掷骰、嘴炮，或者干脆把整场对话变成一场意外。', '夺心魔的螺壳舰坠毁后，你和同伴们带着蝌蚪踏上寻找解法的旅途。费伦大陆的每一场遭遇都允许正面战斗、潜行、说服、欺骗，甚至把敌人推下悬崖。

基于龙与地下城第五版规则，十二个职业与海量子职业提供几乎无法穷尽的构筑空间；回合制战斗之外，角色之间的羁绊与选择才是真正的主线。

超过一万七千种结局变体不是噱头，而是它足够尊重玩家想象力的证据。', '2023-08-03', 2023, '/images/covers/baldurs-gate-3.jpg', '/images/heroes/baldurs-gate-3.jpg', '#D98757', 80, 99, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (3, 'red-dead-redemption-2', 'Red Dead Redemption 2', '荒野大镖客：救赎 2', '西部时代落幕前，最后一场漫长的告别。', 'Rockstar 用极致的细节与耐心，讲述亡命之徒亚瑟·摩根在时代夹缝中的忠诚、暴力与救赎。', '1899 年，执法者与工业文明步步紧逼，范德林德帮派从黑水镇一路流亡。亚瑟·摩根在一次次抢劫、逃亡和营地对话中，开始怀疑自己效忠的一切。

这是一个拒绝讨好玩家的开放世界：搜刮要逐个抽屉，赶路要骑马穿越天气，荣誉值会悄悄改变陌生人对你的态度。慢，是它叙事的一部分。

从雪山到圣丹尼斯，RDR2 至今仍是开放世界叙事与细节密度的标尺之一。', '2019-12-05', 2019, '/images/covers/red-dead-redemption-2.jpg', '/images/heroes/red-dead-redemption-2.jpg', '#D5493B', 60, 97, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (4, 'the-witcher-3', 'The Witcher 3: Wild Hunt', '巫师 3：狂猎', '两害相权，未必取其轻。', 'CD PROJEKT RED 的开放世界 RPG 里程碑；猎魔人杰洛特穿越战火中的北方诸国，寻找养女希里。', '杰洛特踏上寻找希里的旅程，却被狂猎的幽灵一路追逐。威伦的泥泞、诺维格瑞的市井与史凯利杰的寒风，构成了一幅阴郁而鲜活的奇幻浮世绘。

真正让《巫师 3》长青的是支线：没有纯粹的好人与坏人，每个委托最后都逼你面对代价。两部大型资料片《石之心》与《血与酒》进一步把这一套叙事推到巅峰。

凭借厚重世界观、扎实的战斗与出众的任务设计，它重新定义了玩家对开放世界 RPG 的期待。', '2015-05-19', 2015, '/images/covers/the-witcher-3.jpg', '/images/heroes/the-witcher-3.jpg', '#B34936', 55, 95, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (5, 'hades', 'Hades', '哈迪斯', '逃出冥界之前，先把故事听完。', 'Supergiant 把高速肉鸽战斗、鲜明的美术与持续推进的人物关系揉在一起，失败从来不是从头再来。', '冥界王子扎格列欧斯一次次尝试逃出冥府，每次死亡都会回到大厅，换来新的对话、礼物和关系进展。奥林匹斯众神的祝福改变攻击方式，武器与祝福的组合让每轮构筑都不一样。

它最聪明的地方，是把 Roguelike 的重复劳动写成叙事：同样的角色、全新的台词，失败于是成了推进故事的方式。

手绘美术、Darren Korb 的配乐与干脆利落的动作，共同成就了独立游戏黄金年代的代表作。', '2020-09-17', 2020, '/images/covers/hades.jpg', '/images/heroes/hades.jpg', '#FF6B3B', 28, 94, 1, 3) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (6, 'hollow-knight', 'Hollow Knight', '空洞骑士', '向下，直到王国的秘密发出回声。', 'Team Cherry 手绘的虫之王国，既是硬核动作平台游戏，也是一封写给探索与孤独的情书。', '无名骑士来到衰败的圣巢，穿过遗忘十字路、泪水之城与深邃巢穴，寻找王国衰亡的真相。没有任务列表，只有地图边缘的空白、环境里的低语与不断打开的捷径。

战斗依赖精准的移动、骨钉劈砍与符文章法，Boss 战极具记忆点；而德特茅斯的居民、容器与守梦者，让黑暗世界始终保留一丝温柔。

作为三人团队的处女作，它用数十小时的内容体量和完整的美学，证明了独立游戏可以做到何等规模。', '2017-02-24', 2017, '/images/covers/hollow-knight.jpg', '/images/heroes/hollow-knight.jpg', '#9DB7BB', 27, 93, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (7, 'celeste', 'Celeste', '蔚蓝', '攀登这座山，也穿过自己的心。', '一款把精准平台跳跃、自我和解的故事与电子配乐贴合成一体的独立佳作。', '少女玛德琳决定攀登塞莱斯特山，却在那里遇见自己焦虑、执拗的另一面。游戏用像素画、小巧关卡与即时重开，把挫败感打磨成一次次“再来一次”。

每个章节都引入新的移动机制，从冲刺、羽毛到泡泡与弹簧；B 面与 C 面则把难度推向硬核玩家愿意挑战的极限。

更难得的是，它的叙事从不把心理健康当作标签，而是与每一次跳跃的操作体验紧紧连在一起。', '2018-01-25', 2018, '/images/covers/celeste.jpg', '/images/heroes/celeste.jpg', '#F06C93', 12, 91, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (8, 'doom-eternal', 'DOOM Eternal', '毁灭战士：永恒', '别躲，向前。恶魔也会害怕。', 'id Software 把资源管理、跑酷式位移与重金属节奏压进一场毫不喘息的 FPS 狂欢。', '地狱军团占领地球，毁灭战士再次成为人类最后的武器。游戏把玩家从掩体后拉出来：锯杀回弹药、火焰喷吐回护甲、壮烈击杀回生命，三套循环逼着你不停移动。

每个恶魔都有明确弱点与破局方式，配合抓钩、二段跳和高低差地形，战斗像一段高速爵士即兴。

它既继承经典 DOOM 的爽快，又把现代 FPS 的节奏设计推到了极端，是近十年最纯粹的动作射击游戏之一。', '2020-03-20', 2020, '/images/covers/doom-eternal.jpg', '/images/heroes/doom-eternal.jpg', '#FF783D', 20, 89, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (9, 'sekiro', 'Sekiro: Shadows Die Twice', '只狼：影逝二度', '死不是结束，犹豫才是。', 'FromSoftware 把刀剑对读、忍义手与战国迷雾收束成一场关于荣誉与断绝不死的决斗。', '一心求死的忍者“狼”失去左臂与主人，在战国末期的雪原与城郭间踏上复仇之路。与魂系不同，这里没有盾与耐力条，只有招架、看破与躯干值。

每场 Boss 战都像一次一对一的教学：先听见刀声，再记住节奏，最后找到那一刻“叮”的完美弹反。忍义手与忍术提供辅助，但真正决定胜负的仍是玩家的节奏感。

它是 FromSoftware 对动作系统的另一次极限实验，也是关于忠诚与断绝不死最凝练的叙事。', '2019-03-22', 2019, '/images/covers/sekiro.jpg', '/images/heroes/sekiro.jpg', '#B9A48B', 30, 92, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (10, 'black-myth-wukong', 'Black Myth: Wukong', '黑神话：悟空', '踏过八十一难，也踏出自己的路。', 'Game Science 用 UE5 和《西游记》的骨血，搭出一场规模惊人的东方神话动作冒险。', '孙悟空陨落后，天命人踏上重走西游之路。盘丝洞、黄风岭与小西天等章节以章回体展开，每一回都换一套美术、妖怪与叙事语气。

棍法有劈、立、戳三种架势，配合定身、聚形散气等法术与精魄变身，Boss 战的解法多种多样。游戏在场景密度与东方奇幻质感上令人惊艳，也有一些关卡引导与性能优化上的争议。

作为中国团队的首款大型单机动作 RPG，它让世界重新审视中国神话游戏的表达潜力。', '2024-08-20', 2024, '/images/covers/black-myth-wukong.jpg', '/images/heroes/black-myth-wukong.jpg', '#B28C59', 36, 96, 1, 4) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (11, 'balatro', 'Balatro', '小丑牌', '再来一把，就一把。', 'LocalThunk 把德州扑克的牌型变成 Roguelike 的乘法引擎，让“再开一局”成为时间黑洞。', '游戏中你打出扑克牌型来赚取筹码，在每轮“盲注”中越过不断抬高的分数线。小丑牌、塔罗牌与行星牌提供各种离谱的乘算效果，一套成型的构筑能在最后一刻爆出天文数字。

它的规则简单到几分钟就能上手，却用牌组、种子与赌注等级持续制造变化。极简的像素画面和迷幻爵士配乐也被玩家戏称为“电子致幻剂”。

2024 年的现象级独立作品，证明了玩法创意永远比画面规格更稀缺。', '2024-02-20', 2024, '/images/covers/balatro.jpg', '/images/heroes/balatro.jpg', '#F46D3F', 16, 95, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (12, 'animal-well', 'Animal Well', '动物井', '井底有光，还有你尚未理解的谜题。', 'Shared Memory 用像素光影、物理玩具和层层嵌套的谜题，造出一口充满秘密的井。', '你在一口幽暗的井中醒来，周围是发光的植物、奇异的生物与看似无用的玩具。没有战斗教程，没有任务清单，只有一格格可探索的房间和自然生长的好奇心。

道具的用途往往不止一个：悠悠球可以攻击、触碰机关，甚至成为穿越水域的载具。通关之后，井底还有第二层、第三层秘密等待整个社区一起解开。

它把“知道得越少，探索越快乐”做到了极致，是 2024 年最纯粹的解谜冒险之一。', '2024-05-09', 2024, '/images/covers/animal-well.jpg', '/images/heroes/animal-well.jpg', '#6CB79B', 12, 88, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (13, 'metaphor-refantazio', 'Metaphor: ReFantazio', '暗喻幻想：ReFantazio', '用幻想，回答现实。', 'ATLUS 的奇幻新章：王位空缺、种族偏见与一场横跨大陆的竞选旅程。', '在尤克罗尼亚联合王国，王子遇刺、王位空虚，一场决定下一任国王的“民望选举”拉开帷幕。主角作为被歧视的埃尔达族少年，与会说话的书和妖精同伴踏上拉票之旅。

游戏保留了 ATLUS 擅长的日历式日程与社群养成，却把舞台搬进高墙、沙漠与浮空城。职业系统“阿基态”让队伍在回合制战斗中随时切换角色定位。

它讨论偏见与民主的野心比多数 JRPG 都更直接，同时以极具辨识度的美术与音乐支撑起漫长的旅程。', '2024-10-11', 2024, '/images/covers/metaphor-refantazio.jpg', '/images/heroes/metaphor-refantazio.jpg', '#E8574B', 78, 90, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (14, 'it-takes-two', 'It Takes Two', '双人成行', '两个人的游戏，只能两个人完成。', 'Hazelight 把合作玩法当作唯一语法：每一章都换一套机制，让两名玩家必须真正看向彼此。', '科迪与小梅决定离婚，却意外变成玩偶，被迫在自家花园、树屋与吸尘器里展开冒险。只有两人配合才能越过每一道障碍：一人拉开关，一人铺路；一人操作磁铁，一人穿过齿轮。

游戏最大的魔力是“不停换新玩具”：几分钟换一套玩法，却几乎每一个点子都能达到及格线以上。全程必须双人，支持本地与在线联机。

它拿下了 2021 年度游戏，也把合作游戏的天花板向上推了一截。', '2021-03-26', 2021, '/images/covers/it-takes-two.jpg', '/images/heroes/it-takes-two.jpg', '#EFBE4D', 14, 89, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (15, 'disco-elysium', 'Disco Elysium: The Final Cut', '极乐迪斯科：最终剪辑版', '你的大脑，是你最大的嫌疑人。', 'ZA/UM 把侦探小说、桌面角色扮演与意识形态辩论融成一座瑞瓦肖城的废墟迷宫。', '一个宿醉失忆的警探在一间破旅馆醒来，奉命调查一桩吊死案。他的技能不是数值，而是脑内争吵的声音：逻辑、共情、权威、内陆帝国……每一种人格都能把对话推向不同方向。

游戏没有战斗，所有冲突都是语言、思想与选择。完全配音的最终剪辑版加入了政治路线任务，让这座失败都市的政治光谱更为完整。

它是一场高密度、黑色幽默且真诚到近乎残忍的阅读体验，也是 RPG 叙事边界的一次重要扩张。', '2021-03-30', 2021, '/images/covers/disco-elysium.jpg', '/images/heroes/disco-elysium.jpg', '#CC6B48', 30, 94, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (16, 'ori-will-of-the-wisps', 'Ori and the Will of the Wisps', '精灵与萤火意志', '在森林闭上眼之前，带它回家。', 'Moon Studios 用近乎流动的画面、精准的平台跳跃与交响配乐，讲了一则关于离别与新生的童话。', '小精灵奥日与猫头鹰库踏上寻找家园的旅途，却卷入了尼文森林的危机。游戏把银河恶魔城式的地图探索与流畅的跑酷动作结合，新增的精灵武器和技能让战斗比前作更完整。

Gareth Coker 的配乐与手绘森林几乎每一帧都能直接作为壁纸，但美感之下是对时机与操作的严格要求。逃亡关卡和 Boss 战尤其令人屏息。

它是一部温柔但不幼稚的续作，也是 Xbox 平台最具代表性的动作平台游戏之一。', '2020-03-11', 2020, '/images/covers/ori-will-of-the-wisps.jpg', '/images/heroes/ori-will-of-the-wisps.jpg', '#8A71E0', 15, 90, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (17, 'clair-obscur-expedition-33', 'Clair Obscur: Expedition 33', '光与影：33号远征队', '每一年，数字又少了一个。', 'Sandfall Interactive 用回合制战斗、法式美术与存在主义故事，交出一封献给经典 JRPG 的情书。', '绘母每年醒来，在巨石上写下一个数字，所有同龄人便会化作烟尘。33 岁的那一年，远征队第 33 次出发，试图终结这个诅咒。

战斗采用回合制，但加入格挡、闪避与自由瞄准等实时元素；队员之间的协同与“顶点技”让每一轮都像在编排一段电影镜头。

游戏以受十九世纪末法国启发的“美好年代”视觉风格、印象派般的画面和配乐迅速出圈，证明了中型团队也能做出完整而鲜明的 RPG 大作。', '2025-04-24', 2025, '/images/covers/clair-obscur-expedition-33.jpg', '/images/heroes/clair-obscur-expedition-33.jpg', '#D3A373', 36, 94, 1, 1) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (18, 'god-of-war', 'God of War', '战神', '别做过去的你，做更好的父亲。', 'Santa Monica Studio 把暴怒的奎托斯带到北欧，用一镜到底的镜头与父子关系重启整个系列。', '奎托斯与儿子阿特柔斯在米德加尔特森林砍柴、狩猎，也被迫踏上前往九界之巅的旅程。过去的战神试图隐藏怒火，孩子则在学习自己是谁。

利维坦之斧与混沌之刃的投掷、召回设计让战斗沉重而顺畅，父子对话则在划船与旅途中持续推进。整个游戏采用一镜到底，镜头几乎从不离开这对父子。

2018 年的重启之作既保留了系列标志性的暴力美学，也把人物关系放在舞台中心，成为索尼叙事型大作的标杆。', '2022-01-14', 2022, '/images/covers/god-of-war.jpg', '/images/heroes/god-of-war.jpg', '#DA6358', 22, 90, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (19, 'ghost-of-tsushima', 'Ghost of Tsushima Director''s Cut', '对马岛之魂：导演剪辑版', '从守规矩的武士，变成不守规矩的幽灵。', 'Sucker Punch 用风、芒草与刀光勾勒出对马岛，致敬黑泽明电影的开放世界武士冒险。', '1274 年，蒙古帝国入侵对马岛。武士境井仁在惨败后放弃传统战法，用暗杀、烟雾与恐惧成为令敌人闻风丧胆的“战鬼”。

游戏用“风之引导”代替小地图，用决斗、架势与四种战斗风格组织近战。色彩鲜明的自然景观、黑泽明模式与导演剪辑版的壹岐岛新章节，都加强了这份电影化的沉浸感。

在众多开放世界游戏中，它并不靠清单取胜，而是靠氛围：骑马经过一片白色芒草地时，你会明白这句话的意思。', '2024-05-16', 2024, '/images/covers/ghost-of-tsushima.jpg', '/images/heroes/ghost-of-tsushima.jpg', '#D95740', 30, 89, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (20, 'cyberpunk-2077', 'Cyberpunk 2077', '赛博朋克 2077', '在夜之城，没有人能只做自己。', 'CD PROJEKT RED 的开放世界 RPG，在霓虹、义体与消费主义之上追问：当身体可以更换，什么才是“我”？', '雇佣兵 V 在夜之城接下一单偷取 Relic 芯片的活儿，却意外让摇滚明星强尼·银手的数字幽灵住进了自己的脑子。两人共用一具身体，要在倒计时里寻找活路。

游戏提供力量、反应、技术、智力与镇定等属性流派，配合义体、潜行、黑客与枪械，能拼出完全不同的 V。经过多年更新与《往日之影》资料片，夜之城的战斗与叙事都已趋近完整。

它可能不是发售时承诺的那个梦，但如今的夜之城仍是游戏史上最浓烈、最值得迷路一次的城市。', '2020-12-10', 2020, '/images/covers/cyberpunk-2077.jpg', '/images/heroes/cyberpunk-2077.jpg', '#EAD63B', 60, 93, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (21, 'hi-fi-rush', 'Hi-Fi RUSH', '完美音浪', '整个世界，都是你的节拍器。', 'Tango Gameworks 把动作连击、摇滚乐与周六早晨动画片的快乐，调成了同一个 BPM。', '摇滚梦青年阿茶意外装上音乐播放器，成为大公司“范德雷科技”的通缉犯。城市里所有机械、平台与敌人都踩着节拍行动，只要跟着旋律按键，攻击就会更强劲。

每一场战斗都像在跟着音乐跳舞，而关卡中的跳跃、闪避与机关又不断换着花样给节拍加戏。鲜艳的三渲二画面与高密度笑点，让人很难不带着微笑通关。

它是 2023 年最出其不意的惊喜之一，也证明了节奏动作不必只属于小众。', '2023-01-26', 2023, '/images/covers/hi-fi-rush.jpg', '/images/heroes/hi-fi-rush.jpg', '#FF5540', 12, 88, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (22, 'cocoon', 'COCOON', '茧', '把世界装进口袋，再走进另一个世界。', '《Limbo》《Inside》主创 Jeppe Carlsen 的解谜新作：在世界之中穿越世界，安静却令人脑洞大开。', '一只小生物在荒凉的星球上醒来，拾起能携带世界的球体。每个球体都有一个完整的小世界，也能变成解谜工具：绿色世界启动机关，橙色世界跨越断崖，紫色世界让时间倒流。

游戏没有任何文字与对白，所有规则都靠场景、反馈和玩家自己的实验建立起来。玩家要做的不是解大量小谜题，而是理解世界如何相互嵌套。

它短小、精炼、没有一帧多余，是 2023 年最值得静下心体验的独立解谜游戏之一。', '2023-09-29', 2023, '/images/covers/cocoon.jpg', '/images/heroes/cocoon.jpg', '#D2774B', 5, 86, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (23, 'dave-the-diver', 'DAVE THE DIVER', '潜水员戴夫', '白天潜入蓝洞，晚上端上寿司。', 'MINTROCKET 把深海探索、寿司店经营与一堆不按常理出牌的支线，做成了一段松弛又上头的像素冒险。', '戴夫来到神秘的蓝洞，白天潜水捕鱼、升级装备、探索海底遗迹，晚上则在寿司店帮忙，把新鲜渔获变成端上桌的料理。经营收入又用来升级潜水装备，推动第二天去更深的海域。

除了主线，游戏还会突然塞给你赛马、养鱼、种菜、拍料理视频和小游戏。体量不大，却总有新东西冒出来。

它像一场悠闲的假期，像素动画和角色反应都充满喜感，是近两年最讨喜的中小型作品之一。', '2023-06-28', 2023, '/images/covers/dave-the-diver.jpg', '/images/heroes/dave-the-diver.jpg', '#48A8CA', 28, 91, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);
INSERT INTO game (id, slug, title, title_zh, tagline, summary, description, release_date, release_year, cover_url, hero_url, accent_color, average_hours, popularity, featured, featured_rank) VALUES (24, 'inscryption', 'Inscryption', '邪恶冥刻', '你以为是打牌，其实牌桌在看着你。', 'Daniel Mullins 把卡牌构筑、密室逃脱与心理恐怖叠成一局不断变形的游戏，每当你以为摸清规则，它就换一张桌子。', '你被一个戴面具的陌生人关在小屋里，只能以生命为筹码和他打牌。卡牌会说话，图腾会成长，失败的人会被做成新的卡牌……牌桌上的规则看起来很清楚，直到你试图离开。

游戏不止有第一章的卡牌 Roguelike。每一章都会换一套规则、画风与叙事视角，同时把前文的线索悄悄连起来。

它是一场关于游戏本身、控制与自由的狡黠寓言。建议不要看攻略，直接坐下来发牌。', '2021-10-19', 2021, '/images/covers/inscryption.jpg', '/images/heroes/inscryption.jpg', '#E16243', 12, 90, 0, NULL) ON DUPLICATE KEY UPDATE title=VALUES(title), title_zh=VALUES(title_zh), tagline=VALUES(tagline), summary=VALUES(summary), description=VALUES(description), release_date=VALUES(release_date), release_year=VALUES(release_year), cover_url=VALUES(cover_url), hero_url=VALUES(hero_url), accent_color=VALUES(accent_color), average_hours=VALUES(average_hours), popularity=VALUES(popularity), featured=VALUES(featured), featured_rank=VALUES(featured_rank);

-- 4. 重置种子作品的关联行，再写入最新关系 -------------------------
DELETE FROM game_genre WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
DELETE FROM game_platform WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
DELETE FROM game_tag WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
DELETE FROM game_company WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
DELETE FROM game_creator WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
DELETE FROM game_score WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
DELETE FROM collection_game WHERE game_id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24);
INSERT INTO game_genre (game_id, genre_id) VALUES (1, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 2);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 4);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (1, 23);
INSERT INTO game_platform (game_id, platform_id) VALUES (1, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (1, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (1, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (1, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (1, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (1, 1, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (1, 2, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (1, 1, '游戏总监 / 制作人', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (1, 'METACRITIC', 94.0, 100, 63, 'PC', 'https://www.metacritic.com/game/elden-ring/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (1, 'IGN', 100.0, 100, 1, 'PC', 'https://www.ign.com/articles/elden-ring-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (2, 2);
INSERT INTO game_genre (game_id, genre_id) VALUES (2, 7);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 6);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 7);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 5);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 4);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 8);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 12);
INSERT INTO game_tag (game_id, tag_id) VALUES (2, 24);
INSERT INTO game_platform (game_id, platform_id) VALUES (2, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (2, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (2, 3);
INSERT INTO game_company (game_id, company_id, role) VALUES (2, 3, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (2, 3, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (2, 2, '创始人 / 游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (2, 'METACRITIC', 96.0, 100, 119, 'PC', 'https://www.metacritic.com/game/baldurs-gate-3/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (2, 'IGN', 100.0, 100, 1, 'PC', 'https://www.ign.com/articles/baldurs-gate-3-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (3, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (3, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (3, 9);
INSERT INTO game_tag (game_id, tag_id) VALUES (3, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (3, 11);
INSERT INTO game_tag (game_id, tag_id) VALUES (3, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (3, 23);
INSERT INTO game_platform (game_id, platform_id) VALUES (3, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (3, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (3, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (3, 4, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (3, 4, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (3, 3, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (3, 'METACRITIC', 93.0, 100, 49, 'PC', 'https://www.metacritic.com/game/red-dead-redemption-2/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (3, 'IGN', 100.0, 100, 1, 'PS4', 'https://www.ign.com/articles/2018/10/24/red-dead-redemption-2-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (4, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (4, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (4, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (4, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (4, 12);
INSERT INTO game_tag (game_id, tag_id) VALUES (4, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (4, 23);
INSERT INTO game_platform (game_id, platform_id) VALUES (4, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (4, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (4, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (4, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (4, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (4, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (4, 5, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (4, 6, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (4, 4, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (4, 'METACRITIC', 93.0, 100, 33, 'PC', 'https://www.metacritic.com/game/the-witcher-3-wild-hunt/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (4, 'IGN', 93.0, 100, 1, 'PC', 'https://www.ign.com/articles/2015/05/12/the-witcher-3-the-wild-hunt-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (5, 6);
INSERT INTO game_genre (game_id, genre_id) VALUES (5, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (5, 42);
INSERT INTO game_tag (game_id, tag_id) VALUES (5, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (5, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (5, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (5, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (5, 20);
INSERT INTO game_platform (game_id, platform_id) VALUES (5, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (5, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (5, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (5, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (5, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (5, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (5, 7, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (5, 7, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (5, 5, '创意总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (5, 'METACRITIC', 93.0, 100, 61, 'PC', 'https://www.metacritic.com/game/hades/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (5, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/hades-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (6, 5);
INSERT INTO game_genre (game_id, genre_id) VALUES (6, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (6, 15);
INSERT INTO game_tag (game_id, tag_id) VALUES (6, 16);
INSERT INTO game_tag (game_id, tag_id) VALUES (6, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (6, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (6, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (6, 23);
INSERT INTO game_platform (game_id, platform_id) VALUES (6, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (6, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (6, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (6, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (6, 8, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (6, 8, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (6, 6, '联合总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (6, 'METACRITIC', 87.0, 100, 27, 'PC', 'https://www.metacritic.com/game/hollow-knight/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (6, 'IGN', 94.0, 100, 1, 'PC', 'https://www.ign.com/articles/2018/06/22/hollow-knight-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (7, 5);
INSERT INTO game_tag (game_id, tag_id) VALUES (7, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (7, 17);
INSERT INTO game_tag (game_id, tag_id) VALUES (7, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (7, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (7, 46);
INSERT INTO game_tag (game_id, tag_id) VALUES (7, 20);
INSERT INTO game_platform (game_id, platform_id) VALUES (7, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (7, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (7, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (7, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (7, 9, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (7, 9, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (7, 7, '总监 / 程序', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (7, 'METACRITIC', 88.0, 100, 22, 'PC', 'https://www.metacritic.com/game/celeste/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (7, 'IGN', 100.0, 100, 1, 'PC', 'https://www.ign.com/articles/2018/01/25/celeste-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (8, 4);
INSERT INTO game_tag (game_id, tag_id) VALUES (8, 19);
INSERT INTO game_tag (game_id, tag_id) VALUES (8, 20);
INSERT INTO game_tag (game_id, tag_id) VALUES (8, 22);
INSERT INTO game_tag (game_id, tag_id) VALUES (8, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (8, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (8, 50);
INSERT INTO game_platform (game_id, platform_id) VALUES (8, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (8, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (8, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (8, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (8, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (8, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (8, 10, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (8, 11, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (8, 8, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (8, 'METACRITIC', 88.0, 100, 68, 'PC', 'https://www.metacritic.com/game/doom-eternal/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (8, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/doom-eternal-final-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (9, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (9, 2);
INSERT INTO game_tag (game_id, tag_id) VALUES (9, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (9, 45);
INSERT INTO game_tag (game_id, tag_id) VALUES (9, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (9, 18);
INSERT INTO game_platform (game_id, platform_id) VALUES (9, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (9, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (9, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (9, 1, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (9, 12, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (9, 1, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (9, 'METACRITIC', 88.0, 100, 27, 'PC', 'https://www.metacritic.com/game/sekiro-shadows-die-twice/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (9, 'IGN', 95.0, 100, 1, 'PC', 'https://www.ign.com/articles/2019/03/21/sekiro-shadows-die-twice-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (10, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (10, 43);
INSERT INTO game_tag (game_id, tag_id) VALUES (10, 13);
INSERT INTO game_tag (game_id, tag_id) VALUES (10, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (10, 44);
INSERT INTO game_tag (game_id, tag_id) VALUES (10, 18);
INSERT INTO game_platform (game_id, platform_id) VALUES (10, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (10, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (10, 3);
INSERT INTO game_company (game_id, company_id, role) VALUES (10, 13, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (10, 13, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (10, 9, '制作人 / 游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (10, 'METACRITIC', 81.0, 100, 94, 'PC', 'https://www.metacritic.com/game/black-myth-wukong/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (10, 'IGN', 80.0, 100, 1, 'PC', 'https://www.ign.com/articles/black-myth-wukong-review-pc', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (11, 6);
INSERT INTO game_genre (game_id, genre_id) VALUES (11, 7);
INSERT INTO game_tag (game_id, tag_id) VALUES (11, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (11, 17);
INSERT INTO game_tag (game_id, tag_id) VALUES (11, 38);
INSERT INTO game_tag (game_id, tag_id) VALUES (11, 51);
INSERT INTO game_tag (game_id, tag_id) VALUES (11, 20);
INSERT INTO game_platform (game_id, platform_id) VALUES (11, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (11, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (11, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (11, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (11, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (11, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (11, 14, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (11, 15, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (11, 10, '独立开发者', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (11, 'METACRITIC', 90.0, 100, 35, 'PC', 'https://www.metacritic.com/game/balatro/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (11, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/balatro-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (12, 5);
INSERT INTO game_genre (game_id, genre_id) VALUES (12, 8);
INSERT INTO game_tag (game_id, tag_id) VALUES (12, 15);
INSERT INTO game_tag (game_id, tag_id) VALUES (12, 17);
INSERT INTO game_tag (game_id, tag_id) VALUES (12, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (12, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (12, 40);
INSERT INTO game_tag (game_id, tag_id) VALUES (12, 13);
INSERT INTO game_platform (game_id, platform_id) VALUES (12, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (12, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (12, 4);
INSERT INTO game_company (game_id, company_id, role) VALUES (12, 16, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (12, 17, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (12, 11, '独立开发者', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (12, 'METACRITIC', 90.0, 100, 34, 'PC', 'https://www.metacritic.com/game/animal-well/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (12, 'IGN', 90.0, 100, 1, 'PS5', 'https://www.ign.com/articles/animal-well-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (13, 2);
INSERT INTO game_tag (game_id, tag_id) VALUES (13, 6);
INSERT INTO game_tag (game_id, tag_id) VALUES (13, 8);
INSERT INTO game_tag (game_id, tag_id) VALUES (13, 24);
INSERT INTO game_tag (game_id, tag_id) VALUES (13, 25);
INSERT INTO game_tag (game_id, tag_id) VALUES (13, 26);
INSERT INTO game_tag (game_id, tag_id) VALUES (13, 10);
INSERT INTO game_platform (game_id, platform_id) VALUES (13, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (13, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (13, 3);
INSERT INTO game_company (game_id, company_id, role) VALUES (13, 18, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (13, 19, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (13, 12, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (13, 'METACRITIC', 92.0, 100, 39, 'PC', 'https://www.metacritic.com/game/metaphor-refantazio/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (13, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/metaphor-refantazio-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (14, 5);
INSERT INTO game_genre (game_id, genre_id) VALUES (14, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (14, 4);
INSERT INTO game_tag (game_id, tag_id) VALUES (14, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (14, 46);
INSERT INTO game_tag (game_id, tag_id) VALUES (14, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (14, 18);
INSERT INTO game_platform (game_id, platform_id) VALUES (14, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (14, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (14, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (14, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (14, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (14, 20, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (14, 21, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (14, 13, '创始人 / 游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (14, 'METACRITIC', 89.0, 100, 21, 'PC', 'https://www.metacritic.com/game/it-takes-two/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (14, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/it-takes-two-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (15, 2);
INSERT INTO game_tag (game_id, tag_id) VALUES (15, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (15, 27);
INSERT INTO game_tag (game_id, tag_id) VALUES (15, 28);
INSERT INTO game_tag (game_id, tag_id) VALUES (15, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (15, 12);
INSERT INTO game_tag (game_id, tag_id) VALUES (15, 40);
INSERT INTO game_platform (game_id, platform_id) VALUES (15, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (15, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (15, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (15, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (15, 5);
INSERT INTO game_platform (game_id, platform_id) VALUES (15, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (15, 22, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (15, 22, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (15, 14, '主创 / 编剧', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (15, 'METACRITIC', 97.0, 100, 12, 'PC', 'https://www.metacritic.com/game/disco-elysium-the-final-cut/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (15, 'IGN', 100.0, 100, 1, 'PC', 'https://www.ign.com/articles/disco-elysium-the-final-cut-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (16, 5);
INSERT INTO game_genre (game_id, genre_id) VALUES (16, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (16, 15);
INSERT INTO game_tag (game_id, tag_id) VALUES (16, 16);
INSERT INTO game_tag (game_id, tag_id) VALUES (16, 46);
INSERT INTO game_tag (game_id, tag_id) VALUES (16, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (16, 47);
INSERT INTO game_tag (game_id, tag_id) VALUES (16, 23);
INSERT INTO game_platform (game_id, platform_id) VALUES (16, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (16, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (16, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (16, 6);
INSERT INTO game_company (game_id, company_id, role) VALUES (16, 23, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (16, 24, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (16, 15, '创意总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (16, 'METACRITIC', 88.0, 100, 46, 'PC', 'https://www.metacritic.com/game/ori-and-the-will-of-the-wisps/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (16, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/ori-and-the-will-of-the-wisps-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (17, 2);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 6);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 8);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 48);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 24);
INSERT INTO game_tag (game_id, tag_id) VALUES (17, 47);
INSERT INTO game_platform (game_id, platform_id) VALUES (17, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (17, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (17, 3);
INSERT INTO game_company (game_id, company_id, role) VALUES (17, 25, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (17, 26, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (17, 16, '创始人 / 游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (17, 'METACRITIC', 91.0, 100, 60, 'PC', 'https://www.metacritic.com/game/clair-obscur-expedition-33/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (17, 'IGN', 90.0, 100, 1, 'PS5', 'https://www.ign.com/articles/clair-obscur-expedition-33-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (18, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (18, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (18, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (18, 29);
INSERT INTO game_tag (game_id, tag_id) VALUES (18, 30);
INSERT INTO game_tag (game_id, tag_id) VALUES (18, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (18, 13);
INSERT INTO game_platform (game_id, platform_id) VALUES (18, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (18, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (18, 5);
INSERT INTO game_company (game_id, company_id, role) VALUES (18, 27, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (18, 28, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (18, 17, '创意总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (18, 'METACRITIC', 93.0, 100, 68, 'PC', 'https://www.metacritic.com/game/god-of-war/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (18, 'IGN', 100.0, 100, 1, 'PS4', 'http://www.ign.com/articles/2018/04/12/god-of-war-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (19, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (19, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (19, 31);
INSERT INTO game_tag (game_id, tag_id) VALUES (19, 32);
INSERT INTO game_tag (game_id, tag_id) VALUES (19, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (19, 18);
INSERT INTO game_platform (game_id, platform_id) VALUES (19, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (19, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (19, 5);
INSERT INTO game_company (game_id, company_id, role) VALUES (19, 29, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (19, 28, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (19, 18, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (19, 'METACRITIC', 89.0, 100, 35, 'PC', 'https://www.metacritic.com/game/ghost-of-tsushima-directors-cut/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (19, 'IGN', 90.0, 100, 1, 'PS4', 'https://www.ign.com/articles/ghost-of-tsushima-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (20, 1);
INSERT INTO game_genre (game_id, genre_id) VALUES (20, 4);
INSERT INTO game_tag (game_id, tag_id) VALUES (20, 1);
INSERT INTO game_tag (game_id, tag_id) VALUES (20, 21);
INSERT INTO game_tag (game_id, tag_id) VALUES (20, 22);
INSERT INTO game_tag (game_id, tag_id) VALUES (20, 10);
INSERT INTO game_tag (game_id, tag_id) VALUES (20, 12);
INSERT INTO game_tag (game_id, tag_id) VALUES (20, 19);
INSERT INTO game_platform (game_id, platform_id) VALUES (20, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (20, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (20, 3);
INSERT INTO game_company (game_id, company_id, role) VALUES (20, 5, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (20, 6, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (20, 19, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (20, 'METACRITIC', 86.0, 100, 106, 'PC', 'https://www.metacritic.com/game/cyberpunk-2077/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (20, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/cyberpunk-2077-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (21, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (21, 33);
INSERT INTO game_tag (game_id, tag_id) VALUES (21, 34);
INSERT INTO game_tag (game_id, tag_id) VALUES (21, 23);
INSERT INTO game_tag (game_id, tag_id) VALUES (21, 20);
INSERT INTO game_tag (game_id, tag_id) VALUES (21, 46);
INSERT INTO game_platform (game_id, platform_id) VALUES (21, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (21, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (21, 3);
INSERT INTO game_company (game_id, company_id, role) VALUES (21, 30, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (21, 11, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (21, 20, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (21, 'METACRITIC', 90.0, 100, 37, 'PC', 'https://www.metacritic.com/game/hi-fi-rush/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (21, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/hi-fi-rush-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (22, 8);
INSERT INTO game_genre (game_id, genre_id) VALUES (22, 3);
INSERT INTO game_tag (game_id, tag_id) VALUES (22, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (22, 35);
INSERT INTO game_tag (game_id, tag_id) VALUES (22, 18);
INSERT INTO game_tag (game_id, tag_id) VALUES (22, 22);
INSERT INTO game_tag (game_id, tag_id) VALUES (22, 40);
INSERT INTO game_platform (game_id, platform_id) VALUES (22, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (22, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (22, 3);
INSERT INTO game_platform (game_id, platform_id) VALUES (22, 4);
INSERT INTO game_company (game_id, company_id, role) VALUES (22, 31, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (22, 32, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (22, 21, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (22, 'METACRITIC', 88.0, 100, 43, 'PC', 'https://www.metacritic.com/game/cocoon/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (22, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/cocoon-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (23, 3);
INSERT INTO game_genre (game_id, genre_id) VALUES (23, 7);
INSERT INTO game_tag (game_id, tag_id) VALUES (23, 17);
INSERT INTO game_tag (game_id, tag_id) VALUES (23, 36);
INSERT INTO game_tag (game_id, tag_id) VALUES (23, 37);
INSERT INTO game_tag (game_id, tag_id) VALUES (23, 49);
INSERT INTO game_tag (game_id, tag_id) VALUES (23, 14);
INSERT INTO game_tag (game_id, tag_id) VALUES (23, 18);
INSERT INTO game_platform (game_id, platform_id) VALUES (23, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (23, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (23, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (23, 5);
INSERT INTO game_company (game_id, company_id, role) VALUES (23, 33, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (23, 33, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (23, 22, '游戏总监', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (23, 'METACRITIC', 90.0, 100, 46, 'PC', 'https://www.metacritic.com/game/dave-the-diver/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (23, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/dave-the-diver-review', '2026-12-26');
INSERT INTO game_genre (game_id, genre_id) VALUES (24, 7);
INSERT INTO game_genre (game_id, genre_id) VALUES (24, 8);
INSERT INTO game_genre (game_id, genre_id) VALUES (24, 6);
INSERT INTO game_tag (game_id, tag_id) VALUES (24, 38);
INSERT INTO game_tag (game_id, tag_id) VALUES (24, 51);
INSERT INTO game_tag (game_id, tag_id) VALUES (24, 39);
INSERT INTO game_tag (game_id, tag_id) VALUES (24, 40);
INSERT INTO game_tag (game_id, tag_id) VALUES (24, 41);
INSERT INTO game_tag (game_id, tag_id) VALUES (24, 14);
INSERT INTO game_platform (game_id, platform_id) VALUES (24, 1);
INSERT INTO game_platform (game_id, platform_id) VALUES (24, 2);
INSERT INTO game_platform (game_id, platform_id) VALUES (24, 4);
INSERT INTO game_platform (game_id, platform_id) VALUES (24, 5);
INSERT INTO game_company (game_id, company_id, role) VALUES (24, 34, 'DEVELOPER');
INSERT INTO game_company (game_id, company_id, role) VALUES (24, 35, 'PUBLISHER');
INSERT INTO game_creator (game_id, creator_id, role_label, display_order) VALUES (24, 23, '设计 / 编剧', 0);
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (24, 'METACRITIC', 85.0, 100, 54, 'PC', 'https://www.metacritic.com/game/inscryption/critic-reviews/?platform=pc', '2026-12-26');
INSERT INTO game_score (game_id, source_code, score, scale, review_count, platform_label, source_url, score_date) VALUES (24, 'IGN', 90.0, 100, 1, 'PC', 'https://www.ign.com/articles/inscryption-review', '2026-12-26');

-- 5. 编辑主题片单 -------------------------------------------------
INSERT INTO editorial_collection (id, slug, title, subtitle, description, accent_color, display_order) VALUES (1, 'worlds-less-travelled', '去没人去过的地方', '四段值得迷路的远方', '从交界地的黄金树到一口深不见底的井，把周末交给一张没有任务标记的地图。', '#D8FF3E', 1) ON DUPLICATE KEY UPDATE title=VALUES(title), subtitle=VALUES(subtitle), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO editorial_collection (id, slug, title, subtitle, description, accent_color, display_order) VALUES (2, 'stories-that-stay', '后劲很大的故事', '关掉屏幕以后，还会想起他们', '关于选择、告别与和解。四部把叙事当作核心玩法的作品，适合留一个完整的夜晚。', '#FF7D6B', 2) ON DUPLICATE KEY UPDATE title=VALUES(title), subtitle=VALUES(subtitle), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
INSERT INTO editorial_collection (id, slug, title, subtitle, description, accent_color, display_order) VALUES (3, 'one-more-run', '再开一局，就一局', '低门槛、高上限的时间黑洞', '卡牌、刀剑与不肯停下的手。适合睡前打开，然后不小心玩到天亮。', '#EFE25A', 3) ON DUPLICATE KEY UPDATE title=VALUES(title), subtitle=VALUES(subtitle), description=VALUES(description), accent_color=VALUES(accent_color), display_order=VALUES(display_order);
DELETE FROM collection_game WHERE collection_id BETWEEN 1 AND 3;
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (1, 1, 1, '先别管主线，朝着那棵树走。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (1, 12, 2, '把每一件玩具都试一遍。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (1, 22, 3, '走进球里的世界。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (1, 16, 4, '在尼文的森林里迷路。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (2, 15, 1, '一场和自己的漫长对话。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (2, 2, 2, '每一个选择都算数。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (2, 3, 3, '西部时代的最后挽歌。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (2, 7, 4, '攀登，也是与自己和解。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (3, 5, 1, '死一次，听一段新故事。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (3, 11, 2, '小丑牌会带你到天亮。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (3, 24, 3, '别相信这张牌桌。');
INSERT INTO collection_game (collection_id, game_id, display_order, note) VALUES (3, 8, 4, '下一把，打得更快一点。');

-- 6. FRAME RADIO · CC BY 4.0 氛围音乐 --------------------------------------
-- 来源：FreeVibeVault（https://freevibevault.com）。全部曲目以 CC BY 4.0 发布；
-- 站内保存未改动的 MP3 与封面，完整署名保存在 attribution 中，供播放器与版权面板展示。
INSERT INTO music_track (id, slug, title, artist, vibe, description, instruments, audio_url, cover_url, duration_seconds, bpm, musical_key, license_code, license_url, source_url, attribution, released_at, display_order, active) VALUES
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

-- 校验：应为 24 部作品、48 行评分、48 行公司关系、24 行主创关系、4 首电台曲目。
SELECT (SELECT COUNT(*) FROM game) AS games, (SELECT COUNT(*) FROM game_score) AS scores, (SELECT COUNT(*) FROM game_company) AS company_links, (SELECT COUNT(*) FROM game_creator) AS creator_links, (SELECT COUNT(*) FROM music_track WHERE active = 1) AS music_tracks;
