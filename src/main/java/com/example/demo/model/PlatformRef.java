package com.example.demo.model;

/** 游戏支持平台。 */
public class PlatformRef {
    private Integer id;
    private Long gameId;
    private String slug;
    private String name;
    private String shortName;
    private Integer displayOrder;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getShortName() { return shortName; }
    public void setShortName(String shortName) { this.shortName = shortName; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
}
