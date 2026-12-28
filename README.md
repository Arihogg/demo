# FRAME 帧评 · 游戏资料库

> 好游戏，不止一个分数。

FRAME 是一座为游戏建立的编辑档案。它把 **Metacritic** 与 **IGN** 的媒体评分并排呈现，允许按 **类型、开发商、发行商、制作人 / 主创、平台、年份、最低评分** 交叉筛选，并用更接近游戏杂志、而不是后台管理系统的视觉语言把资料展示出来。

当前版本在「游戏资料库」之上，又加入了 **FRAME RADIO 常驻音乐播放器**、**无刷新异步导航（PJAX / History API + View Transitions）**，以及 **账号注册 / 登录、玩家评分与评论、管理员后台**。正在播放的音乐不会因为站内换页、筛选、分页或浏览器前进后退而中断；玩家评分和评论来自真实的注册用户，管理员可以管理游戏、用户与评论。

## 一眼看成品

| 首页 · 本周封面 | 游戏库 · 多条件筛选 |
| --- | --- |
| ![FRAME 首页](docs/screenshots/home-desktop.png) | ![FRAME 游戏库](docs/screenshots/library-desktop.png) |

| 游戏详情 · 评分与主创档案 | 手机端 · 无横向溢出 |
| --- | --- |
| ![FRAME 详情页](docs/screenshots/detail-desktop.png) | ![FRAME 手机端游戏库](docs/screenshots/library-mobile.png) |

| FRAME RADIO · 常驻音乐浮标 | 展开队列 · 切歌与 CC BY 署名 |
| --- | --- |
| ![播放中的 FRAME RADIO](docs/screenshots/music-player.png) | ![FRAME RADIO 播放队列](docs/screenshots/music-queue.png) |

设计关键词：瑞士编辑排版、超大字号、硬边平面色块、油墨感米白纸张、酸性荧光绿与钴蓝撞色、本地真实游戏封面、Bebas Neue 数字、Instrument Serif 斜体点缀。全部图标与视觉组件为本站手写，不依赖 Bootstrap、Tailwind 或任何 UI 模板。

## 当前已实现

### 异步导航与常驻音乐（本轮新增）

- **无刷新换页**：点站内链接、点筛选、提交页内搜索、改排序、翻页、点已选标签时，`frame.js` 用 `fetch` 取回下一张完整 HTML，只替换 `<main>`，页头、页脚、音频元素与播放队列完全不动。
- **History API**：`pushState` 记录浏览历史，`popstate` 处理浏览器前进 / 后退；后退还能恢复离开前的滚动位置。刷新页面或在地址栏直接打开时，仍然走 Thymeleaf 服务端渲染，没启用 JS 时也能正常使用。
- **预取加速**：鼠标停留在链接上（或键盘聚焦）约 90ms 后，在后台预取下一张页面的 HTML，最多缓存 8 页、15 秒内有效；点击时常常已经准备好。顶部有细进度条，页面有 `aria-live` 播报与“加载失败回退普通导航”的保险。
- **View Transitions**：支持的浏览器会在替换 `<main>` 时做一次很轻的淡入，`prefers-reduced-motion: reduce` 时自动关闭。
- **FRAME RADIO 播放器**：右下角常驻浮标，显示曲名、作者与中文氛围注脚；支持播放 / 暂停、上一首、下一首、进度拖动、静音、自动连播、随机起点恢复（同一标签页 `sessionStorage`）与系统媒体控制（Media Session API）。
- **完整播放队列与版权面板**：点封面或队列按钮展开，4 首曲目可切换；展开“完整署名文本”能看到每首歌的 CC BY 4.0 attribution、原始发布页与许可证链接。
- **4 首真实 CC BY 4.0 背景音乐**：FreeVibeVault 的钢琴 / 爵士 / 大提琴 / 长笛 / 尼龙弦 / 钢片琴曲目，全部下载到站内 `static/audio`，不依赖外站热链或第三方播放器。逐首署名见 [docs/MUSIC_CREDITS.md](docs/MUSIC_CREDITS.md)。
- **为什么换页不断**：`<audio>` 位于所有页面共享的 `<aside id="frame-player">` 中，在 `<main>` 之外；换页只替换 main，音频 DOM 节点不重建，所以播放进度天然连续。页面真实刷新 / 关闭标签仍会重新加载，这是浏览器行为，不是功能缺陷。

### 账号、玩家评分与评论（本轮新增）

- **注册 / 登录 / 退出**：Spring Security 表单登录，密码使用 BCrypt 哈希；登录后页头显示用户名和退出按钮，退出使用带 CSRF 的 POST。
- **玩家评分**：登录用户在详情页为游戏提交 1–10 分；每个账号每部游戏只保留一条评分，重复提交会覆盖。详情页展示平均分、评分人数和当前用户自己的评分。一级评论在时间右侧显示作者对本游戏的评分，没有评分则显示“暂未评分”；回复不显示评分。
- **玩家评论与楼中楼**：登录用户可以发表最多 1000 字的评论，也可以回复一级评论或其中任意一条回复。一级评论每页 10 条，默认按自身点赞数与发布时间进行热度排序，也可切换为最新优先；每个楼层折叠时展示前 3 条回复，展开后按时间正序、每页 10 条。回复某条回复时显示“回复 @用户”，但仍归属于同一个楼层；作者只能删除自己的评论，删除一级评论会同时删除该楼层的回复。
- **评论点赞**：一级评论和回复都可以点赞，再次点击取消；每个用户对每条评论最多保留一条点赞记录。不能给自己的评论点赞，页面会提示“不能给自己点赞”。回复点赞不会计入一级评论，也不影响一级评论排序。
- **安全边界**：资料浏览、音乐和原有只读 API 保持匿名可访问；所有 `POST /games/**` 与 `POST /api/**` 需要登录，CSRF 默认开启。REST API 只新增了社区只读接口，没有开放 JSON 写接口。
- **社区数据独立**：玩家评分保存在 `user_rating`，评论保存在 `user_comment`，点赞保存在 `comment_like`，不写进媒体评分表 `game_score`，不混淆数据口径。

