package com.example.demo.model;

/** 片单与游戏的关系行，note 是编辑给这部作品写的短推荐语。 */
public class CollectionGameLink {
    private Integer collectionId;
    private Long gameId;
    private Integer displayOrder;
    private String note;

    public Integer getCollectionId() { return collectionId; }
    public void setCollectionId(Integer collectionId) { this.collectionId = collectionId; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
