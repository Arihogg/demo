# FRAME 帧评 · Service ↔ DTO 数据流图解

这份文档回答一个问题：**一次请求进来后，数据在 Controller、Service、Mapper、model、dto 之间到底怎么走？**

为了便于对照代码，这里用了四种互补的图：

| 图 | 方法 | 回答什么问题 |
| --- | --- | --- |
| 图 1 | C4 风格组件图 | 系统有哪些层、谁调用谁、DTO 在哪一层产生 |
| 图 2 | UML 时序图 | 一次 `GET /games?...` 按什么顺序经过哪些方法，返回什么类型 |
| 图 3 | UML 类图（简化） | `dto` 包里的类彼此是什么关系，各自引用哪些 `model` |
| 图 4 | 数据装配流程图（运行时对象图） | `GameService.toViews()` 怎样把 `List<Game>` 装配成 `List<GameView>` |

图源文件在 `docs/diagrams/` 下（`.mmd`），由 Mermaid 11 渲染为 SVG / PNG。

---

## 0. 先分清三组名字

```text
com.example.demo.model      数据库行、关系投影、查询条件
  Game / Genre / Score / CompanyRef / CreatorRef / PlatformRef / TagRef / GameFilter / MusicTrack

com.example.demo.dto        Service / Controller 对外(向展示层或 API)传递的“结果包裹”
  GameView / PageResult<T> / CatalogPageView / HomeViewModel / GameDetailView / ...

com.example.demo.mapper     MyBatis Mapper 接口，SQL 在 resources/mapper/*.xml
  GameMapper / CatalogMapper / MusicMapper
```

重要边界：

- **Mapper 只负责把 SQL 结果映射成对象**，不负责拼页面。
- **Service 负责业务规则与组装**：分页钳制、批量查询、把关联行装进 `GameView`。
- **Controller 负责 HTTP**：把 Service 返回的 DTO 放进 `Model` 交给 Thymeleaf，或包进 `ApiResponse` 变成 JSON。
- **`model` 不是 DTO**。`Game` 是 `game` 表的直接映射；`GameView` 才是一部游戏给页面看的完整档案。

---

## 图 1 · C4 风格组件图：DTO 是 Service 的“出参契约”

![C4 组件图](diagrams/01-c4-components.png)

阅读顺序从左到右：

1. 浏览器里的 `frame.js` 发一个 GET 请求给 `PageController`；`player.js` 首次加载播放列表时调用 `/api/v1/music/tracks`。
2. `PageController` 根据页面需要调用 `CatalogService`（首页、筛选项、统计、片单）或 `GameService`（检索、详情、装配）。
3. `GameApiController` 和 `MusicApiController` 复用同一套 Service，不复制业务逻辑。
4. Service 调用 Mapper，Mapper 通过 MyBatis XML 访问 MySQL。
5. `GameService` / `CatalogService` 把返回值组装成 `dto` 包里的对象，Controller 再把它交给 Thymeleaf 或 Jackson。

**关键点：DTO 不是一张新的数据库表，也不是第三层。它只是 Service 向 Controller 交给的数据形状（契约）。**

---

## 图 2 · UML 时序图：一次游戏库查询的完整路径

请求示例：

```http
GET /games?genre=rpg&sort=mc_desc&page=1
```

![游戏库请求时序图](diagrams/02-request-sequence.png)

按阶段读：

### ① 接收参数并规范成查询条件

`PageController.games()` 的第一件事：

```java
GameFilter filter = GameFilter.from(params);
```

`GameFilter` 属于 `model` 包，里面是 `keyword / genre / developer / sort / page / size` 等查询条件。`from()` 会做：

- 空字符串转 `null`；
- 非数字 / 非法分数安全忽略；
- `sort` 只允许白名单值；
- `size` 限定在 6–24，默认 12；
- `page` 最小为 1。

### ② 取筛选项和统计数字（CatalogService）

```java
catalog.setOptions(catalogService.getFilterOptions()); // → CatalogFilterOptions
```

`CatalogService.getFilterOptions()` 调 `CatalogMapper` 的多个统计查询，把结果装进 `CatalogFilterOptions`：

```text
CatalogFilterOptions
  ├─ genres:     List<Genre>        （类型及每个类型的游戏数）
  ├─ developers: List<FilterOption> （value / label / count）
  ├─ publishers: List<FilterOption>
  ├─ creators:   List<FilterOption>
  ├─ platforms:  List<FilterOption>
  └─ years:      List<FilterOption>
```

