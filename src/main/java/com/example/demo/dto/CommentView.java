package com.example.demo.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** 详情页和社区 API 展示的一条评论；一级评论同时携带回复预览或当前回复页。 */
public class CommentView {
    public static final int REPLY_PAGE_SIZE = 10;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Long id;
    private Long parentId;
    private String username;
    private String content;
    private LocalDateTime createdAt;
    private String replyToUsername;
    private long replyCount;
    private long likeCount;
    private boolean likedByCurrentUser;
    private Integer authorRating;
    private List<CommentView> replies = new ArrayList<>();
    private boolean expanded;
    private int replyPage = 1;

    public String getCreatedAtText() {
        return createdAt == null ? "" : createdAt.format(FORMATTER);
    }

    public boolean isReply() { return parentId != null; }
    public boolean getHasMoreReplies() { return !expanded && replyCount > 3; }
    public int getReplyTotalPages() {
        return Math.max(1, (int) ((replyCount + REPLY_PAGE_SIZE - 1) / REPLY_PAGE_SIZE));
    }
    public boolean getHasPreviousReplies() { return expanded && replyPage > 1; }
    public boolean getHasNextReplies() { return expanded && replyPage < getReplyTotalPages(); }
    public int getReplyPageStart() { return Math.max(1, replyPage - 2); }
    public int getReplyPageEnd() { return Math.min(getReplyTotalPages(), replyPage + 2); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getReplyToUsername() { return replyToUsername; }
    public void setReplyToUsername(String replyToUsername) { this.replyToUsername = replyToUsername; }
    public long getReplyCount() { return replyCount; }
    public void setReplyCount(long replyCount) { this.replyCount = replyCount; }
    public long getLikeCount() { return likeCount; }
    public void setLikeCount(long likeCount) { this.likeCount = likeCount; }
    public boolean isLikedByCurrentUser() { return likedByCurrentUser; }
    public void setLikedByCurrentUser(boolean likedByCurrentUser) { this.likedByCurrentUser = likedByCurrentUser; }
    public Integer getAuthorRating() { return authorRating; }
    public void setAuthorRating(Integer authorRating) { this.authorRating = authorRating; }
    public List<CommentView> getReplies() { return replies; }
    public void setReplies(List<CommentView> replies) {
        this.replies = replies == null ? new ArrayList<>() : replies;
    }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
    public int getReplyPage() { return replyPage; }
    public void setReplyPage(int replyPage) { this.replyPage = replyPage; }
}
