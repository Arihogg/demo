package com.example.demo.dto;

import com.example.demo.model.GameFilter;

import java.util.ArrayList;
import java.util.List;

/** 游戏库页面模型：结果、筛选选项、当前条件与当前标签。 */
public class CatalogPageView {
    private PageResult<GameView> page;
    private CatalogFilterOptions options;
    private GameFilter filter;
    private List<ActiveFilterView> activeFilters = new ArrayList<>();

    public PageResult<GameView> getPage() { return page; }
    public void setPage(PageResult<GameView> page) { this.page = page; }
    public CatalogFilterOptions getOptions() { return options; }
    public void setOptions(CatalogFilterOptions options) { this.options = options; }
    public GameFilter getFilter() { return filter; }
    public void setFilter(GameFilter filter) { this.filter = filter; }
    public List<ActiveFilterView> getActiveFilters() { return activeFilters; }
    public void setActiveFilters(List<ActiveFilterView> activeFilters) { this.activeFilters = activeFilters; }
}