`getStats()` 返回 `CatalogStats`，也是 DTO。它的特别之处是：Mapper 查询直接以 `resultType=CatalogStats` 映射成 DTO 形状，不再经过一个中间 model。

### ③ GameService.search：COUNT → 钳制分页 → 取当前页

```java
long total = gameMapper.count(safeFilter);
int totalPages = Math.max(1, (int) ((total + size - 1) / size));
int page = Math.min(Math.max(1, safeFilter.getPage()), totalPages);

List<Game> games = total == 0
        ? List.of()
        : gameMapper.findPage(safeFilter, (page - 1) * size, size);
```

这里返回的 `List<Game>` 是**纯主表实体**：只有 `game` 表的列，没有 `genres`、`developers`、`scores`。

### ④ 一次 `toViews(games)`：用 `gameId` 做关联回填

```java
List<Long> ids = games.stream().map(Game::getId).toList();
```

接着只有 6 次批量查询，而不是对每部游戏各查一轮：

```text
findGenresByGameIds(ids)
findCompaniesByGameIds(ids)
findCreatorsByGameIds(ids)
findPlatformsByGameIds(ids)
findTagsByGameIds(ids)
findScoresByGameIds(ids)
```

每个关联查询返回的行都带 `gameId`。Service 用 `gameId` 从 `views` 这个 `LinkedHashMap` 里找到对应 `GameView`，把关联对象放进它的列表里。

### ⑤ 组装 DTO 并返回

`GameService.search()` 最后返回：

```java
return new PageResult<>(toViews(games), page, size, total, totalPages);
```

类型是 `PageResult<GameView>`，里面同时有：

```text
items:         List<GameView>   ← 当前页 12 条（本例 genre=rpg 则 4 条）
page:          当前页码
size:          每页条数
totalElements: 总条数
totalPages:    总页数
hasPrevious / hasNext：由 page 与 totalPages 计算
```

### ⑥ Controller 把 DTO 再包成“整页模型”

`CatalogPageView` 是**游戏库页面的整页展示模型**，由 Controller 负责拼装：

```text
CatalogPageView
  ├─ page:          PageResult<GameView>    ← GameService.search()
  ├─ options:       CatalogFilterOptions    ← CatalogService.getFilterOptions()
  ├─ filter:        GameFilter              ← 当前查询条件
  └─ activeFilters: List<ActiveFilterView>  ← Controller.buildActiveFilters()
```

然后 Controller 把这个 `catalog` 放进 Spring 的 `Model`，并返回视图名 `"games"`；Thymeleaf 用 `${catalog.page.items}` 这样的表达式读取 DTO 的 getter 并生成 HTML。

### ⑦ API 分支与页面分支共用同一个 Service

```text
页面：PageController → GameService.search() → PageResult<GameView> → Model → Thymeleaf → HTML
API ：GameApiController → GameService.search() → PageResult<GameView> → ApiResponse<T> → Jackson → JSON
```

所以页面上筛选出来的数据和 `/api/v1/games` 看到的数据不会出现两套规则。

> 另外，`GameView.getMc()` 和 `getIgn()` 是读取时从 `scores` 列表里筛选出来的便捷方法，不是数据库字段。Jackson 会把这两个 getter 也序列化成 `mc` / `ign` 属性；Thymeleaf 里则可以直接写 `game.mc.scoreText`。

---

## 图 3 · DTO 契约类图：每个 DTO 装的是什么

![DTO 契约类图](diagrams/03-dto-contracts.png)

### 按用途分组

| 分组 | DTO | 内部主要引用 |
| --- | --- | --- |
| 游戏展示核心 | `GameView` | `Game` + `Genre` 列表 + 开发商 / 发行商 / 主创 / 平台 / 标签 / `Score` 列表 |
| 分页 | `PageResult<T>` | `List<T> items` + 分页元数据 |
| 游戏库页面 | `CatalogPageView` | `PageResult<GameView>` + `CatalogFilterOptions` + `GameFilter` + `List<ActiveFilterView>` |
| 筛选项 | `CatalogFilterOptions`、`FilterOption` | 类型 `Genre` 列表 + 各维度 `FilterOption(value,label,count)` |
| 当前标签 | `ActiveFilterView` | `key` + 展示文案 `label` + 移除后的查询串 `removeQuery` |
| 首页 | `HomeViewModel` | 4 组 `GameView` 列表 + `Genre` 列表 + `CollectionView` 列表 + `CatalogStats` |
| 片单 | `CollectionView`、`CollectionEntry` | `EditorialCollection` + 片单里的 `GameView` / 编辑推荐语 |
| 详情页 | `GameDetailView` | `GameView` + 分段后的 `List<String>` + 相似游戏 `List<GameView>` |
| API 外壳 | `ApiResponse<T>` | `success` + `data` + `message` |

