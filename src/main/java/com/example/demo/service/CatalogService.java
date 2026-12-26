package com.example.demo.service;

import com.example.demo.mapper.CatalogMapper;
import com.example.demo.dto.CatalogFilterOptions;
import com.example.demo.dto.CatalogStats;
import com.example.demo.dto.CollectionEntry;
import com.example.demo.dto.CollectionView;
import com.example.demo.dto.GameView;
import com.example.demo.dto.HomeViewModel;
import com.example.demo.model.CollectionGameLink;
import com.example.demo.model.CompanyRef;
import com.example.demo.model.EditorialCollection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 首页与目录级数据的业务层。
 * 它站在 GameService 之上，负责「首页需要哪几组内容」和「筛选面板有哪些选项」。
 */
@Service
@Transactional(readOnly = true)
public class CatalogService {
    private final CatalogMapper catalogMapper;
    private final GameService gameService;

    public CatalogService(CatalogMapper catalogMapper, GameService gameService) {
        this.catalogMapper = catalogMapper;
        this.gameService = gameService;
    }

    /** 首页：本周焦点 4 部、高分榜 8 部、新近收录 4 部、全部类型与编辑片单。 */
    public HomeViewModel getHome() {
        HomeViewModel home = new HomeViewModel();
        home.setFeatured(gameService.getFeatured(4));
        home.setTopRated(gameService.getTopRated(8));
        home.setLatest(gameService.getLatest(4));
        home.setGenres(catalogMapper.findGenresWithCounts());
        home.setCollections(getCollections());
        home.setStats(catalogMapper.getStats());
        return home;
    }

    /** 筛选选项一次返回：类型 8 个、开发商、发行商、主创、平台、年份。 */
    public CatalogFilterOptions getFilterOptions() {
        CatalogFilterOptions options = new CatalogFilterOptions();
        options.setGenres(catalogMapper.findGenresWithCounts());
        options.setDevelopers(catalogMapper.findCompanyOptions(CompanyRef.DEVELOPER));
        options.setPublishers(catalogMapper.findCompanyOptions(CompanyRef.PUBLISHER));
        options.setCreators(catalogMapper.findCreatorOptions());
        options.setPlatforms(catalogMapper.findPlatformOptions());
        options.setYears(catalogMapper.findYearOptions());
        return options;
    }

    /** 游戏库页眉和筛选面板使用的概览数字。 */
    public CatalogStats getStats() {
        return catalogMapper.getStats();
    }

    /**
     * 组装编辑片单。
     * 先取全部片单关系，再一次性取游戏和游戏关联资料，最后按片单分组，避免循环查库。
     */
    public List<CollectionView> getCollections() {
        List<EditorialCollection> collections = catalogMapper.findCollections();
        if (collections.isEmpty()) {
            return List.of();
        }
        List<CollectionGameLink> links = catalogMapper.findCollectionGameLinks();
        Set<Long> gameIds = new LinkedHashSet<>();
        for (CollectionGameLink link : links) {
            gameIds.add(link.getGameId());
        }
        Map<Long, GameView> viewsById = new LinkedHashMap<>();
        for (GameView view : gameService.getGamesByIds(gameIds)) {
            viewsById.put(view.getGame().getId(), view);
        }
        Map<Integer, List<CollectionGameLink>> linksByCollection = new LinkedHashMap<>();
        for (CollectionGameLink link : links) {
            linksByCollection.computeIfAbsent(link.getCollectionId(), ignored -> new ArrayList<>()).add(link);
        }

        List<CollectionView> result = new ArrayList<>();
        for (EditorialCollection collection : collections) {
            CollectionView view = new CollectionView();
            view.setCollection(collection);
            List<CollectionEntry> entries = new ArrayList<>();
            for (CollectionGameLink link : linksByCollection.getOrDefault(collection.getId(), List.of())) {
                GameView game = viewsById.get(link.getGameId());
                if (game != null) {
                    entries.add(new CollectionEntry(game, link.getNote(), link.getDisplayOrder()));
                }
            }
            view.setEntries(entries);
            result.add(view);
        }
        return result;
    }
}
