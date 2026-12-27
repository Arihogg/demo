package com.example.demo.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 管理后台新增 / 编辑游戏的表单对象。 */
public class AdminGameForm {
    private Long id;

    private String slug;
    private String title;
    private String titleZh;
    private String tagline;
    private String summary;
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate releaseDate;

    private String coverUrl;
    private String heroUrl;
    private String accentColor = "#D8FF3E";
    private Integer averageHours = 10;
    private Integer popularity = 50;
    private boolean featured;
    private Integer featuredRank;

    private Integer mcScore;
    private Integer mcReviewCount = 1;
    private String mcPlatformLabel = "PC";
    private String mcSourceUrl;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate mcScoreDate = LocalDate.now();

    private Integer ignScore;
    private Integer ignReviewCount = 1;
    private String ignPlatformLabel = "PC";
    private String ignSourceUrl;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ignScoreDate = LocalDate.now();

    private List<String> genreSlugs = new ArrayList<>();
    private List<String> platformSlugs = new ArrayList<>();
    private List<String> tagSlugs = new ArrayList<>();
    private List<String> developerSlugs = new ArrayList<>();
    private List<String> publisherSlugs = new ArrayList<>();
    private List<String> creatorSlugs = new ArrayList<>();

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
    public Integer getMcScore() { return mcScore; }
    public void setMcScore(Integer mcScore) { this.mcScore = mcScore; }
    public Integer getMcReviewCount() { return mcReviewCount; }
    public void setMcReviewCount(Integer mcReviewCount) { this.mcReviewCount = mcReviewCount; }
    public String getMcPlatformLabel() { return mcPlatformLabel; }
    public void setMcPlatformLabel(String mcPlatformLabel) { this.mcPlatformLabel = mcPlatformLabel; }
    public String getMcSourceUrl() { return mcSourceUrl; }
    public void setMcSourceUrl(String mcSourceUrl) { this.mcSourceUrl = mcSourceUrl; }
    public LocalDate getMcScoreDate() { return mcScoreDate; }
    public void setMcScoreDate(LocalDate mcScoreDate) { this.mcScoreDate = mcScoreDate; }
    public Integer getIgnScore() { return ignScore; }
    public void setIgnScore(Integer ignScore) { this.ignScore = ignScore; }
    public Integer getIgnReviewCount() { return ignReviewCount; }
    public void setIgnReviewCount(Integer ignReviewCount) { this.ignReviewCount = ignReviewCount; }
    public String getIgnPlatformLabel() { return ignPlatformLabel; }
    public void setIgnPlatformLabel(String ignPlatformLabel) { this.ignPlatformLabel = ignPlatformLabel; }
    public String getIgnSourceUrl() { return ignSourceUrl; }
    public void setIgnSourceUrl(String ignSourceUrl) { this.ignSourceUrl = ignSourceUrl; }
    public LocalDate getIgnScoreDate() { return ignScoreDate; }
    public void setIgnScoreDate(LocalDate ignScoreDate) { this.ignScoreDate = ignScoreDate; }
    public List<String> getGenreSlugs() { return genreSlugs; }
    public void setGenreSlugs(List<String> genreSlugs) { this.genreSlugs = genreSlugs == null ? new ArrayList<>() : genreSlugs; }
    public List<String> getPlatformSlugs() { return platformSlugs; }
    public void setPlatformSlugs(List<String> platformSlugs) { this.platformSlugs = platformSlugs == null ? new ArrayList<>() : platformSlugs; }
    public List<String> getTagSlugs() { return tagSlugs; }
    public void setTagSlugs(List<String> tagSlugs) { this.tagSlugs = tagSlugs == null ? new ArrayList<>() : tagSlugs; }
    public List<String> getDeveloperSlugs() { return developerSlugs; }
    public void setDeveloperSlugs(List<String> developerSlugs) { this.developerSlugs = developerSlugs == null ? new ArrayList<>() : developerSlugs; }
    public List<String> getPublisherSlugs() { return publisherSlugs; }
    public void setPublisherSlugs(List<String> publisherSlugs) { this.publisherSlugs = publisherSlugs == null ? new ArrayList<>() : publisherSlugs; }
    public List<String> getCreatorSlugs() { return creatorSlugs; }
    public void setCreatorSlugs(List<String> creatorSlugs) { this.creatorSlugs = creatorSlugs == null ? new ArrayList<>() : creatorSlugs; }
}
