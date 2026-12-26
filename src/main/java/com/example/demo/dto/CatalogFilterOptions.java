package com.example.demo.dto;

import com.example.demo.model.Genre;

import java.util.ArrayList;
import java.util.List;

/** 游戏库筛选面板所需的全部选项，一次请求加载完，避免页面里逐项查库。 */
public class CatalogFilterOptions {
    private List<Genre> genres = new ArrayList<>();
    private List<FilterOption> developers = new ArrayList<>();
    private List<FilterOption> publishers = new ArrayList<>();
    private List<FilterOption> creators = new ArrayList<>();
    private List<FilterOption> platforms = new ArrayList<>();
    private List<FilterOption> years = new ArrayList<>();

    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public List<FilterOption> getDevelopers() { return developers; }
    public void setDevelopers(List<FilterOption> developers) { this.developers = developers; }
    public List<FilterOption> getPublishers() { return publishers; }
    public void setPublishers(List<FilterOption> publishers) { this.publishers = publishers; }
    public List<FilterOption> getCreators() { return creators; }
    public void setCreators(List<FilterOption> creators) { this.creators = creators; }
    public List<FilterOption> getPlatforms() { return platforms; }
    public void setPlatforms(List<FilterOption> platforms) { this.platforms = platforms; }
    public List<FilterOption> getYears() { return years; }
    public void setYears(List<FilterOption> years) { this.years = years; }
}
