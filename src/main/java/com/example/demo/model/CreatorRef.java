package com.example.demo.model;

/** 制作人 / 总监 / 主创与游戏的关系，并保留其在本作中的身份。 */
public class CreatorRef {
    private Integer id;
    private Long gameId;
    private String slug;
    private String name;
    private String roleLabel;
    private Integer displayOrder;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRoleLabel() { return roleLabel; }
    public void setRoleLabel(String roleLabel) { this.roleLabel = roleLabel; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
}
