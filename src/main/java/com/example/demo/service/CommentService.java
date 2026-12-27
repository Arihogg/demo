package com.example.demo.service;

import com.example.demo.dto.AdminCommentView;
import com.example.demo.dto.CommentView;
import com.example.demo.mapper.CommentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 玩家评论：登录用户可发表评论，并且只能删除自己的评论。 */
@Service
@Transactional(readOnly = true)
public class CommentService {
    public static final int MAX_LENGTH = 1000;

    private final CommentMapper commentMapper;

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    public List<CommentView> getComments(long gameId) {
        return commentMapper.findByGameId(gameId);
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
        String content = rawContent == null ? "" : rawContent.trim();
        if (content.isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (content.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("评论不能超过 " + MAX_LENGTH + " 个字符");
        }
        commentMapper.insert(gameId, userId, content);
    }

    @Transactional
    public boolean deleteOwn(long commentId, long gameId, long userId) {
        return commentMapper.deleteOwn(commentId, gameId, userId) > 0;
    }
}
