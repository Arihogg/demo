package com.example.demo;

import com.example.demo.dto.CatalogFilterOptions;
import com.example.demo.dto.GameDetailView;
import com.example.demo.dto.GameView;
import com.example.demo.dto.HomeViewModel;
import com.example.demo.dto.PageResult;
import com.example.demo.exception.GameNotFoundException;
import com.example.demo.model.GameFilter;
import com.example.demo.model.MusicTrack;
import com.example.demo.service.CatalogService;
import com.example.demo.service.GameService;
import com.example.demo.service.MusicService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 连接真实 gameatlas 数据库的集成测试。
 * 运行前请确认 database/schema.sql 与 seed.sql 已导入（见 README）。
 */
@SpringBootTest
class FrameApplicationTests {

    @Autowired
    private GameService gameService;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private MusicService musicService;

    @Test
    void homeHasCuratedSectionsAndRealStats() {
        HomeViewModel home = catalogService.getHome();
        assertEquals(4, home.getFeatured().size());
        assertEquals("clair-obscur-expedition-33", home.getHero().getGame().getSlug());
        assertEquals(8, home.getTopRated().size());
        assertEquals(8, home.getGenres().size());
        assertEquals(3, home.getCollections().size());
        assertTrue(home.getCollections().stream().allMatch(collection -> collection.getEntries().size() == 4));
        assertEquals(24, home.getStats().getGameCount());
        assertTrue(home.getStats().getCriticReviewCount() > 1000);
    }

    @Test
    void searchClampsPageAndNarrowsByFilters() {
        GameFilter filter = GameFilter.from(Map.of("page", "999", "keyword", "不存在"));
        PageResult<GameView> empty = gameService.search(filter);
        assertEquals(1, empty.getPage());
        assertEquals(0, empty.getTotalElements());
        assertTrue(empty.getItems().isEmpty());

        GameFilter normal = GameFilter.from(Map.of("page", "999"));
        PageResult<GameView> page = gameService.search(normal);
        assertEquals(24, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
        assertEquals(2, page.getPage());
        assertEquals(12, page.getItems().size());
        assertEquals(2, normal.getPage());

        GameFilter combined = GameFilter.from(Map.of("developer", "fromsoftware", "genre", "action-adventure"));
        PageResult<GameView> narrowed = gameService.search(combined);
        assertEquals(1, narrowed.getTotalElements());
        assertEquals("sekiro", narrowed.getItems().get(0).getGame().getSlug());
    }

    @Test
    void scoresAreOrderedCorrectlyAndNeverMerged() {
        PageResult<GameView> page = gameService.search(GameFilter.from(Map.of("sort", "mc_desc", "size", "24")));
        List<GameView> items = page.getItems();
        assertEquals("disco-elysium", items.get(0).getGame().getSlug());
        for (int i = 1; i < items.size(); i++) {
            assertTrue(items.get(i - 1).getMc().getScore().compareTo(items.get(i).getMc().getScore()) >= 0,
                    "Metacritic 分数应从高到低排列");
        }
        assertEquals("97", items.get(0).getMc().getScoreText());
        assertEquals("10.0", items.get(0).getIgn().getScoreText());
    }

    @Test
    void detailContainsScoresParagraphsAndThreeSimilarGames() {
        GameDetailView detail = gameService.getDetail("elden-ring");
        assertEquals("艾尔登法环", detail.getGame().getGame().getTitleZh());
        assertEquals("94", detail.getGame().getMc().getScoreText());
        assertEquals("10.0", detail.getGame().getIgn().getScoreText());
        assertEquals(63, detail.getGame().getMc().getReviewCount());
        assertEquals(3, detail.getParagraphs().size());
        assertEquals(3, detail.getSimilar().size());
        assertNotNull(detail.getGame().getPrimaryGenre());
        assertFalse(detail.getGame().getDevelopers().isEmpty());
        assertFalse(detail.getGame().getCreators().isEmpty());
    }

    @Test
    void unknownSlugThrowsDomainException() {
        assertThrows(GameNotFoundException.class, () -> gameService.getDetail("not-in-the-library"));
    }

    @Test
    void filterOptionsCountsMatchSeededRelations() {
        CatalogFilterOptions options = catalogService.getFilterOptions();
        assertEquals(8, options.getGenres().size());
        assertEquals(23, options.getCreators().size());
        assertEquals(6, options.getPlatforms().size());
        assertEquals(10, options.getYears().size());
        assertEquals(36, options.getGenres().stream().mapToInt(genre -> genre.getGameCount().intValue()).sum());
        assertTrue(options.getDevelopers().stream().anyMatch(option ->
                "fromsoftware".equals(option.getValue()) && option.getCount() == 2));
    }

    @Test
    void radioPlaylistHasFourOrderedCcByTracks() {
        List<MusicTrack> playlist = musicService.getPlaylist();
        assertEquals(4, playlist.size());
        assertEquals("quiet-reflections", playlist.get(0).getSlug());
        assertEquals("receipt-in-the-slot", playlist.get(3).getSlug());
        assertTrue(playlist.stream().allMatch(track -> "FreeVibeVault".equals(track.getArtist())));
        assertTrue(playlist.stream().allMatch(track -> "CC BY 4.0".equals(track.getLicenseCode())));
        assertTrue(playlist.stream().allMatch(track -> track.getAttribution().contains("creativecommons.org/licenses/by/4.0")));
        assertTrue(playlist.stream().allMatch(track -> track.getDurationSeconds() > 100));
        assertEquals("2:57", playlist.get(0).getDurationText());
    }
}
