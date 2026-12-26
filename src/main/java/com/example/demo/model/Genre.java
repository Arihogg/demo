package com.example.demo.model;

/** 游戏类型：既用于列表筛选，也用于首页的彩色分类入口。 */
public class Genre {
    private Integer id;
    private Long gameId;
    private String slug;
    private String name;
    private String nameEn;
    private String description;
    private String accentColor;
    private Integer displayOrder;
    private Long gameCount;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public Long getGameCount() { return gameCount; }
    public void setGameCount(Long gameCount) { this.gameCount = gameCount; }
}
