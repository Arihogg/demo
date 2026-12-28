package com.example.demo.model;

/** 评论操作目标的最小投影：目标 ID、所属一级评论和作者。 */
public class CommentTarget {
    private Long id;
    private Long parentId;
    private Long userId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
