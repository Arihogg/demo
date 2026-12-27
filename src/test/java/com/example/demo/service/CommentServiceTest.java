package com.example.demo.service;

import com.example.demo.mapper.CommentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
}
