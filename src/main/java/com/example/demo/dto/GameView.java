package com.example.demo.dto;

import com.example.demo.model.CompanyRef;
import com.example.demo.model.CreatorRef;
import com.example.demo.model.Game;
import com.example.demo.model.Genre;
import com.example.demo.model.PlatformRef;
import com.example.demo.model.Score;
import com.example.demo.model.TagRef;

import java.util.ArrayList;
import java.util.List;

/**
 * 展示层使用的游戏聚合对象。
 *
 * <p>数据库仍是规范化的多张表；这里在 Service 层用「批量查询 + 内存装配」
 * 把一部游戏需要的关联资料组装好，页面和 API 都不必再访问数据库。</p>
 */
public class GameView {
    private Game game;
    private List<Genre> genres = new ArrayList<>();
    private List<CompanyRef> developers = new ArrayList<>();
    private List<CompanyRef> publishers = new ArrayList<>();
    private List<CreatorRef> creators = new ArrayList<>();
    private List<PlatformRef> platforms = new ArrayList<>();
    private List<TagRef> tags = new ArrayList<>();
    private List<Score> scores = new ArrayList<>();

    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public List<CompanyRef> getDevelopers() { return developers; }
    public void setDevelopers(List<CompanyRef> developers) { this.developers = developers; }
    public List<CompanyRef> getPublishers() { return publishers; }
    public void setPublishers(List<CompanyRef> publishers) { this.publishers = publishers; }
    public List<CreatorRef> getCreators() { return creators; }
    public void setCreators(List<CreatorRef> creators) { this.creators = creators; }
    public List<PlatformRef> getPlatforms() { return platforms; }
    public void setPlatforms(List<PlatformRef> platforms) { this.platforms = platforms; }
    public List<TagRef> getTags() { return tags; }
    public void setTags(List<TagRef> tags) { this.tags = tags; }
    public List<Score> getScores() { return scores; }
    public void setScores(List<Score> scores) { this.scores = scores; }

    /** 取 Metacritic 评分；模板里直接写 game.mc.scoreText。 */
    public Score getMc() {
        return scores.stream().filter(score -> "METACRITIC".equals(score.getSourceCode())).findFirst().orElse(null);
    }

    /** 取 IGN 评分。 */
    public Score getIgn() {
        return scores.stream().filter(score -> "IGN".equals(score.getSourceCode())).findFirst().orElse(null);
    }

    public Genre getPrimaryGenre() {
        return genres.isEmpty() ? null : genres.get(0);
    }
}
