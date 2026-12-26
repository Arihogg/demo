package com.example.demo.model;

/** 游戏与公司的一条关系；role 区分开发商和发行商。 */
public class CompanyRef {
    public static final String DEVELOPER = "DEVELOPER";
    public static final String PUBLISHER = "PUBLISHER";

    private Integer id;
    private Long gameId;
    private String slug;
    private String name;
    private String role;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
