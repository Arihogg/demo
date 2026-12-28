package com.example.demo.dto;

import java.util.ArrayList;
import java.util.List;

/** 一部游戏的玩家社区数据：评分汇总、当前用户评分和当前页评论。 */
public class GameCommunityView {
    private double averageRating;
    private long ratingCount;
    private Integer myRating;
    private List<CommentView> comments = new ArrayList<>();
    private long commentCount;
    private int commentPage = 1;
    private int commentSize = 10;
    private int commentTotalPages = 1;
    private String commentSort = "hot";

    public void applyCommentPage(PageResult<CommentView> page) {
        this.comments = page.getItems();
        this.commentCount = page.getTotalElements();
        this.commentPage = page.getPage();
        this.commentSize = page.getSize();
        this.commentTotalPages = page.getTotalPages();
    }

    public boolean getHasPreviousComments() { return commentPage > 1; }
    public boolean getHasNextComments() { return commentPage < commentTotalPages; }
    public int getCommentPageStart() { return Math.max(1, commentPage - 2); }
    public int getCommentPageEnd() { return Math.min(commentTotalPages, commentPage + 2); }
    public String getNextCommentSort() { return "hot".equals(commentSort) ? "time" : "hot"; }
    public String getCommentSortLabel() { return "hot".equals(commentSort) ? "按热度排序" : "按时间排序"; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public long getRatingCount() { return ratingCount; }
    public void setRatingCount(long ratingCount) { this.ratingCount = ratingCount; }
    public Integer getMyRating() { return myRating; }
    public void setMyRating(Integer myRating) { this.myRating = myRating; }
    public List<CommentView> getComments() { return comments; }
    public void setComments(List<CommentView> comments) {
        this.comments = comments == null ? new ArrayList<>() : comments;
    }
    public long getCommentCount() { return commentCount; }
    public int getCommentPage() { return commentPage; }
    public int getCommentSize() { return commentSize; }
    public int getCommentTotalPages() { return commentTotalPages; }
    public String getCommentSort() { return commentSort; }
    public void setCommentSort(String commentSort) {
        this.commentSort = "time".equals(commentSort) ? "time" : "hot";
    }
}
