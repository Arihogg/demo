package com.example.demo.dto;

/** 一部游戏的玩家评分汇总。 */
public class RatingSummary {
    private double averageRating;
    private long ratingCount;

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public long getRatingCount() { return ratingCount; }
    public void setRatingCount(long ratingCount) { this.ratingCount = ratingCount; }
}