### 管理员后台（本轮新增）

- **角色区分**：`app_user.role` 分为 `USER` 和 `ADMIN`；`/admin/**` 只允许管理员访问，普通用户访问返回自定义 403 页面。
- **初始管理员**：默认账号为 `admin` / `Admin@123456`，启动时账号不存在会自动创建；可用 `ADMIN_USERNAME`、`ADMIN_PASSWORD` 覆盖。同名账号已存在时不会重置密码，也不会把普通用户自动提权。默认密码仅用于本地演示，公开部署前必须修改。
- **游戏 CRUD**：`/admin/games` 支持新增、编辑、删除；表单可维护游戏基础字段、类型、平台、标签、开发商、发行商、主创以及 Metacritic / IGN 评分。
- **用户管理**：`/admin/users` 支持查看用户、修改角色、启用 / 禁用账号；禁止管理员修改自己、禁用自己或移除最后一个管理员。
- **评论管理**：`/admin/comments` 可查看全部玩家评论并删除任意评论。
- **删除保护**：删除游戏会级联删除该游戏的媒体评分、玩家评分和评论，页面会二次确认。

### 页面

- **首页 `/`**
  - 本期编辑封面：光与影：33号远征队，带 Metacritic 91 / IGN 9.0 独立评分票据
  - 本周焦点 3 部（MUST PLAY 卡片）
  - Metacritic 高分榜 TOP 8：MC、IGN 分列，不合成“神秘总分”
  - 8 个彩色类型入口，直接进入对应的筛选结果
  - 最近收录 4 部、3 张手写编辑片单
  - 评分方法说明、数据来源披露、全站页脚
- **游戏库 `/games`**
  - 关键词搜索：中文名、英文名、简介、标签、类型名、厂商名、主创名
  - 侧栏筛选：类型单选、开发商、发行商、制作人 / 主创、平台、年份、Metacritic 最低分、IGN 最低分
  - 8 个条件可以任意组合（例如「FromSoftware + 动作冒险」只剩《只狼》）
  - 5 种排序：综合推荐、MC 从高到低、IGN 从高到低、最新发售、名称 A–Z
  - 服务端分页，每页 12 部，可切换每页 6–24 部（通过 `size` 参数）
  - 已选条件标签，可单独移除；移除一个条件会保留其余条件与排序
  - 空结果状态、加载状态、桌面 / 手机两套筛选布局
- **游戏详情 `/games/{slug}`**
  - 沉浸式头图 + 600×900 本地封面
  - 双来源评分面板：数值、满分、评测平台、评测家数、来源外链、快照日期
  - 三段编辑简介、标签、主创身份、开发商、发行商、平台
  - 点击标签 / 厂商 / 主创 / 类型都能回到已筛选的游戏库
  - 玩家评分面板：平均分、评分人数、我的评分与评分提交表单
  - 玩家评论区：一级评论分页、回复与回复分页、展开 / 收起楼层、删除自己的评论
  - 相似游戏推荐：先看共享类型数量，再看共享标签与热度
- **登录 `/login`、注册 `/register`**：注册后回到登录页；登录后回到原来浏览的页面，支持安全站内跳转校验
- **管理后台 `/admin`**
  - `/admin/games`：游戏列表、新增、编辑、删除
  - `/admin/users`：角色修改、启用 / 禁用
  - `/admin/comments`：查看全部评论、删除任意评论
- **自定义 404 / 500 / 403 页面**，不向访问者暴露 Java 堆栈
- **REST API**：页面与 API 共用同一套 Service / Mapper，规则不分叉

### 后端 / 数据

- Controller → Service → Mapper（MyBatis 接口 + XML）清晰分层，无 `@Controller` 里写 SQL 的情况
- `GameFilter` 统一清洗页面和 API 的查询参数，排序字段用白名单，避免 ORDER BY 注入
- 列表查询没有 N+1：1 次 COUNT + 1 次分页主查询 + 6 次 `IN (...)` 批量关联查询，查询次数不随卡片数增加
- 所有外键关联、筛选列、排序列均建索引；HikariCP 连接池
- Thymeleaf 服务端渲染首屏 + 原生 JS 渐进增强（无 JS 时导航、表单、链接仍可用）
- 封面 / 头图 / 字体全部本地静态资源，不依赖外站热链
- 图片与字体 30 天强缓存，HTML/CSS/JS `must-revalidate`，开启响应压缩
- 音频 / 封面也站内缓存，音频通过 Spring 静态资源处理器支持 `Range` 请求（`206 Partial Content`）
- Spring Security 负责会话认证、BCrypt 密码哈希、表单登录、角色权限与 CSRF 防护
- `ROLE_USER` / `ROLE_ADMIN` 角色体系；管理后台与普通用户操作隔离
- `GameFilter`、分页钳制、组合筛选、评分排序、详情装配、电台曲目与授权字段、用户注册、评分、评论、回复、点赞与评论排序、管理员角色与游戏校验等 46 个 JUnit 测试（其中 9 个集成测试依赖已初始化的 MySQL）

