package com.example.demo;

import com.example.demo.dto.CommentView;
import com.example.demo.service.CommentService;
import com.example.demo.service.RatingService;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 账号、玩家评分、评论与真实数据库表结构的集成测试（测试结束后回滚）。 */
@SpringBootTest
@Transactional
class SocialFeaturesIntegrationTests {
    @Autowired
    private UserService userService;
    @Autowired
    private RatingService ratingService;
    @Autowired
    private CommentService commentService;

    @Test
    void registeredUserCanRateAndComment() {
        String username = "it_" + System.currentTimeMillis();
        userService.register(username, "secret1", "secret1");
        Long userId = userService.findUserId(username);
        assertNotNull(userId);

        long ratingCountBefore = ratingService.getSummary(1L).getRatingCount();
        ratingService.rate(1L, userId, 8);
        assertEquals(8, ratingService.getUserScore(1L, userId));
        assertEquals(ratingCountBefore + 1, ratingService.getSummary(1L).getRatingCount());

        ratingService.rate(1L, userId, 10);
        assertEquals(10, ratingService.getUserScore(1L, userId));
        assertEquals(ratingCountBefore + 1, ratingService.getSummary(1L).getRatingCount(),
                "再次评分应覆盖，而不是新增一条评分记录");

        String content = "集成测试评论 " + System.nanoTime();
        commentService.addComment(1L, userId, "  " + content + "  ");
        List<CommentView> comments = commentService.getComments(1L);
        CommentView saved = comments.stream()
                .filter(comment -> content.equals(comment.getContent()))
                .findFirst()
                .orElse(null);
        assertNotNull(saved);
        assertEquals(username, saved.getUsername());
        assertTrue(commentService.deleteOwn(saved.getId(), 1L, userId));
        assertFalse(commentService.getComments(1L).stream()
                .anyMatch(comment -> content.equals(comment.getContent())));
    }
}
