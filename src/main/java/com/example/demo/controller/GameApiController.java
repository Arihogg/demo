package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.CatalogFilterOptions;
import com.example.demo.dto.CommentView;
import com.example.demo.dto.GameCommunityView;
import com.example.demo.dto.GameDetailView;
import com.example.demo.dto.GameView;
import com.example.demo.dto.HomeViewModel;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.RatingSummary;
import com.example.demo.model.Game;
import com.example.demo.model.GameFilter;
import com.example.demo.service.CatalogService;
import com.example.demo.service.CommentService;
import com.example.demo.service.GameService;
import com.example.demo.service.RatingService;
import com.example.demo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST API（/api/v1）。页面和 API 共用同一套 Service / Mapper，不会出现两套业务规则。
 *
 * <p>示例：GET /api/v1/games?genre=rpg&developer=larian-studios&sort=mc_desc&page=1</p>
 */
@RestController
@RequestMapping("/api/v1")
public class GameApiController {
    private final GameService gameService;
    private final CatalogService catalogService;
    private final RatingService ratingService;
    private final CommentService commentService;
    private final UserService userService;

    public GameApiController(GameService gameService,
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

    @GetMapping("/games")
    public ApiResponse<PageResult<GameView>> games(@RequestParam Map<String, String> params) {
        return ApiResponse.ok(gameService.search(GameFilter.from(params)));
    }

    @GetMapping("/games/{slug}")
    public ApiResponse<GameDetailView> game(@PathVariable String slug) {
        return ApiResponse.ok(gameService.getDetail(slug));
    }

    @GetMapping("/games/{slug}/community")
    public ApiResponse<GameCommunityView> community(@PathVariable String slug,
                                                    @RequestParam(defaultValue = "1") int commentPage,
                                                    @RequestParam(required = false) Long replyThread,
                                                    @RequestParam(defaultValue = "1") int replyPage,
                                                    @RequestParam(defaultValue = CommentService.SORT_HOT) String commentSort,
                                                    Authentication authentication) {
        Game game = gameService.getGameBySlug(slug);
        Long userId = userService.currentUserId(authentication);
        RatingSummary summary = ratingService.getSummary(game.getId());
        PageResult<CommentView> comments = commentService.getCommentPage(
                game.getId(), userId, commentPage, replyThread, replyPage, commentSort);
        GameCommunityView view = new GameCommunityView();
        view.setAverageRating(summary.getAverageRating());
        view.setRatingCount(summary.getRatingCount());
        view.setMyRating(ratingService.getUserScore(game.getId(), userId));
        view.applyCommentPage(comments);
        view.setCommentSort(commentSort);
        return ApiResponse.ok(view);
    }

    @GetMapping("/filters")
    public ApiResponse<CatalogFilterOptions> filters() {
        return ApiResponse.ok(catalogService.getFilterOptions());
    }

    @GetMapping("/home")
    public ApiResponse<HomeViewModel> home() {
        return ApiResponse.ok(catalogService.getHome());
    }
}
