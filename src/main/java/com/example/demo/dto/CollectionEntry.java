package com.example.demo.dto;

/** 片单里的一部游戏，以及编辑推荐语。 */
public class CollectionEntry {
    private final GameView game;
    private final String note;
    private final int displayOrder;

    public CollectionEntry(GameView game, String note, int displayOrder) {
        this.game = game;
        this.note = note;
        this.displayOrder = displayOrder;
    }

    public GameView getGame() { return game; }
    public String getNote() { return note; }
    public int getDisplayOrder() { return displayOrder; }
}
