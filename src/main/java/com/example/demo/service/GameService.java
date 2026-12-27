package com.example.demo.service;

import com.example.demo.mapper.GameMapper;
import com.example.demo.dto.GameDetailView;
import com.example.demo.dto.GameView;
import com.example.demo.dto.PageResult;
import com.example.demo.exception.GameNotFoundException;
import com.example.demo.model.CompanyRef;
import com.example.demo.model.CreatorRef;
import com.example.demo.model.Game;
import com.example.demo.model.GameFilter;
import com.example.demo.model.Genre;
import com.example.demo.model.PlatformRef;
import com.example.demo.model.Score;
import com.example.demo.model.TagRef;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 游戏资料的核心业务层。
 *
 * <p>这一层不写 SQL，也不关心 HTTP。它负责三件 Mapper 不该做的事：
 * 1）把分页页码修正到合法区间；2）用固定次数的批量查询装配 GameView；
 * 3）在详情不存在时抛出业务异常，交给 Controller 决定返回网页还是 JSON。</p>
 */
@Service
@Transactional(readOnly = true)
public class GameService {
    private static final int SIMILAR_LIMIT = 3;

    private final GameMapper gameMapper;

    public GameService(GameMapper gameMapper) {
        this.gameMapper = gameMapper;
    }

    /** 列表查询：先 COUNT，再取当前页，最后批量补齐关联资料。 */
    public PageResult<GameView> search(GameFilter filter) {
        GameFilter safeFilter = filter == null ? new GameFilter() : filter;
        int size = normalizeSize(safeFilter.getSize());
        long total = gameMapper.count(safeFilter);
        int totalPages = Math.max(1, (int) ((total + size - 1) / size));
        int page = Math.min(Math.max(1, safeFilter.getPage()), totalPages);
        safeFilter.setSize(size);
        safeFilter.setPage(page);

        List<Game> games = total == 0
                ? List.of()
                : gameMapper.findPage(safeFilter, (page - 1) * size, size);
        return new PageResult<>(toViews(games), page, size, total, totalPages);
    }

    /** 按 slug 取游戏，不存在时抛出业务异常。 */
    public Game getGameBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new GameNotFoundException(String.valueOf(slug));
        }
        Game game = gameMapper.findBySlug(slug.trim());
        if (game == null) {
            throw new GameNotFoundException(slug);
        }
        return game;
    }

    /** 详情：主记录 + 关联资料 + 简介分段 + 相似作品。 */
    public GameDetailView getDetail(String slug) {
        Game game = getGameBySlug(slug);
        GameView view = toViews(List.of(game)).get(0);
        GameDetailView detail = new GameDetailView();
        detail.setGame(view);
        detail.setParagraphs(splitParagraphs(game.getDescription()));

        List<String> genreSlugs = view.getGenres().stream().map(Genre::getSlug).toList();
        detail.setSimilar(toViews(gameMapper.findSimilar(game.getId(), genreSlugs, SIMILAR_LIMIT)));
        return detail;
    }

    public List<GameView> getFeatured(int limit) {
        return toViews(gameMapper.findFeatured(normalizeLimit(limit)));
    }

    public List<GameView> getTopRated(int limit) {
        return toViews(gameMapper.findTopRated(normalizeLimit(limit)));
    }

    public List<GameView> getLatest(int limit) {
        return toViews(gameMapper.findLatest(normalizeLimit(limit)));
    }

    /** 给首页片单复用：一次批量取回多个 id 对应的游戏，不按 id 循环查库。 */
    public List<GameView> getGamesByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Long> distinctIds = ids.stream().filter(Objects::nonNull).distinct().toList();
        return distinctIds.isEmpty() ? List.of() : toViews(gameMapper.findByIds(distinctIds));
    }

    /**
     * 把一页游戏的主表行装配成展示对象。
     *
     * <p>无论页面有 1 条还是 24 条游戏，最多只会执行 1 次主查询 + 6 次 IN 批量查询，
     * 查询次数是常数，不会随着卡片数量增长。</p>
     */
    public List<GameView> toViews(List<Game> games) {
        if (games == null || games.isEmpty()) {
            return List.of();
        }
        List<Long> ids = games.stream().map(Game::getId).toList();
        Map<Long, GameView> views = new LinkedHashMap<>();
        for (Game game : games) {
            GameView view = new GameView();
            view.setGame(game);
            views.put(game.getId(), view);
        }

        for (Genre genre : gameMapper.findGenresByGameIds(ids)) {
            GameView view = views.get(genre.getGameId());
            if (view != null) {
                view.getGenres().add(genre);
            }
        }
        for (CompanyRef company : gameMapper.findCompaniesByGameIds(ids)) {
            GameView view = views.get(company.getGameId());
            if (view == null) {
                continue;
            }
            if (CompanyRef.DEVELOPER.equals(company.getRole())) {
                view.getDevelopers().add(company);
            } else if (CompanyRef.PUBLISHER.equals(company.getRole())) {
                view.getPublishers().add(company);
            }
        }
        for (CreatorRef creator : gameMapper.findCreatorsByGameIds(ids)) {
            GameView view = views.get(creator.getGameId());
            if (view != null) {
                view.getCreators().add(creator);
            }
        }
        for (PlatformRef platform : gameMapper.findPlatformsByGameIds(ids)) {
            GameView view = views.get(platform.getGameId());
            if (view != null) {
                view.getPlatforms().add(platform);
            }
        }
        for (TagRef tag : gameMapper.findTagsByGameIds(ids)) {
            GameView view = views.get(tag.getGameId());
            if (view != null) {
                view.getTags().add(tag);
            }
        }
        for (Score score : gameMapper.findScoresByGameIds(ids)) {
            GameView view = views.get(score.getGameId());
            if (view != null) {
                view.getScores().add(score);
            }
        }

        // 按传入顺序返回，保证分页、片单顺序与 SQL 排序一致。
        return games.stream().map(game -> views.get(game.getId())).toList();
    }

    private static int normalizeSize(int size) {
        return size < 6 || size > GameFilter.MAX_SIZE ? GameFilter.DEFAULT_SIZE : size;
    }

    private static int normalizeLimit(int limit) {
        return Math.min(Math.max(limit, 1), 24);
    }

    /** description 用空行分段；数据库只存一份文本，页面不必解析 HTML。 */
    private static List<String> splitParagraphs(String description) {
        if (description == null || description.isBlank()) {
            return List.of();
        }
        List<String> paragraphs = new ArrayList<>();
        for (String paragraph : description.split("\\r?\\n\\s*\\r?\\n")) {
            String trimmed = paragraph.trim();
            if (!trimmed.isEmpty()) {
                paragraphs.add(trimmed);
            }
        }
        return List.copyOf(paragraphs);
    }
}
