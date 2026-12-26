package com.example.demo.model;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 游戏库的一次查询条件。
 *
 * <p>页面 Controller 和 REST API 共用这个对象：参数在这里统一清洗，
 * Service 和 Mapper 就不需要关心“页面传了空字符串”这类细节。
 * 其中 sort 只允许白名单值，避免把用户输入直接拼进 ORDER BY。</p>
 */
public class GameFilter {
    public static final int DEFAULT_SIZE = 12;
    public static final int MAX_SIZE = 24;
    public static final String DEFAULT_SORT = "recommended";
    public static final Map<String, String> SORT_OPTIONS;

    static {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("recommended", "综合推荐");
        sorts.put("mc_desc", "Metacritic 评分从高到低");
        sorts.put("ign_desc", "IGN 评分从高到低");
        sorts.put("release_desc", "最新发售");
        sorts.put("title_asc", "名称 A–Z");
        SORT_OPTIONS = Collections.unmodifiableMap(sorts);
    }

    private String keyword;
    private String genre;
    private String developer;
    private String publisher;
    private String creator;
    private String platform;
    private Integer year;
    private Integer minMc;
    private Integer minIgn;
    private String sort = DEFAULT_SORT;
    private int page = 1;
    private int size = DEFAULT_SIZE;

    /** 从页面 / API 的原始参数构造，非法数字直接忽略而不是抛 500。 */
    public static GameFilter from(Map<String, String> params) {
        GameFilter filter = new GameFilter();
        if (params == null) {
            return filter;
        }
        filter.setKeyword(trimToNull(params.get("keyword")));
        filter.setGenre(trimToNull(params.get("genre")));
        filter.setDeveloper(trimToNull(params.get("developer")));
        filter.setPublisher(trimToNull(params.get("publisher")));
        filter.setCreator(trimToNull(params.get("creator")));
        filter.setPlatform(trimToNull(params.get("platform")));

        Integer year = parseInt(params.get("year"));
        if (year != null && year >= 1950 && year <= 2100) {
            filter.setYear(year);
        }
        Integer minMc = parseInt(params.get("minMc"));
        if (minMc != null && minMc > 0 && minMc <= 100) {
            filter.setMinMc(minMc);
        }
        Integer minIgn = parseInt(params.get("minIgn"));
        if (minIgn != null && minIgn > 0 && minIgn <= 100) {
            filter.setMinIgn(minIgn);
        }

        String sort = trimToNull(params.get("sort"));
        if (sort != null && SORT_OPTIONS.containsKey(sort)) {
            filter.setSort(sort);
        }
        int page = parseIntOrDefault(params.get("page"), 1);
        filter.setPage(Math.max(1, page));
        int size = parseIntOrDefault(params.get("size"), DEFAULT_SIZE);
        filter.setSize(size < 6 || size > MAX_SIZE ? DEFAULT_SIZE : size);
        return filter;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
    }

    private static Integer parseInt(String value) {
        try {
            return value == null || value.isBlank() ? null : Integer.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static int parseIntOrDefault(String value, int fallback) {
        Integer parsed = parseInt(value);
        return parsed == null ? fallback : parsed;
    }

    private Map<String, String> baseParams() {
        Map<String, String> params = new LinkedHashMap<>();
        putIfPresent(params, "keyword", keyword);
        putIfPresent(params, "genre", genre);
        putIfPresent(params, "developer", developer);
        putIfPresent(params, "publisher", publisher);
        putIfPresent(params, "creator", creator);
        putIfPresent(params, "platform", platform);
        putIfPresent(params, "year", year);
        putIfPresent(params, "minMc", minMc);
        putIfPresent(params, "minIgn", minIgn);
        if (sort != null && !DEFAULT_SORT.equals(sort)) {
            params.put("sort", sort);
        }
        if (size != DEFAULT_SIZE) {
            params.put("size", String.valueOf(size));
        }
        return params;
    }

    private static void putIfPresent(Map<String, String> params, String key, Object value) {
        if (value != null && !String.valueOf(value).isBlank()) {
            params.put(key, String.valueOf(value));
        }
    }

    /** 生成当前筛选 + 指定页码的查询串，供列表分页链接复用。 */
    public String queryStringForPage(int targetPage) {
        Map<String, String> params = baseParams();
        if (targetPage > 1) {
            params.put("page", String.valueOf(targetPage));
        }
        return encode(params);
    }

    /** 生成“去掉某一个筛选条件、回到第一页”的查询串，用于已选条件标签。 */
    public String queryStringWithout(String key) {
        Map<String, String> params = baseParams();
        params.remove(key);
        return encode(params);
    }

    /** 生成只保留一个筛选条件的链接，例如首页类型块跳到游戏库。 */
    public static String singleParamQuery(String key, String value) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put(key, value);
        return encode(params);
    }

    private static String encode(Map<String, String> params) {
        if (params.isEmpty()) {
            return "";
        }
        StringBuilder query = new StringBuilder("?");
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) {
                query.append('&');
            }
            first = false;
            query.append(encodePart(entry.getKey())).append('=').append(encodePart(entry.getValue()));
        }
        return query.toString();
    }

    private static String encodePart(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public boolean hasAnyFilter() {
        return keyword != null || genre != null || developer != null || publisher != null
                || creator != null || platform != null || year != null || minMc != null || minIgn != null;
    }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public String getCreator() { return creator; }
    public void setCreator(String creator) { this.creator = creator; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public Integer getMinMc() { return minMc; }
    public void setMinMc(Integer minMc) { this.minMc = minMc; }
    public Integer getMinIgn() { return minIgn; }
    public void setMinIgn(Integer minIgn) { this.minIgn = minIgn; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    // 给 Thymeleaf 下拉框做 selected 比较用：统一成字符串，避免 Integer / String 混比。
    public String getYearValue() { return year == null ? null : String.valueOf(year); }
    public String getMinMcValue() { return minMc == null ? null : String.valueOf(minMc); }
    public String getMinIgnValue() { return minIgn == null ? null : String.valueOf(minIgn); }
}