### 基础数据

| 内容 | 数量 |
| --- | ---: |
| 游戏 | 24 |
| 评分记录（MC + IGN 各一行） | 48 |
| 收录的 Metacritic 媒体评测（`review_count` 汇总） | 1,199 |
| 游戏类型 | 8 |
| 平台 | 6 |
| 玩法 / 题材标签 | 51 |
| 公司（开发商 / 发行商共用实体） | 35 |
| 主创 / 制作人 / 总监 | 23 |
| 编辑主题片单 | 3（共 12 条收录） |
| FRAME RADIO 背景音乐（CC BY 4.0） | 4 |
| 注册用户 | 初始 0（通过 `/register` 创建；管理员由环境变量引导创建） |
| 玩家评分 / 玩家评论 | 初始 0（运行时写入） |

游戏覆盖 2015–2025 年的动作角色扮演、角色扮演、动作冒险、第一人称射击、平台跳跃、Roguelike、策略卡牌、解谜探索等方向，既有《艾尔登法环》《博德之门 3》《荒野大镖客：救赎 2》，也有《动物井》《茧》《小丑牌》《邪恶冥刻》等独立作品，方便演示不同条件组合。

## 运行项目

### 0. 环境

- JDK 17 或更高（本项目在 JDK 26 上通过编译和测试）
- Maven 3.9+（项目自带 `mvnw.cmd`，也可以直接用已安装的 Maven）
- MySQL 8.0+（本机已装 MySQL 客户端；当前开发库在 `192.168.31.129:3306`，默认账号 `root / root`，数据库名 `gameatlas`）
- 无需 Node.js 构建：前端是原生 CSS、JS、Thymeleaf 模板和本地字体文件

### 1. 初始化数据库

在项目根目录执行（Windows PowerShell）：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-database.ps1
```

脚本会：

1. 执行 `database/schema.sql`：创建 `gameatlas` 数据库与所有表、索引、外键；
2. 执行 `database/seed.sql`：导入 24 部游戏及其类型、平台、标签、公司、主创、双来源评分和编辑片单，以及 FRAME RADIO 的 4 首曲目与授权署名。

脚本是幂等的：重复执行会更新种子资料，**不会删除你后来自己加进去、且不在种子列表中的游戏**。脚本默认与 `application.properties` 使用相同数据库连接，也可用环境变量覆盖（见下一节）。

如果数据库已经初始化过，只想补充 `app_user`、`user_rating`、`user_comment`、`comment_like` 表或旧库缺失的回复字段，可以只执行建表脚本，不重跑种子数据：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-database.ps1 -SchemaOnly
```

如果你更习惯 Navicat / MySQL Workbench：先执行 `database/schema.sql`，再执行 `database/seed.sql`。两个文件都是 UTF-8，请确保连接编码是 `utf8mb4`。`schema.sql` 里的建表语句都是 `CREATE TABLE IF NOT EXISTS`，可以安全地单独重复执行。

### 已有旧数据库？只补音乐这一张表

如果组员本地已经有旧版 `gameatlas`（游戏资料页面能打开），但新版播放器提示“电台暂时离线”，说明本地数据库缺少 `music_track` 表。**只需要执行一个增量 SQL 文件**：

[database/music_player_patch.sql](database/music_player_patch.sql)

- 会创建 `music_track` 表（如果已存在则保持表结构）并写入 / 更新 4 首 FreeVibeVault 曲目与完整 CC BY 4.0 署名；
- **不会**修改或清空 `game`、`game_score` 等已有游戏资料；
- 可重复执行，不影响后来自己添加的其它表或曲目。

在 Navicat / DataGrip / MySQL Workbench 中连接到本地 `gameatlas` 后执行这个文件即可；也可以命令行：

```powershell
cmd /c "mysql -h 127.0.0.1 -u root -p --default-character-set=utf8mb4 < database\music_player_patch.sql"
```

执行完成后应看到 4 行曲目、`active_music_tracks = 4`。重启应用后打开首页，右下角播放器应能正常加载；也可以直接访问 `http://localhost:8080/api/v1/music/tracks` 验证返回 `"success": true` 且 `data` 有 4 条。

如果缺的是登录/管理员相关的表（`app_user`、`user_rating`、`user_comment`），使用上面的 `scripts/init-database.ps1 -SchemaOnly` 或单独执行 `database/schema.sql` 即可；如果数据库是全新的（连 `game` 表也没有），请使用完整的 `schema.sql + seed.sql`。

### 2. 启动

#### 方式一：在 IntelliJ IDEA 里直接按运行按钮（日常开发推荐）

数据库初始化过之后，不需要敲任何启动命令：

