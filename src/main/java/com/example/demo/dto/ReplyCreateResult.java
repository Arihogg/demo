package com.example.demo.dto;

/** 新回复保存后的返回位置，供表单重定向到该回复所在的最后一页。 */
public class ReplyCreateResult {
    private final long rootCommentId;
    private final int page;

    public ReplyCreateResult(long rootCommentId, int page) {
        this.rootCommentId = rootCommentId;
        this.page = page;
    }

    public long getRootCommentId() { return rootCommentId; }
    public int getPage() { return page; }
}
