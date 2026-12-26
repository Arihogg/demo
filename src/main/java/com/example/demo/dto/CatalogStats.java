package com.example.demo.dto;

/** 首页和游戏库页眉用到的轻量统计。 */
public class CatalogStats {
    private long gameCount;
    private long criticReviewCount;
    private long genreCount;
    private long creatorCount;
    private long companyCount;

    public long getGameCount() { return gameCount; }
    public void setGameCount(long gameCount) { this.gameCount = gameCount; }
    public long getCriticReviewCount() { return criticReviewCount; }
    public void setCriticReviewCount(long criticReviewCount) { this.criticReviewCount = criticReviewCount; }
    public long getGenreCount() { return genreCount; }
    public void setGenreCount(long genreCount) { this.genreCount = genreCount; }
    public long getCreatorCount() { return creatorCount; }
    public void setCreatorCount(long creatorCount) { this.creatorCount = creatorCount; }
    public long getCompanyCount() { return companyCount; }
    public void setCompanyCount(long companyCount) { this.companyCount = companyCount; }
}