1. 用 IDEA 以 Maven 项目打开项目根目录，等右下角的 Maven 依赖导入完成；
2. 打开 [FrameApplication.java](src/main/java/com/example/demo/FrameApplication.java)；
3. 点击 `main` 方法左边的绿色 ▶，选择 **Run 'FrameApplication.main()'**；
4. 控制台出现 `Started FrameApplication` 后，打开 **http://localhost:8080**。

如果 IDEA 没有自动显示运行按钮：在 Run Configurations 里新建一个 **Application** 配置，Main class 填 `com.example.demo.FrameApplication`，Classpath 选择当前模块，Working directory 选项目根目录。JDK 用 17 或更高版本即可。

`mvn spring-boot:run` 和 `java -jar` 只是另外两种启动方式：前者适合习惯终端的人，后者适合打包部署，或者在没有 IDEA 的环境里运行。IDEA 的绿色三角最后执行的也是 `FrameApplication.main()`。

#### 方式二：命令行 / 打包运行

```powershell
mvn spring-boot:run
```

或者打包后运行：

```powershell
mvn clean package -DskipTests
java -jar .\target\frame-game-atlas-0.0.1-SNAPSHOT.jar
```

打开：**http://localhost:8080**

如果 8080 被占用，可以临时换端口。IDEA 里可以在 Run Configuration 的 Environment variables 中设置 `SERVER_PORT=8081`；命令行则是：

```powershell
$env:SERVER_PORT = "8081"
mvn spring-boot:run
```

### 3. 数据库配置

