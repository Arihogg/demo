package com.example.demo.model;

import java.time.LocalDate;

/**
 * game 表的一行数据。
 *
 * <p>这里只放「游戏本身」的字段；类型、公司、主创、评分等一对多关系会在
 * GameService 中批量装配成 GameView，避免一条 SQL 联出很多重复行。</p>
 */
public class Game {
    private Long id;
    private String slug;
    private String title;
    private String titleZh;
    private String tagline;
    private String summary;
    private String description;
    private LocalDate releaseDate;
    private Integer releaseYear;
    private String coverUrl;
    private String heroUrl;
    private String accentColor;
    private Integer averageHours;
    private Integer popularity;
    private boolean featured;
    private Integer featuredRank;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTitleZh() { return titleZh; }
    public void setTitleZh(String titleZh) { this.titleZh = titleZh; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getHeroUrl() { return heroUrl; }
    public void setHeroUrl(String heroUrl) { this.heroUrl = heroUrl; }
    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }
    public Integer getAverageHours() { return averageHours; }
    public void setAverageHours(Integer averageHours) { this.averageHours = averageHours; }
    public Integer getPopularity() { return popularity; }
    public void setPopularity(Integer popularity) { this.popularity = popularity; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public Integer getFeaturedRank() { return featuredRank; }
    public void setFeaturedRank(Integer featuredRank) { this.featuredRank = featuredRank; }
}