### 几条容易忽略的引用关系

- `GameView` 有一个 `Game game`，但 `Game` 本身**没有** `genres`、`scores` 字段；这些都在 `GameView` 的独立列表里。
- `CatalogPageView.filter` 指向的是 `model.GameFilter`，不是 DTO。查询条件属于 model，组装好的展示模型才属于 DTO。
- `CatalogFilterOptions` 同时引用 `model.Genre` 和 DTO `FilterOption`；DTO 并不禁止引用 model。
- `PageResult<T>`、`ApiResponse<T>` 是泛型；同一个 `PageResult<GameView>` 既服务页面，也直接作为 API 的 `data`。
- `CatalogStats`、`FilterOption` 由 MyBatis 查询直接映射成 DTO 形状（只读统计投影）；其他 DTO 大部分在 Service 或 Controller 里 `new` 出来再 set。
- `MusicService` 目前直接返回 `model.MusicTrack`（放进 `ApiResponse<List<MusicTrack>>`），还没有额外的 music DTO；这不妨碍后续再加。

---

## 图 4 · `GameService.toViews()` 运行时装配图

![Service 装配运行时对象图](diagrams/04-service-assembly.png)

以 `GET /games?genre=rpg&sort=mc_desc&page=1` 为例，当前页是 4 部 RPG：

```text
findPage() 返回：
[15] 极乐迪斯科：最终剪辑版   MC 97
[2]  博德之门 3             MC 96
[13] 暗喻幻想：ReFantazio    MC 92
[17] 光与影：33号远征队      MC 91
```

`toViews()` 的具体步骤：

### Step 1：先建空壳和索引

```java
Map<Long, GameView> views = new LinkedHashMap<>();
for (Game game : games) {
    GameView view = new GameView();
    view.setGame(game);
    views.put(game.getId(), view);
}
```

- 用 `LinkedHashMap` 保持顺序；
- 每个 `GameView` 先只有 `game` 字段；
- 还没有任何 genres / companies / scores。

### Step 2：六条 `IN (...)` 查询，各自填自己的栏位

| Mapper 查询 | 返回对象 | 回填到 `GameView` 的位置 |
| --- | --- | --- |
| `findGenresByGameIds` | `List<Genre>` | `genres` |
| `findCompaniesByGameIds` | `List<CompanyRef>` | `role=DEVELOPER → developers`；`role=PUBLISHER → publishers` |
| `findCreatorsByGameIds` | `List<CreatorRef>` | `creators` |
| `findPlatformsByGameIds` | `List<PlatformRef>` | `platforms` |
| `findTagsByGameIds` | `List<TagRef>` | `tags` |
| `findScoresByGameIds` | `List<Score>` | `scores`（每部游戏两行：METACRITIC、IGN） |

例如，`GameView(极乐迪斯科)` 最终会得到：

```text
game        = Game(id=15, slug="disco-elysium", titleZh="极乐迪斯科：最终剪辑版", ...)
genres      = [Genre(rpg)]
developers  = [CompanyRef(ZA/UM)]
publishers  = [CompanyRef(ZA/UM)]
creators    = [CreatorRef(Robert Kurvitz, 主创 / 编剧)]
platforms   = [PC, PS5, Xbox Series, Switch, PS4, Xbox One]
tags        = [叙事驱动, 侦探, 黑色幽默, 独立, 多结局, 悬疑]
scores      = [Score(METACRITIC, 97.0, PC, 12 家媒体),
               Score(IGN, 100.0, PC)]
```

`getMc()` / `getIgn()` 不需要额外字段，它们只是：

```java
scores.stream()
      .filter(score -> "METACRITIC".equals(score.getSourceCode()))
      .findFirst().orElse(null);
```

### Step 3：按输入顺序返回 List<GameView>

```java
return games.stream().map(game -> views.get(game.getId())).toList();
```

`games` 的原始顺序就是 `findPage` 的排序结果，所以最终 DTO 列表不会因为 `HashMap` 而被弄乱。

### 整个方法的查询数

| 阶段 | SQL 次数 |
| --- | ---: |
| `count(filter)` | 1 |
| `findPage(filter, offset, limit)` | 1 |
| `toViews()` 的 6 次 `IN` 批量查询 | 6 |
| **合计** | **8** |

query 次数与当前页是 4 条还是 24 条无关，不会出现 N+1。

---

## 其他入口怎么复用这些 DTO

### 首页 `GET /`