`src/main/resources/application.properties`：

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://192.168.31.129:3306/gameatlas?useUnicode=true&characterEncoding=UTF-8&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
server.port=${SERVER_PORT:8080}
```

部署或换库时**只需要设置环境变量**，不要改 Java 代码：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | 上面那条 JDBC URL | 完整 JDBC 地址 |
| `DB_USERNAME` | `root` | 数据库用户 |
| `DB_PASSWORD` | `root` | 数据库密码 |
| `SERVER_PORT` | `8080` | HTTP 端口 |
| `THYMELEAF_CACHE` | `true` | 开发模板时可设为 `false` |
| `ADMIN_USERNAME` | `admin` | 初始管理员用户名 |
| `ADMIN_PASSWORD` | `Admin@123456` | 初始管理员密码，需满足至少 6 位、UTF-8 编码不超过 72 字节 |

默认管理员：

```text
用户名：admin
密码：  Admin@123456
```

公开部署前请通过环境变量修改密码：

```powershell
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "你自己的强密码"
```

启动项目后，如果默认 `admin` 不存在会自动创建；如果用户名已存在但不是 `ADMIN`，系统只记录警告，不会自动提权。默认密码只适合本地演示。

> 注意：原来的教程 `empdb` 数据库和 `emp` / `dept` 表完全没有改动；新站使用独立数据库 `gameatlas`。

## 代码地图：三层分别在哪

```text
src/main/java/com/example/demo/
├── FrameApplication.java          启动类
├── controller/                    Controller 层：只做 HTTP 参数 / 视图模型 / 状态码
│   ├── PageController.java        /、/games、/games/{slug}
│   ├── AuthController.java        /login、/register
│   ├── GameInteractionController.java  评分、评论、删除评论的 POST 接口
│   ├── AdminController.java       /admin、/admin/users、/admin/comments
│   ├── AdminGameController.java   /admin/games 游戏增删改查
│   ├── GameApiController.java     /api/v1/games、/filters、/home、/community
│   ├── MusicApiController.java    /api/v1/music/tracks
│   ├── PageExceptionHandler.java  页面 404 / 500
│   └── ApiExceptionHandler.java   JSON 404 / 500
├── service/                       Service 层：业务规则、事务、批量装配
│   ├── GameService.java           搜索、分页、详情、相似推荐
│   ├── CatalogService.java        首页、片单、筛选项
│   ├── MusicService.java          播放列表与授权数据
│   ├── UserService.java           注册、密码哈希、角色与 Spring Security 用户加载
│   ├── RatingService.java         玩家评分与均值
│   ├── CommentService.java        玩家评论、评论归属校验与后台删除
│   └── AdminGameService.java      管理后台游戏增删改查与关联装配
├── mapper/                        Mapper 层：MyBatis 接口，SQL 在 resources/mapper/*.xml
│   ├── GameMapper.java
│   ├── CatalogMapper.java
│   ├── MusicMapper.java
│   ├── UserMapper.java
│   ├── RatingMapper.java
│   ├── CommentMapper.java
│   └── AdminGameMapper.java       后台游戏、关联数据和评分写入
├── model/                         数据库行 / 查询条件（Game、Genre、Score、GameFilter、AppUser…）
├── dto/                           页面 / API 的出参对象（GameView、RatingSummary、CommentView、AdminGameForm…）
├── config/WebConfig.java          图片、字体与音频缓存策略
├── config/SecurityConfig.java     Spring Security 登录、权限与 CSRF 配置
├── config/AdminBootstrap.java     创建默认管理员（可用 ADMIN_USERNAME / ADMIN_PASSWORD 覆盖）
├── config/CurrentUserAdvice.java  给页面注入当前用户、isAdmin 和登录后返回地址
├── util/RedirectUtils.java        站内跳转安全校验
└── exception/                     GameNotFoundException

src/main/resources/
├── mapper/GameMapper.xml          动态筛选、白名单排序、分页、批量关联查询
├── mapper/CatalogMapper.xml       聚合统计、筛选选项、片单
├── mapper/MusicMapper.xml         启用中的电台曲目
├── mapper/UserMapper.xml          注册用户查询、角色与启用状态更新
├── mapper/RatingMapper.xml        玩家评分查询、汇总与 upsert
├── mapper/CommentMapper.xml       玩家评论查询、归属删除与后台删除
├── mapper/AdminGameMapper.xml     后台游戏主表、关系和评分的写入 SQL
├── templates/                     Thymeleaf 页面与可复用片段（含 login.html、register.html、admin/）
├── static/css/frame.css           全站设计系统（含响应式）
├── static/js/frame.js             SPA 式异步导航、History、预取、移动导航、表单
├── static/js/player.js            常驻播放器、队列、版权、Media Session
├── static/audio/                  4 首本地 MP3（FreeVibeVault / CC BY 4.0）
├── static/images/                 24 张游戏封面、24 张头图、4 张音乐封面、SVG 图标
└── static/fonts/                  Noto Sans SC、Archivo、Bebas Neue、Instrument Serif

database/
├── schema.sql                     建库建表（含索引、外键、字段中文注释）
├── seed.sql                       24 部游戏 + 4 首电台曲目与完整署名
└── music_player_patch.sql         已有旧库专用：只补 music_track 与 4 首曲目（幂等、不动游戏数据）

docs/
├── ARCHITECTURE.md                Service ↔ DTO 数据流图解（C4 / UML 时序 / 类图 / 装配图）
├── diagrams/                      Mermaid 图源与 SVG / PNG 导出
├── MUSIC_CREDITS.md               CC BY 4.0 逐首署名、许可与来源核查
├── screenshots/                   桌面 / 手机端效果截图
└── licenses/                      4 套站内字体的 SIL OFL 许可证

scripts/init-database.ps1          一键初始化 / 更新数据库
```

> 想看「Service 怎么把 `List<Game>` 装配成 `PageResult<GameView>`、页面和 API 又是怎么复用这些 DTO 的」，可以配合 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) 阅读：里面有 C4 风格组件图、UML 时序图、DTO 类图和运行时装配图。

### 一个列表请求是怎么走的

以 `GET /games?genre=rpg&developer=larian-studios&sort=mc_desc&page=1` 为例：

1. **PageController** 收到参数 → `GameFilter.from(params)`：去空格、校验数字、排序只接受白名单值、分页大小限制在 6–24；
2. **GameService.search**：先执行 `gameMapper.count(safeFilter)` 查询总数，再把越界页码钳到最后一页，按 `(page - 1) * size` 查当前页；
3. **GameMapper** 执行 `findPage`，MyBatis XML 的 `<sql id="GameFilters">` 用 `EXISTS` 处理多对多筛选，`<choose>` 选固定排序 SQL，`LIMIT/OFFSET` 分页；
4. 拿到当前页的 12 个 `gameId` 后，`GameService.toViews` 一次发 6 条 `IN (...)` 查询，把类型、公司、主创、平台、标签、评分一次取回并按 `gameId` 装进 `GameView`；
5. Controller 生成“已选条件”标签和移除链接，交给 Thymeleaf 渲染；
6. 若走 `/api/v1/games`，则第 5 步换成 `ApiResponse<PageResult<GameView>>` 序列化成 JSON，Service / Mapper 完全相同。

### 表之间是什么关系

| 表 | 作用 | 关系 / 设计说明 |
| --- | --- | --- |
| `game` | 游戏主表 | `slug` 唯一；包含中文标题、原英文名、一句话钩子、短简介、正文、封面、头图、配色、主线时长、编辑热度、是否焦点 |
| `genre` + `game_genre` | 类型字典与关联 | 多对多；一部游戏可同时是 Roguelike 和策略卡牌 |
| `platform` + `game_platform` | 平台字典与关联 | 多对多 |
| `tag` + `game_tag` | 标签字典与关联 | 多对多；标签目前用于详情标签云与关键词检索 |
| `company` + `game_company` | 公司实体与角色 | 同一家公司可以既是开发商也是发行商（如 Larian）；`role` 区分 `DEVELOPER` / `PUBLISHER` |
| `creator` + `game_creator` | 主创与角色 | 一位主创可参与多部游戏（如宫崎英高）；`role_label` 保存本作中的身份，如“游戏总监 / 制作人” |
| `game_score` | 多来源评分 | **每个来源一行**：`source_code` = `METACRITIC` / `IGN`，带 `score`、`scale`、`review_count`、`platform_label`、`source_url`、`score_date` |
| `editorial_collection` + `collection_game` | 编辑主题片单 | 与游戏多对多；`note` 是编辑写给这部作品的推荐语 |
| `music_track` | FRAME RADIO 曲目与版权 | 站内音频 / 封面路径、时长、BPM、调性、乐器、`source_url`、`license_code`、`license_url`、`attribution` |
| `app_user` | 注册用户与管理员 | 用户名唯一；保存 BCrypt 密码哈希、`USER` / `ADMIN` 角色、启用状态和时间 |
| `user_rating` | 玩家评分 | 与 `game`、`app_user` 多对多；`UNIQUE(user_id, game_id)`，每用户每游戏一条 1–10 分评分 |
| `user_comment` | 玩家评论与楼中楼回复 | `parent_id` 指向所属一级评论，`reply_to_id` 指向直接回复对象；保存正文和时间，删除时校验用户归属 |
| `comment_like` | 一级评论与回复的点赞 | 主键 `(comment_id, user_id)` 防止重复点赞；删除评论或用户时级联删除点赞记录 |

为什么把 MC 和 IGN 拆成两张/多行，而不是在 `game` 上直接建 `mc_score`、`ign_score` 两列？
因为以后接 Steam 好评率、OpenCritic 等媒体来源时，只需要往 `game_score` 加一行，不必改动游戏主表和所有列表 SQL。`GameView.getMc()` / `getIgn()` 只是读取时的便捷方法。玩家评分则独立保存在 `user_rating`，不写进 `game_score`，避免媒体评分与玩家评分混成一个口径。

### 性能是怎么考虑的

- **索引**：`game.slug` 唯一索引；`release_year` / `popularity` / `featured` 索引；所有关联表都有 `(game_id, 外键)` 与 `(外键, game_id)` 双向索引；`game_score` 有 `(source_code, score)` 索引。筛选子查询都从 `game_id` 等值开始走索引。
- **不让页面等全表**：COUNT + LIMIT/OFFSET 服务端分页；`size` 上限 24，恶意传 `size=100000` 会回落到 12。
- **批量关联查询**：`findGenresByGameIds`、`findCompaniesByGameIds` 等都用 `IN`，不按游戏循环查库。
- **参数绑定**：全部用 `#{}` 预编译占位符，没有 `${}` 字符串拼接；排序只通过 `<choose>` 映射到固定 SQL，不接受任意字段名。
- **连接复用**：HikariCP 最小空闲 2、最大 12 个连接。
- **首屏**：Thymeleaf 直出 HTML；封面和头图是本地静态文件并会懒加载；字体只加载页面实际用到的 Unicode 子集。
- **换页不等整页重绘**：同源链接命中 hover 预取缓存时无需再等网络；没命中时也只取回下一张 HTML 再替换 main，页面滚动、焦点和标题由 `frame.js` 接管，音频元素不动。
- **缓存**：`/images/**`、`/fonts/**` 与 `/audio/**` 30 天强缓存；音频支持 Range / 206 边下边播；JS/CSS 必须重新验证，改样式刷新即生效。
- **图标雪碧图**：SVG 雪碧图用带版本号的文件名（当前 `icons-v2.svg`），避免 30 天图片缓存让旧页面缺新图标；以后往雪碧图加 symbol 时，也要一起升文件名并替换模板引用。

## REST API

统一响应信封：`{ "success": true, "data": ..., "message": "ok" }`；失败时 HTTP 状态码和 `success=false` 同时生效。

| 方法与路径 | 说明 |
| --- | --- |
| `GET /api/v1/games` | 条件查询 + 排序 + 分页 |
| `GET /api/v1/games/{slug}` | 游戏详情；不存在返回 404 JSON |
| `GET /api/v1/filters` | 所有筛选项与数量：类型、开发商、发行商、主创、平台、年份 |
| `GET /api/v1/home` | 首页使用的全部数据（焦点、高分榜、新收录、类型、片单、统计） |
| `GET /api/v1/music/tracks` | FRAME RADIO 启用中的播放列表：曲名、作者、音频 / 封面、时长、许可与完整署名 |
| `GET /api/v1/games/{slug}/community` | 一部游戏的玩家平均分、评分人数和评论列表 |

`/api/v1/games` 支持的查询参数：

| 参数 | 示例 | 说明 |
| --- | --- | --- |
| `keyword` | `Hades`、`开放世界`、`FromSoftware` | 模糊搜索游戏中文名 / 原英文名 / 简介 / 标签 / 类型 / 厂商 / 主创 |
| `genre` | `rpg` | 类型 slug（来自 `/api/v1/filters`） |
| `developer` | `fromsoftware` | 开发商 slug |
| `publisher` | `bethesda-softworks` | 发行商 slug |
| `creator` | `hidetaka-miyazaki` | 主创 slug |
| `platform` | `switch` | 平台 slug |
| `year` | `2024` | 发售年份 |
| `minMc` | `90` | Metacritic 最低分（百分制） |
| `minIgn` | `90` | IGN 最低分（**百分制存储**，90 即页面上的 9.0） |
| `sort` | `mc_desc` | `recommended`（默认）/ `mc_desc` / `ign_desc` / `release_desc` / `title_asc` |
| `page` | `1` | 页码，从 1 开始；越界会钳到最后一页 |
| `size` | `12` | 每页条数，6–24；其他值回落到 12 |

示例：

```bash
curl "http://localhost:8080/api/v1/games?developer=fromsoftware&genre=action-adventure&size=24"
curl "http://localhost:8080/api/v1/games?minMc=90&sort=mc_desc"
curl "http://localhost:8080/api/v1/games/elden-ring"
curl "http://localhost:8080/api/v1/filters"
curl "http://localhost:8080/api/v1/music/tracks"
curl "http://localhost:8080/api/v1/games/elden-ring/community?commentPage=1&commentSort=hot&replyThread=10&replyPage=2"
```

`/api/v1/games/{slug}/community` 支持 `commentPage`（一级评论页码，每页 10 条）、`commentSort`（`hot` 默认热度 / `time` 最新）、`replyThread`（要展开的一级评论 ID）和 `replyPage`（该楼层的回复页码，每页 10 条）。`comments` 始终是当前页的一级评论列表；每条一级评论的 `replies` 在未展开时最多 3 条，展开后是对应回复页，`replyCount` 是该楼层的回复总数。评论和回复包含 `likeCount`、`likedByCurrentUser`；一级评论另包含 `authorRating`。

页面筛选栏中的下拉选项、类型计数、年份列表都是 `/api/v1/filters` 的同一份数据结构，以后要换 Vue / React / 小程序前端，可以直接复用这组接口。

### 账号与社区写接口

这些接口是 HTML 表单端点，不是 JSON API，均使用 Session + CSRF：

| 方法与路径 | 说明 |
| --- | --- |
| `POST /register` | 注册，用户名唯一，密码经 BCrypt 哈希 |
| `POST /login` | Spring Security 表单登录，成功后回到原浏览页面 |
| `POST /logout` | 退出登录，需携带 CSRF token |
| `POST /games/{slug}/rating` | 提交 / 更新当前用户对该游戏的 1–10 分评分 |
| `POST /games/{slug}/comments` | 发表一级评论，最多 1000 字 |
| `POST /games/{slug}/comments/{commentId}/reply` | 回复一级评论或楼中楼回复，最多 1000 字 |
| `POST /games/{slug}/comments/{commentId}/like` | 点赞或取消点赞一级评论 / 回复，不能给自己点赞 |
| `POST /games/{slug}/comments/{commentId}/delete` | 删除自己的评论或回复 |

匿名用户可浏览资料、调用只读 API；评分、评论和点赞必须登录。当前没有 JSON 写入 API，也没有开放给第三方的大规模写入能力。

### 异步导航怎么做到“换页不断歌”

```text
第一次打开任意页面
  └─ 服务端返回完整 HTML：固定页头 + <main> + 固定页脚 + <aside id="frame-player"> + JS

用户点击站内链接 / 提交筛选表单
  └─ frame.js 拦截默认跳转 → fetch 下一张完整 HTML
       └─ DOMParser 解析 → 只把新的 <main> 替换进来
            ├─ pushState 更新地址
            ├─ 更新 <title> / meta / body class / 导航高亮
            ├─ 重新绑定新 main 中的筛选折叠与排序事件
            └─ 滚动、焦点、aria-live 播报

播放器
  └─ #frame-audio 在 main 外，自始至终是同一个 DOM 节点 → 音频继续推进
```

如果直接刷新、在新标签页打开或在地址栏输入，浏览器自然会重新创建文档，播放器会从暂停状态开始；但只要是在站内点击链接 / 表单，换页就不会打断播放。播放器自己只会在初始化时请求一次 `/api/v1/music/tracks`，后续所有换页都不再重复拉取列表。

## 数据口径与版权说明（请一定看）

- 这是**学习与作品集性质**的项目，不是 Metacritic 或 IGN 的官方产品，也不代表它们的观点。
- 种子中 24 部游戏的 **Metacritic 分数是 PC 版的媒体均分**，`review_count` 取整理时公开页面的“基于 N 家媒体评测”；**IGN 分数按该媒体实际评测的平台记录**（有些是 PS4 / PS5 版，已写入 `platform_label`）。同一游戏不同平台口碑不同，所以页面在分数旁明确标注了版本。
- 分数是 **2026-12-26 的公开页面静态快照**，不是实时同步接口，之后可能变动。每条记录的 `source_url` 都可追溯；正式上线前应接入官方授权 API 或取得许可。
- 中文简介、短评、片单推荐语为编辑撰写；游戏封面与头图来自 Steam 商店公开素材 CDN，并已下载到项目内，不依赖运行时外链。游戏名称、封面、商标、字体版权归各原权利人所有；字体使用 SIL Open Font License（许可证见 `docs/licenses/`）。
- FRAME RADIO 的 4 首曲目由 **FreeVibeVault** 以 **CC BY 4.0** 授权；MP3 与封面同样站内保存、未作修改。每首歌的作者、原始发布页、许可证链接、完整 attribution 文本保存在 `music_track` 中，前端版权面板与 [docs/MUSIC_CREDITS.md](docs/MUSIC_CREDITS.md) 都可见。使用或分发项目时请保留署名与许可证链接。
- 玩家评分和评论全部来自真实注册用户，初始为空；系统不会伪造社区评分、评论或文章数据。文章数据仍未实现，页面上的“下一阶段”只作为路线图出现。

## 下一阶段怎么接着做

账号、玩家评分、评论和管理员后台已经落地。下一步建议优先补齐“内容生产”和“运营”能力：

```text
管理员扩展            片单、音乐、评分来源的完整管理
文章                  作者、标题、slug、封面、摘要、Markdown 正文、状态、发布时间
article_game          文章提到的游戏：article_id, game_id, display_order, note
内容审核              评论审核状态、举报、屏蔽词、管理员处理记录
运营数据              访问统计、搜索词、评分分布、评论增长
```

文章正文建议存 Markdown，渲染时做白名单；文章末尾的“本文提到的游戏”可以复用现有游戏卡片：

```sql
SELECT g.id, g.slug, g.title_zh, g.cover_url, ag.note
FROM article_game ag JOIN game g ON g.id = ag.game_id
WHERE ag.article_id = ? ORDER BY ag.display_order;
```

社区侧仍可继续扩展：

- 评论举报与审核队列
- 收藏、想玩、已通关等个人游戏状态
- 用户个人主页和公开评分记录
- 后台封禁、评论管理、操作日志
- 登录失败限流、验证码和密码找回
- 对外的只读社区 API 认证与速率限制

当前仍未实现：文章编辑器、文章页、片单与音乐后台、评论举报、收藏和通知。管理员已经可以管理游戏、用户和评论，但还没有完整的审核队列、操作日志和批量导入。

## 验证记录

- 评论点赞、排序与评分显示（2026-12-28）：`comment_like` 已在本机 MySQL 创建；46 个 JUnit 全部通过（37 个单元测试 + 9 个真实数据库集成测试）。额外使用两个临时账号在运行中的应用完成真实 HTTP 验收：注册登录、评分、一级评论与回复、自赞精确提示、一级评论点赞 / 取消、回复点赞、热度 / 时间排序切换及评分展示均通过；临时数据已清理。
- 评论分页与楼中楼修改（2026-12-28）：项目编译成功，31 个不依赖数据库的单元测试全部通过；其中评论服务 8 个测试覆盖内容校验、归属删除、一级评论页码钳制、3 条回复预览、回复分页、回复一级评论 / 回复子回复和无效回复目标。本轮未执行数据库迁移、真实 MySQL 集成测试或浏览器验收。
- 此前验证记录（2026-12-27）：34 个测试全部通过（26 个单元测试 + 8 个连接真实 `gameatlas` 的集成测试）。管理员相关单元测试覆盖管理员权限、禁止修改自己角色、禁止降级最后一个管理员、禁止禁用自己，以及游戏表单的 slug、类型、评分和强调色校验；集成测试需要 MySQL 已初始化。
- 测试环境说明：`src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` 使用 subclass mock maker，避免在 JDK 26 + 中文用户名目录下 Mockito inline mock maker 自助挂载失败；本机 JDK 26 直接执行 `mvn test` 已通过。
- 本地端到端回归（MySQL 8.0.45 + 打包 jar）：注册 → 登录并返回原页面 → 首次评分 → 修改评分 → 发表评论 → 社区 API → 删除自己的评论 → 退出登录；同时验证了跨用户删除被拒绝、缺失 CSRF token 返回 403、评论 HTML 转义。
- 管理员端到端回归：管理员登录 → 新增游戏（含类型、平台、标签、开发商、发行商、主创和 MC / IGN 评分）→ 公开详情页出现 → 编辑标题和评分 → 修改用户角色 → 禁用 / 启用用户 → 普通用户访问 `/admin` 得到 403 → 管理员删除任意评论 → 删除游戏并验证公开页面 404。
- 恢复后复验（2026-12-27，以 `8a4a695` 的完整树为准）：34 个 JUnit 全部通过；61 个浏览器断言覆盖默认管理员登录、错误密码、普通用户注册登录、`/admin` 403、评分 9 → 10 覆盖、评论发表与自删、管理员调整角色 / 禁用启用 / 删除评论、管理员新增 / 编辑 / 删除游戏，以及播放器在异步导航与浏览器后退中继续播放。
- 本轮浏览器专项验收（Edge / Chromium，桌面 1440×1000 与手机 390×844）：112 个断言通过。覆盖播放 / 暂停、自动连播、队列切歌、上一首 / 下一首、进度与静音、完整署名、hover 预取、筛选 / 组合筛选 / 标签移除 / 排序 / 分页 / 搜索 的异步提交、浏览器后退与前进、音乐元素跨页保持同一 DOM 节点且 `currentTime` 持续推进、手机端菜单 / 筛选 / 播放器、无横向溢出与无控制台错误。
- 无 JavaScript 降级：手机端筛选表单仍可提交，播放器按设计隐藏；`prefers-reduced-motion` 下关闭 View Transition 与装饰动画。
- 响应式 / 无 JS 专项：88 个断言通过，覆盖 320 / 360 / 390 / 768 / 1024 / 1280 六档宽度；首页、游戏库、详情页无横向溢出，浮标与播放队列均不越出视口；禁用 JS 时手机端导航与筛选表单仍可用。
- API 回归：261 个断言通过，覆盖筛选、组合、排序、分页钳制、非法参数、注入式关键词、404 JSON、24 部游戏详情与三段简介；以及 `/api/v1/music/tracks` 的 4 首曲目、顺序、时长、完整授权字段、封面存在性与 MP3 Range / 206。

## 常用命令

```powershell
# 初始化 / 更新基础数据
powershell -ExecutionPolicy Bypass -File .\scripts\init-database.ps1

# 已有数据库只补新表，不重跑种子数据
powershell -ExecutionPolicy Bypass -File .\scripts\init-database.ps1 -SchemaOnly

# 跑测试（9 个集成测试需要已初始化的 MySQL）
mvn test

# 开发模式启动
mvn spring-boot:run

# 打包并运行
mvn clean package -DskipTests
java -jar .\target\frame-game-atlas-0.0.1-SNAPSHOT.jar
```

---

**FRAME 帧评** · 认真玩游戏，也认真谈论它。
