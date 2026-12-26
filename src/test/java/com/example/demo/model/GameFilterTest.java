package com.example.demo.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 不依赖数据库的查询参数清洗测试。 */
class GameFilterTest {

    @Test
    void parsesValidParams() {
        GameFilter filter = GameFilter.from(Map.ofEntries(
                Map.entry("keyword", "  Miyazaki  "),
                Map.entry("genre", "action-adventure"),
                Map.entry("developer", "fromsoftware"),
                Map.entry("publisher", "activision"),
                Map.entry("creator", "hidetaka-miyazaki"),
                Map.entry("platform", "pc"),
                Map.entry("year", "2019"),
                Map.entry("minMc", "85"),
                Map.entry("minIgn", "90"),
                Map.entry("sort", "ign_desc"),
                Map.entry("page", "2"),
                Map.entry("size", "24")
        ));
        assertEquals("Miyazaki", filter.getKeyword());
        assertEquals("action-adventure", filter.getGenre());
        assertEquals(2019, filter.getYear());
        assertEquals(85, filter.getMinMc());
        assertEquals(90, filter.getMinIgn());
        assertEquals("ign_desc", filter.getSort());
        assertEquals(2, filter.getPage());
        assertEquals(24, filter.getSize());
        assertTrue(filter.hasAnyFilter());
    }

    @Test
    void invalidValuesFallBackSafely() {
        GameFilter filter = GameFilter.from(Map.of(
                "keyword", "   ",
                "year", "abc",
                "minMc", "500",
                "minIgn", "-1",
                "sort", "mc_desc; DROP TABLE game",
                "page", "-9",
                "size", "999"
        ));
        assertNull(filter.getKeyword());
        assertNull(filter.getYear());
        assertNull(filter.getMinMc());
        assertNull(filter.getMinIgn());
        assertEquals(GameFilter.DEFAULT_SORT, filter.getSort());
        assertEquals(1, filter.getPage());
        assertEquals(GameFilter.DEFAULT_SIZE, filter.getSize());
        assertFalse(filter.hasAnyFilter());
    }

    @Test
    void queryHelpersPreserveOtherConditions() {
        GameFilter filter = new GameFilter();
        filter.setGenre("rpg");
        filter.setDeveloper("larian-studios");
        filter.setSort("mc_desc");
        filter.setPage(2);
        filter.setSize(24);

        assertEquals("?genre=rpg&sort=mc_desc&size=24", filter.queryStringWithout("developer"));
        assertEquals("?genre=rpg&developer=larian-studios&sort=mc_desc&size=24&page=3",
                filter.queryStringForPage(3));
        assertEquals("?keyword=%E5%BC%80%E6%94%BE%E4%B8%96%E7%95%8C",
                GameFilter.singleParamQuery("keyword", "开放世界"));
    }
}
