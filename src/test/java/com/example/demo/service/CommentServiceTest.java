package com.example.demo.service;

import com.example.demo.dto.CommentView;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.ReplyCreateResult;
import com.example.demo.mapper.CommentMapper;
import com.example.demo.model.CommentTarget;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {
    @Mock
    private CommentMapper commentMapper;
    @InjectMocks
    private CommentService commentService;

    @Test
    void trimsContentBeforeInsert() {
        commentService.addComment(1L, 2L, "  很好玩  ");
        verify(commentMapper).insert(1L, 2L, "很好玩");
    }

    @Test
    void rejectsBlankOrOversizedContent() {
        assertThrows(IllegalArgumentException.class,
                () -> commentService.addComment(1L, 2L, "   "));
        assertThrows(IllegalArgumentException.class,
                () -> commentService.addComment(1L, 2L, "x".repeat(CommentService.MAX_LENGTH + 1)));
        verifyNoInteractions(commentMapper);
    }

    @Test
    void deleteUsesAllOwnershipConditions() {
        when(commentMapper.deleteOwn(10L, 1L, 2L)).thenReturn(1);
        assertTrue(commentService.deleteOwn(10L, 1L, 2L));

        when(commentMapper.deleteOwn(11L, 1L, 2L)).thenReturn(0);
        assertFalse(commentService.deleteOwn(11L, 1L, 2L));
    }

    @Test
    void clampsRootPageAndAttachesThreeReplyPreviews() {
        CommentView root = comment(10L, null);
        root.setReplyCount(5);
        when(commentMapper.countRoots(1L)).thenReturn(23L);
        when(commentMapper.findRootPage(1L, null, "hot", 10, 20)).thenReturn(List.of(root));
        when(commentMapper.findReplyPreviews(List.of(10L), null)).thenReturn(List.of(
                comment(21L, 10L), comment(22L, 10L), comment(23L, 10L)));

        PageResult<CommentView> result = commentService.getCommentPage(1L, 99, null, 1);

        assertEquals(3, result.getPage());
        assertEquals(3, result.getTotalPages());
        assertEquals(23L, result.getTotalElements());
        assertEquals(10, result.getSize());
        assertEquals(3, root.getReplies().size());
        assertTrue(root.getHasMoreReplies());
        verify(commentMapper).findRootPage(1L, null, "hot", 10, 20);
        verify(commentMapper).findReplyPreviews(List.of(10L), null);
    }

    @Test
    void expandsOnlyRequestedReplyPage() {
        CommentView root = comment(10L, null);
        root.setReplyCount(25);
        when(commentMapper.countRoots(1L)).thenReturn(1L);
        when(commentMapper.findRootPage(1L, null, "hot", 10, 0)).thenReturn(List.of(root));
        when(commentMapper.findReplyPreviews(List.of(10L), null)).thenReturn(List.of());
        when(commentMapper.findReplyPage(10L, null, 10, 10)).thenReturn(List.of(comment(31L, 10L)));

        PageResult<CommentView> result = commentService.getCommentPage(1L, 1, 10L, 2);

        CommentView expanded = result.getItems().get(0);
        assertTrue(expanded.isExpanded());
        assertEquals(2, expanded.getReplyPage());
        assertEquals(3, expanded.getReplyTotalPages());
        assertTrue(expanded.getHasPreviousReplies());
        assertTrue(expanded.getHasNextReplies());
        assertEquals(1, expanded.getReplies().size());
        assertEquals(31L, expanded.getReplies().get(0).getId());
        verify(commentMapper).findReplyPage(10L, null, 10, 10);
    }

    @Test
    void passesCurrentUserAndTimeSortToRootAndReplyQueries() {
        CommentView root = comment(10L, null);
        root.setReplyCount(1);
        when(commentMapper.countRoots(1L)).thenReturn(1L);
        when(commentMapper.findRootPage(1L, 7L, "time", 10, 0)).thenReturn(List.of(root));
        when(commentMapper.findReplyPreviews(List.of(10L), 7L)).thenReturn(List.of(comment(21L, 10L)));
        when(commentMapper.findReplyPage(10L, 7L, 10, 0)).thenReturn(List.of(comment(21L, 10L)));

        commentService.getCommentPage(1L, 7L, 1, 10L, 1, "time");

        verify(commentMapper).findRootPage(1L, 7L, "time", 10, 0);
        verify(commentMapper).findReplyPreviews(List.of(10L), 7L);
        verify(commentMapper).findReplyPage(10L, 7L, 10, 0);
    }

    @Test
    void normalizesUnknownSortToHot() {
        assertEquals("hot", CommentService.normalizeSort("unknown"));
        assertEquals("hot", CommentService.normalizeSort(null));
        assertEquals("time", CommentService.normalizeSort("time"));
    }

    @Test
    void replyToRootUsesRootAsBothParentAndDirectTarget() {
        when(commentMapper.findTarget(10L, 1L)).thenReturn(target(10L, null, 1L));
        when(commentMapper.countReplies(10L)).thenReturn(4L);

        ReplyCreateResult result = commentService.addReply(1L, 2L, 10L, "  同意  ");

        verify(commentMapper).insertReply(1L, 2L, 10L, 10L, "同意");
        assertEquals(10L, result.getRootCommentId());
        assertEquals(1, result.getPage());
    }

    @Test
    void replyToReplyKeepsRootAndReturnsLastReplyPage() {
        when(commentMapper.findTarget(21L, 1L)).thenReturn(target(21L, 10L, 1L));
        when(commentMapper.countReplies(10L)).thenReturn(11L);

        ReplyCreateResult result = commentService.addReply(1L, 2L, 21L, "补充一点");

        verify(commentMapper).insertReply(1L, 2L, 10L, 21L, "补充一点");
        assertEquals(10L, result.getRootCommentId());
        assertEquals(2, result.getPage());
    }

    @Test
    void rejectsReplyTargetFromAnotherGameOrMissingComment() {
        when(commentMapper.findTarget(99L, 1L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> commentService.addReply(1L, 2L, 99L, "不应保存"));

        verify(commentMapper).findTarget(99L, 1L);
        verifyNoMoreInteractions(commentMapper);
    }

    @Test
    void firstLikeInsertsAndReturnsLiked() {
        when(commentMapper.findTarget(10L, 1L)).thenReturn(target(10L, null, 1L));
        when(commentMapper.insertLikeIgnore(10L, 2L)).thenReturn(1);

        assertTrue(commentService.toggleLike(1L, 2L, 10L));

        verify(commentMapper).insertLikeIgnore(10L, 2L);
        verify(commentMapper, never()).deleteLike(10L, 2L);
    }

    @Test
    void repeatedLikeDeletesAndReturnsUnliked() {
        when(commentMapper.findTarget(10L, 1L)).thenReturn(target(10L, null, 1L));
        when(commentMapper.insertLikeIgnore(10L, 2L)).thenReturn(0);
        when(commentMapper.deleteLike(10L, 2L)).thenReturn(1);

        assertFalse(commentService.toggleLike(1L, 2L, 10L));

        verify(commentMapper).insertLikeIgnore(10L, 2L);
        verify(commentMapper).deleteLike(10L, 2L);
    }

    @Test
    void rejectsLikingOwnCommentWithExactMessage() {
        when(commentMapper.findTarget(10L, 1L)).thenReturn(target(10L, null, 2L));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> commentService.toggleLike(1L, 2L, 10L));

        assertEquals("不能给自己点赞", error.getMessage());
        verify(commentMapper, never()).insertLikeIgnore(10L, 2L);
        verify(commentMapper, never()).deleteLike(10L, 2L);
    }

    @Test
    void rejectsLikeForMissingComment() {
        when(commentMapper.findTarget(99L, 1L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> commentService.toggleLike(1L, 2L, 99L));

        verify(commentMapper, never()).insertLikeIgnore(99L, 2L);
        verify(commentMapper, never()).deleteLike(99L, 2L);
    }

    private static CommentView comment(Long id, Long parentId) {
        CommentView comment = new CommentView();
        comment.setId(id);
        comment.setParentId(parentId);
        return comment;
    }

    private static CommentTarget target(Long id, Long parentId, Long userId) {
        CommentTarget target = new CommentTarget();
        target.setId(id);
        target.setParentId(parentId);
        target.setUserId(userId);
        return target;
    }
}
