package com.example.demo.dto;

import java.util.ArrayList;
import java.util.List;

/** 一部游戏的玩家社区数据：评分汇总、当前用户评分和评论。 */
public class GameCommunityView {
    private double averageRating;
    private long ratingCount;
    private Integer myRating;
    private List<CommentView> comments = new ArrayList<>();

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public long getRatingCount() { return ratingCount; }
    public void setRatingCount(long ratingCount) { this.ratingCount = ratingCount; }
    public Integer getMyRating() { return myRating; }
    public void setMyRating(Integer myRating) { this.myRating = myRating; }
    public List<CommentView> getComments() { return comments; }
    public void setComments(List<CommentView> comments) { this.comments = comments == null ? new ArrayList<>() : comments; }
}
