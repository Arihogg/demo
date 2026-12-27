package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.CatalogFilterOptions;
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

    public GameApiController(GameService gameService,
                             CatalogService catalogService,
                             RatingService ratingService,
                             CommentService commentService) {
        this.gameService = gameService;
        this.catalogService = catalogService;
        this.ratingService = ratingService;
        this.commentService = commentService;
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
    public ApiResponse<GameCommunityView> community(@PathVariable String slug) {
        Game game = gameService.getGameBySlug(slug);
        RatingSummary summary = ratingService.getSummary(game.getId());
        GameCommunityView view = new GameCommunityView();
        view.setAverageRating(summary.getAverageRating());
        view.setRatingCount(summary.getRatingCount());
        view.setComments(commentService.getComments(game.getId()));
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
