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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 账号、玩家评分、评论、点赞与真实数据库表结构的集成测试（测试结束后回滚）。 */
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
        List<CommentView> comments = commentService.getCommentPage(
                1L, userId, 1, null, 1, "time").getItems();
        CommentView saved = findByContent(comments, content);
        assertNotNull(saved);
        assertEquals(username, saved.getUsername());
        assertTrue(commentService.deleteOwn(saved.getId(), 1L, userId));
        assertFalse(commentService.getCommentPage(1L, userId, 1, null, 1, "time").getItems().stream()
                .anyMatch(comment -> content.equals(comment.getContent())));
    }

    @Test
    void likesSortRootsIndependentlyAndRepliesStayChronological() {
        long suffix = System.nanoTime();
        String authorAName = "it_like_a_" + suffix;
        String authorBName = "it_like_b_" + suffix;
        userService.register(authorAName, "secret1", "secret1");
        userService.register(authorBName, "secret1", "secret1");
        long authorA = userService.findUserId(authorAName);
        long authorB = userService.findUserId(authorBName);
        ratingService.rate(1L, authorA, 9);

        String olderContent = "较早但有赞 " + suffix;
        String newerContent = "较新但无赞 " + suffix;
        commentService.addComment(1L, authorB, olderContent);
        commentService.addComment(1L, authorA, newerContent);

        List<CommentView> timeRoots = commentService.getCommentPage(
                1L, authorA, 1, null, 1, "time").getItems();
        CommentView older = findByContent(timeRoots, olderContent);
        CommentView newer = findByContent(timeRoots, newerContent);
        assertNotNull(older);
        assertNotNull(newer);
        assertTrue(indexOf(timeRoots, newer.getId()) < indexOf(timeRoots, older.getId()),
                "时间排序应让较新的评论靠前");
        assertNull(older.getAuthorRating(), "未评分作者应返回空评分");
        assertEquals(9, newer.getAuthorRating(), "一级评论应携带作者对该游戏的评分");

        commentService.addReply(1L, authorB, newer.getId(), "第一条回复");
        commentService.addReply(1L, authorA, newer.getId(), "第二条回复");
        CommentView expanded = findByContent(commentService.getCommentPage(
                1L, authorA, 1, newer.getId(), 1, "time").getItems(), newerContent);
        assertEquals(2, expanded.getReplies().size());
        CommentView firstReply = expanded.getReplies().get(0);
        CommentView secondReply = expanded.getReplies().get(1);
        assertEquals("第一条回复", firstReply.getContent());
        assertEquals("第二条回复", secondReply.getContent());
        assertNull(firstReply.getAuthorRating(), "回复不应携带或显示作者评分");
        assertNull(secondReply.getAuthorRating(), "回复不应携带或显示作者评分");

        IllegalArgumentException selfLike = assertThrows(IllegalArgumentException.class,
                () -> commentService.toggleLike(1L, authorA, newer.getId()));
        assertEquals("不能给自己点赞", selfLike.getMessage());

        assertTrue(commentService.toggleLike(1L, authorA, older.getId()));
        assertTrue(commentService.toggleLike(1L, authorA, firstReply.getId()),
                "楼中楼回复也应支持点赞");

        List<CommentView> hotRoots = commentService.getCommentPage(
                1L, authorA, 1, newer.getId(), 1, "hot").getItems();
        CommentView hotOlder = findByContent(hotRoots, olderContent);
        CommentView hotNewer = findByContent(hotRoots, newerContent);
        assertTrue(indexOf(hotRoots, older.getId()) < indexOf(hotRoots, newer.getId()),
                "热度排序应让有赞的旧评论排在无赞的新评论前");
        assertEquals(1, hotOlder.getLikeCount());
        assertTrue(hotOlder.isLikedByCurrentUser());
        assertEquals(0, hotNewer.getLikeCount(), "回复的点赞不能计入一级评论");
        assertFalse(hotNewer.isLikedByCurrentUser());
        assertEquals(1, hotNewer.getReplies().get(0).getLikeCount());
        assertTrue(hotNewer.getReplies().get(0).isLikedByCurrentUser());
        assertEquals("第一条回复", hotNewer.getReplies().get(0).getContent(),
                "一级评论按热度排序时，回复仍按回复顺序排列");

        assertFalse(commentService.toggleLike(1L, authorA, older.getId()),
                "再次点击应取消点赞");
        CommentView unliked = findByContent(commentService.getCommentPage(
                1L, authorA, 1, null, 1, "time").getItems(), olderContent);
        assertEquals(0, unliked.getLikeCount());
        assertFalse(unliked.isLikedByCurrentUser());
    }

    private static CommentView findByContent(List<CommentView> comments, String content) {
        return comments.stream()
                .filter(comment -> content.equals(comment.getContent()))
                .findFirst()
                .orElse(null);
    }

    private static int indexOf(List<CommentView> comments, Long id) {
        for (int i = 0; i < comments.size(); i++) {
            if (id.equals(comments.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }
}
