package com.example.demo.controller;

import com.example.demo.dto.ActiveFilterView;
import com.example.demo.dto.CatalogFilterOptions;
import com.example.demo.dto.CatalogPageView;
import com.example.demo.dto.CommentView;
import com.example.demo.dto.FilterOption;
import com.example.demo.dto.GameCommunityView;
import com.example.demo.dto.GameDetailView;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.RatingSummary;
import com.example.demo.model.Game;
import com.example.demo.model.GameFilter;
import com.example.demo.model.Genre;
import com.example.demo.service.CatalogService;
import com.example.demo.service.CommentService;
import com.example.demo.service.GameService;
import com.example.demo.service.RatingService;
import com.example.demo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 页面 Controller：只处理 URL、参数和模板模型，业务交给 Service。
 *
 * <ul>
 *   <li>GET /               → 首页</li>
 *   <li>GET /games          → 游戏库（条件筛选、排序、分页）</li>
 *   <li>GET /games/{slug}   → 游戏详情</li>
 * </ul>
 */
@Controller
public class PageController {
    private final GameService gameService;
    private final CatalogService catalogService;
    private final RatingService ratingService;
    private final CommentService commentService;
    private final UserService userService;

    public PageController(GameService gameService,
                          CatalogService catalogService,
                          RatingService ratingService,
                          CommentService commentService,
                          UserService userService) {
        this.gameService = gameService;
        this.catalogService = catalogService;
        this.ratingService = ratingService;
        this.commentService = commentService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("home", catalogService.getHome());
        model.addAttribute("activeNav", "home");
        model.addAttribute("pageTitle", "FRAME 帧评｜游戏，不止分数。");
        model.addAttribute("pageDescription",
                "FRAME 帧评是一座为游戏而建的编辑档案：并排查看 Metacritic 与 IGN 评分，按类型、开发商、发行商、制作人与平台发现下一部好游戏。");
        return "index";
    }

    @GetMapping("/games")
    public String games(@RequestParam Map<String, String> params, Model model) {
        GameFilter filter = GameFilter.from(params);
        CatalogPageView catalog = new CatalogPageView();
        catalog.setFilter(filter);
        catalog.setOptions(catalogService.getFilterOptions());
        // search() 会把页码 / 每页数量修正到合法值，并写回 filter，模板链接直接复用。
        catalog.setPage(gameService.search(filter));
        catalog.setActiveFilters(buildActiveFilters(filter, catalog.getOptions()));

        model.addAttribute("catalog", catalog);
        model.addAttribute("stats", catalogService.getStats());
        model.addAttribute("sortOptions", GameFilter.SORT_OPTIONS);
        model.addAttribute("activeNav", "games");
        model.addAttribute("pageTitle", "游戏库｜FRAME 帧评");
        model.addAttribute("pageDescription",
                "按类型、开发商、发行商、主创、平台、年份与 Metacritic / IGN 评分筛选游戏资料。");
        return "games";
    }

    @GetMapping("/403")
    public String forbidden(Model model) {
        model.addAttribute("activeNav", "error");
        model.addAttribute("pageTitle", "403 · 没有权限｜FRAME 帧评");
        model.addAttribute("pageDescription", "这个页面只对管理员开放。");
        return "error/403";
    }

    @GetMapping("/games/{slug}")
    public String gameDetail(@PathVariable String slug,
                             @RequestParam(defaultValue = "1") int commentPage,
                             @RequestParam(required = false) Long replyThread,
                             @RequestParam(defaultValue = "1") int replyPage,
                             @RequestParam(defaultValue = CommentService.SORT_HOT) String commentSort,
                             Authentication authentication,
                             Model model) {
        GameDetailView detail = gameService.getDetail(slug);
        Game game = detail.getGame().getGame();

        Long userId = userService.currentUserId(authentication);
        RatingSummary summary = ratingService.getSummary(game.getId());
        PageResult<CommentView> comments = commentService.getCommentPage(
                game.getId(), userId, commentPage, replyThread, replyPage, commentSort);
        GameCommunityView community = new GameCommunityView();
        community.setAverageRating(summary.getAverageRating());
        community.setRatingCount(summary.getRatingCount());
        community.setMyRating(ratingService.getUserScore(game.getId(), userId));
        community.applyCommentPage(comments);
        community.setCommentSort(commentSort);

        model.addAttribute("detail", detail);
        model.addAttribute("community", community);
        model.addAttribute("activeNav", "games");
        model.addAttribute("pageTitle", game.getTitleZh() + "｜FRAME 帧评");
        model.addAttribute("pageDescription", game.getSummary());
        return "game-detail";
    }

    /**
     * 生成「已选条件」标签：每个标签都带一个去掉自身、回到第一页的链接。
     * 标签文案从筛选选项里反查，保证和下拉框里看到的一致。
     */
    private List<ActiveFilterView> buildActiveFilters(GameFilter filter, CatalogFilterOptions options) {
        List<ActiveFilterView> active = new ArrayList<>();
        if (filter.getKeyword() != null) {
            add(active, filter, "keyword", "关键词：" + filter.getKeyword());
        }
        if (filter.getGenre() != null) {
            add(active, filter, "genre", "类型：" + genreLabel(options.getGenres(), filter.getGenre()));
        }
        if (filter.getDeveloper() != null) {
            add(active, filter, "developer", "开发商：" + optionLabel(options.getDevelopers(), filter.getDeveloper()));
        }
        if (filter.getPublisher() != null) {
            add(active, filter, "publisher", "发行商：" + optionLabel(options.getPublishers(), filter.getPublisher()));
        }
        if (filter.getCreator() != null) {
            add(active, filter, "creator", "主创：" + optionLabel(options.getCreators(), filter.getCreator()));
        }
        if (filter.getPlatform() != null) {
            add(active, filter, "platform", "平台：" + optionLabel(options.getPlatforms(), filter.getPlatform()));
        }
        if (filter.getYear() != null) {
            add(active, filter, "year", "年份：" + filter.getYear());
        }
        if (filter.getMinMc() != null) {
            add(active, filter, "minMc", "Metacritic ≥ " + filter.getMinMc());
        }
        if (filter.getMinIgn() != null) {
            add(active, filter, "minIgn", "IGN ≥ " + formatIgn(filter.getMinIgn()));
        }
        return active;
    }

    private static void add(List<ActiveFilterView> active, GameFilter filter, String key, String label) {
        active.add(new ActiveFilterView(key, label, filter.queryStringWithout(key)));
    }

    private static String genreLabel(List<Genre> genres, String slug) {
        return genres.stream().filter(genre -> genre.getSlug().equals(slug))
                .map(Genre::getName).findFirst().orElse(slug);
    }

    private static String optionLabel(List<FilterOption> options, String value) {
        return options.stream().filter(option -> option.getValue().equals(value))
                .map(FilterOption::getLabel).findFirst().orElse(value);
    }

    private static String formatIgn(int hundredScale) {
        return String.format(Locale.ROOT, "%.1f", hundredScale / 10.0);
    }
}
