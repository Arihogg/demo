package com.example.demo.service;

import com.example.demo.dto.AdminCommentView;
import com.example.demo.dto.CommentView;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.ReplyCreateResult;
import com.example.demo.mapper.CommentMapper;
import com.example.demo.model.CommentTarget;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 玩家评论：点赞、一级评论排序与分页、回复预览与回复分页。 */
@Service
@Transactional(readOnly = true)
public class CommentService {
    public static final int MAX_LENGTH = 1000;
    public static final int COMMENT_PAGE_SIZE = 10;
    public static final int REPLY_PREVIEW_SIZE = 3;
    public static final String SORT_HOT = "hot";
    public static final String SORT_TIME = "time";

    private final CommentMapper commentMapper;

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    /** 兼容原有调用：匿名查看默认按热度排序的第一页一级评论。 */
    public List<CommentView> getComments(long gameId) {
        return getCommentPage(gameId, null, 1, null, 1, SORT_HOT).getItems();
    }

    /** 兼容原有调用：匿名查看、默认按热度排序。 */
    public PageResult<CommentView> getCommentPage(long gameId, int requestedPage,
                                                   Long replyThreadId, int requestedReplyPage) {
        return getCommentPage(gameId, null, requestedPage, replyThreadId, requestedReplyPage, SORT_HOT);
    }

    /**
     * 一级评论每页 10 条，可按自身点赞热度或发布时间排序；回复始终按时间正序排列。
     * replyThreadId 只会展开当前页中真实存在的一级评论，不会加载任意楼层的回复。
     */
    public PageResult<CommentView> getCommentPage(long gameId, Long userId, int requestedPage,
                                                   Long replyThreadId, int requestedReplyPage,
                                                   String requestedSort) {
        String sort = normalizeSort(requestedSort);
        long total = commentMapper.countRoots(gameId);
        int totalPages = totalPages(total, COMMENT_PAGE_SIZE);
        int page = Math.min(normalizePage(requestedPage), totalPages);
        List<CommentView> roots = total == 0
                ? List.of()
                : commentMapper.findRootPage(gameId, userId, sort,
                        COMMENT_PAGE_SIZE, (page - 1) * COMMENT_PAGE_SIZE);
        attachReplyPreviews(roots, userId);

        if (replyThreadId != null) {
            roots.stream()
                    .filter(comment -> replyThreadId.equals(comment.getId()))
                    .findFirst()
                    .ifPresent(root -> expandReplies(root, requestedReplyPage, userId));
        }
        return new PageResult<>(roots, page, COMMENT_PAGE_SIZE, total, totalPages);
    }

    private void attachReplyPreviews(List<CommentView> roots, Long userId) {
        List<Long> idsWithReplies = roots.stream()
                .filter(root -> root.getReplyCount() > 0)
                .map(CommentView::getId)
                .toList();
        if (idsWithReplies.isEmpty()) {
            return;
        }
        for (CommentView reply : commentMapper.findReplyPreviews(idsWithReplies, userId)) {
            roots.stream()
                    .filter(root -> root.getId().equals(reply.getParentId()))
                    .findFirst()
                    .ifPresent(root -> root.getReplies().add(reply));
        }
    }

    private void expandReplies(CommentView root, int requestedPage, Long userId) {
        int totalPages = root.getReplyTotalPages();
        int page = Math.min(normalizePage(requestedPage), totalPages);
        root.setExpanded(true);
        root.setReplyPage(page);
        root.setReplies(root.getReplyCount() == 0
                ? List.of()
                : commentMapper.findReplyPage(root.getId(), userId, CommentView.REPLY_PAGE_SIZE,
                        (page - 1) * CommentView.REPLY_PAGE_SIZE));
    }

    public List<AdminCommentView> getAllForAdmin() {
        return commentMapper.findAllForAdmin();
    }

    public long countAllComments() {
        return commentMapper.countAll();
    }

    @Transactional
    public boolean deleteAny(long commentId) {
        return commentMapper.deleteAny(commentId) > 0;
    }

    @Transactional
    public void addComment(long gameId, long userId, String rawContent) {
        commentMapper.insert(gameId, userId, validateContent(rawContent));
    }

    /**
     * 回复一级评论或某条回复。所有回复都挂在同一个 parentId 下，
     * replyToId 只记录直接回复对象，用于显示“回复 @用户名”。
     */
    @Transactional
    public ReplyCreateResult addReply(long gameId, long userId, long targetCommentId, String rawContent) {
        CommentTarget target = commentMapper.findTarget(targetCommentId, gameId);
        if (target == null || target.getId() == null) {
            throw new IllegalArgumentException("要回复的评论不存在或已被删除");
        }
        String content = validateContent(rawContent);
        long rootId = target.getParentId() == null ? target.getId() : target.getParentId();
        commentMapper.insertReply(gameId, userId, rootId, target.getId(), content);
        long replyCount = commentMapper.countReplies(rootId);
        int page = totalPages(replyCount, CommentView.REPLY_PAGE_SIZE);
        return new ReplyCreateResult(rootId, page);
    }

    /**
     * 切换当前用户对一级评论或回复的点赞状态。
     *
     * @return true 表示本次点赞，false 表示本次取消点赞
     */
    @Transactional
    public boolean toggleLike(long gameId, long userId, long commentId) {
        CommentTarget target = commentMapper.findTarget(commentId, gameId);
        if (target == null || target.getId() == null) {
            throw new IllegalArgumentException("评论不存在或已被删除");
        }
        if (target.getUserId() != null && target.getUserId() == userId) {
            throw new IllegalArgumentException("不能给自己点赞");
        }
        if (commentMapper.insertLikeIgnore(commentId, userId) > 0) {
            return true;
        }
        commentMapper.deleteLike(commentId, userId);
        return false;
    }

    @Transactional
    public boolean deleteOwn(long commentId, long gameId, long userId) {
        return commentMapper.deleteOwn(commentId, gameId, userId) > 0;
    }

    public static String normalizeSort(String sort) {
        return SORT_TIME.equals(sort) ? SORT_TIME : SORT_HOT;
    }

    private static String validateContent(String rawContent) {
        String content = rawContent == null ? "" : rawContent.trim();
        if (content.isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (content.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("评论不能超过 " + MAX_LENGTH + " 个字符");
        }
        return content;
    }

    private static int normalizePage(int page) {
        return Math.max(1, page);
    }

    private static int totalPages(long total, int size) {
        return Math.max(1, (int) ((total + size - 1) / size));
    }
}
