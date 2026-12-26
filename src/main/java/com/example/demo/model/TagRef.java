package com.example.demo.model;

/** 玩法、题材与氛围标签。 */
public class TagRef {
    private Integer id;
    private Long gameId;
    private String slug;
    private String name;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
