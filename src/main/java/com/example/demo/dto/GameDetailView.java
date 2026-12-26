package com.example.demo.dto;

import java.util.ArrayList;
import java.util.List;

/** 游戏详情页模型：主体、已拆段的简介、相似游戏。 */
public class GameDetailView {
    private GameView game;
    private List<String> paragraphs = new ArrayList<>();
    private List<GameView> similar = new ArrayList<>();

    public GameView getGame() { return game; }
    public void setGame(GameView game) { this.game = game; }
    public List<String> getParagraphs() { return paragraphs; }
    public void setParagraphs(List<String> paragraphs) { this.paragraphs = paragraphs; }
    public List<GameView> getSimilar() { return similar; }
    public void setSimilar(List<GameView> similar) { this.similar = similar; }
}