```text
CatalogService.getHome()
  ├─ gameService.getFeatured(4) → List<GameView>
  ├─ gameService.getTopRated(8) → List<GameView>
  ├─ gameService.getLatest(4)   → List<GameView>
  ├─ catalogMapper.findGenresWithCounts() → List<Genre>
  ├─ getCollections() → List<CollectionView>
  └─ catalogMapper.getStats() → CatalogStats
→ 组装成 HomeViewModel
→ PageController 放进 Model("home") → index.html
```

`getFeatured/getTopRated/getLatest` 内部都复用 `toViews()`，所以 DTO 的形状完全相同。

### 详情 `GET /games/{slug}`

```text
GameService.getDetail(slug)
  ├─ gameMapper.findBySlug(slug) → Game（找不到抛 GameNotFoundException）
  ├─ toViews(List.of(game)) → GameView
  ├─ splitParagraphs(description) → List<String>
  └─ gameMapper.findSimilar(...) → toViews(...) → List<GameView>（最多 3 条）
→ 组装成 GameDetailView（game / paragraphs / similar）
```

### 首页片单

```text
CatalogService.getCollections()
  ├─ catalogMapper.findCollections() → List<EditorialCollection>
  ├─ catalogMapper.findCollectionGameLinks() → List<CollectionGameLink>
  ├─ gameService.getGamesByIds(所有 gameId) → List<GameView>（内部也是 toViews）
  └─ 按 collectionId 分组，生成 CollectionView + CollectionEntry
```

### REST API

```text
GameApiController.games(params)
  └─ gameService.search(GameFilter.from(params))
       → PageResult<GameView>
       → ApiResponse.ok(data)
       → Jackson 根据 DTO 的 getter 输出 JSON
```

DTO 的 getter 就是接口契约：`getItems()` → `items`，`getMc()` → `mc`，`getScoreText()` → `scoreText` 等。

---

## 为什么要绕这一圈 DTO，而不是 Service 直接返回实体？

1. **实体与页面数据形状不同**：`Game` 没有关联信息，页面卡片要 `GameView`；数据库列变了不必直接影响模板。
2. **避免 N+1**：DTO 由 Service 用固定次数的批量查询装配，模板不碰数据库。
3. **不同页面可复用同一份**：`GameView` 同时服务游戏库卡片、首页焦点、高分榜、片单、详情相似游戏和 API。
4. **隔离展示差异**：`PageResult` 的分页字段、`ApiResponse` 的 `success/message` 都是一层稳定外壳。
5. **不把 ORM 实体直接交给 JSON**：将来如果给 `Game` 加懒加载关系，直接序列化很容易产生循环引用或触发额外 SQL；DTO 不会。
6. **可以加展示方法**：`GameView.getMc()`、`Score.getScoreText()`、`MusicTrack.getDurationText()` 都是为展示服务的，不需要污染数据库表。

---

## 以后加功能时，DTO 放在哪一层？

- **Mapper → Service**：Mapper 返回 `model`（如 `Game`、`Genre`）；只读统计可以用 DTO 形状直接映射。
- **Service → Controller**：Service 返回 DTO（如 `GameView`、`PageResult<GameView>`、`GameDetailView`、`HomeViewModel`）。
- **Controller → 页面**：可以再把多个 DTO 合成页面模型（`CatalogPageView`），也可以直接放进 `Model`。
- **Controller → JSON API**：统一包一层 `ApiResponse<T>`。
- **不要**在模板里直接调 Service 或 Mapper；**不要**在 Controller 里写 SQL；**不要**让 Mapper 返回已经拼好的整页模型。

---

## 图源与重新生成

每个图都有对应的 Mermaid 源文件，文本可搜索、可版本管理：

```text
docs/diagrams/
├── 01-c4-components.mmd / .svg / .png
├── 02-request-sequence.mmd / .svg / .png
├── 03-dto-contracts.mmd / .svg / .png
├── 04-service-assembly.mmd / .svg / .png
├── mermaid-config.json
└── puppeteer-config.json
```

重新生成某一张 PNG（本机已装 Mermaid CLI 与 Edge 时）：

```powershell
npx -y @mermaid-js/mermaid-cli@11.4.2 `
  -p docs/diagrams/puppeteer-config.json `
  -c docs/diagrams/mermaid-config.json `
  -i docs/diagrams/04-service-assembly.mmd `
  -o docs/diagrams/04-service-assembly.png `
  -b "#f4f0e6" -w 1800 -s 2
```

`puppeteer-config.json` 里默认指向 Windows 的 Edge；其他系统改成自己的 Chrome/Chromium 路径即可。
