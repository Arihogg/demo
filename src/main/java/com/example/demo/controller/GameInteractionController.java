package com.example.demo.controller;

import com.example.demo.dto.ReplyCreateResult;
import com.example.demo.model.Game;
import com.example.demo.service.CommentService;
import com.example.demo.service.GameService;
import com.example.demo.service.RatingService;
import com.example.demo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 评分、发表评论、回复评论、点赞和删除自己评论的写接口。 */
@Controller
public class GameInteractionController {
    private final GameService gameService;
    private final UserService userService;
    private final RatingService ratingService;
    private final CommentService commentService;

    public GameInteractionController(GameService gameService,
                                     UserService userService,
                                     RatingService ratingService,
                                     CommentService commentService) {
        this.gameService = gameService;
        this.userService = userService;
        this.ratingService = ratingService;
        this.commentService = commentService;
    }

    @PostMapping("/games/{slug}/rating")
    public String rate(@PathVariable String slug,
                       @RequestParam(required = false) String score,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        Game game = gameService.getGameBySlug(slug);
        Long userId = userService.currentUserId(authentication);
        if (userId == null) {
            redirectAttributes.addAttribute("redirect", "/games/" + slug + "#rating");
            return "redirect:/login";
        }
        try {
            Integer parsedScore = score == null ? null : Integer.valueOf(score.trim());
            ratingService.rate(game.getId(), userId, parsedScore);
            redirectAttributes.addFlashAttribute("ratingMessage", "评分已保存");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("ratingMessage", exception instanceof NumberFormatException
                    ? "评分必须是 1–10 分" : exception.getMessage());
        }
        redirectAttributes.addAttribute("slug", game.getSlug());
        return "redirect:/games/{slug}#rating";
    }

    @PostMapping("/games/{slug}/comments")
    public String comment(@PathVariable String slug,
                          @RequestParam(required = false) String content,
                          @RequestParam(defaultValue = CommentService.SORT_HOT) String commentSort,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        Game game = gameService.getGameBySlug(slug);
        Long userId = userService.currentUserId(authentication);
        if (userId == null) {
            redirectAttributes.addAttribute("redirect", "/games/" + slug + "#comments");
            return "redirect:/login";
        }
        try {
            commentService.addComment(game.getId(), userId, content);
            redirectAttributes.addFlashAttribute("commentMessage", "评论已发表");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("commentMessage", exception.getMessage());
        }
        redirectAttributes.addAttribute("slug", game.getSlug());
        redirectAttributes.addAttribute("commentSort", CommentService.normalizeSort(commentSort));
        return "redirect:/games/{slug}#comments";
    }

    @PostMapping("/games/{slug}/comments/{commentId}/reply")
    public String reply(@PathVariable String slug,
                        @PathVariable long commentId,
                        @RequestParam(required = false) String content,
                        @RequestParam(defaultValue = "1") int commentPage,
                        @RequestParam(required = false) Long replyThread,
                        @RequestParam(defaultValue = "1") int replyPage,
                        @RequestParam(defaultValue = CommentService.SORT_HOT) String commentSort,
                        Authentication authentication,
                        RedirectAttributes redirectAttributes) {
        Game game = gameService.getGameBySlug(slug);
        Long userId = userService.currentUserId(authentication);
        if (userId == null) {
            redirectAttributes.addAttribute("redirect", "/games/" + slug + "#comments");
            return "redirect:/login";
        }

        long rootId = replyThread == null ? commentId : replyThread;
        try {
            ReplyCreateResult created = commentService.addReply(game.getId(), userId, commentId, content);
            rootId = created.getRootCommentId();
            replyPage = created.getPage();
            redirectAttributes.addFlashAttribute("commentMessage", "回复已发表");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("commentMessage", exception.getMessage());
        }
        redirectAttributes.addAttribute("slug", game.getSlug());
        redirectAttributes.addAttribute("commentPage", Math.max(1, commentPage));
        redirectAttributes.addAttribute("replyThread", rootId);
        redirectAttributes.addAttribute("replyPage", Math.max(1, replyPage));
        redirectAttributes.addAttribute("commentSort", CommentService.normalizeSort(commentSort));
        return "redirect:/games/{slug}#comment-" + rootId;
    }

    @PostMapping("/games/{slug}/comments/{commentId}/like")
    public String likeComment(@PathVariable String slug,
                              @PathVariable long commentId,
                              @RequestParam(defaultValue = "1") int commentPage,
                              @RequestParam(required = false) Long replyThread,
                              @RequestParam(defaultValue = "1") int replyPage,
                              @RequestParam(defaultValue = "false") boolean threadExpanded,
                              @RequestParam(defaultValue = CommentService.SORT_HOT) String commentSort,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        Game game = gameService.getGameBySlug(slug);
        Long userId = userService.currentUserId(authentication);
        if (userId == null) {
            redirectAttributes.addAttribute("redirect", "/games/" + slug + "#comments");
            return "redirect:/login";
        }

        long rootId = replyThread == null ? commentId : replyThread;
        try {
            boolean liked = commentService.toggleLike(game.getId(), userId, commentId);
            redirectAttributes.addFlashAttribute("commentMessage", liked ? "点赞成功" : "已取消点赞");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("commentMessage", exception.getMessage());
        }
        redirectAttributes.addAttribute("slug", game.getSlug());
        redirectAttributes.addAttribute("commentPage", Math.max(1, commentPage));
        redirectAttributes.addAttribute("commentSort", CommentService.normalizeSort(commentSort));
        if (threadExpanded) {
            redirectAttributes.addAttribute("replyThread", rootId);
            redirectAttributes.addAttribute("replyPage", Math.max(1, replyPage));
        }
        return "redirect:/games/{slug}#comment-" + rootId;
    }

    @PostMapping("/games/{slug}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable String slug,
                                @PathVariable long commentId,
                                @RequestParam(defaultValue = "1") int commentPage,
                                @RequestParam(required = false) Long replyThread,
                                @RequestParam(defaultValue = "1") int replyPage,
                                @RequestParam(defaultValue = CommentService.SORT_HOT) String commentSort,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        Game game = gameService.getGameBySlug(slug);
        Long userId = userService.currentUserId(authentication);
        if (userId == null) {
            redirectAttributes.addAttribute("redirect", "/games/" + slug + "#comments");
            return "redirect:/login";
        }
        boolean deleted = commentService.deleteOwn(commentId, game.getId(), userId);
        redirectAttributes.addFlashAttribute("commentMessage",
                deleted ? "评论已删除" : "未能删除：只能删除自己的评论");
        redirectAttributes.addAttribute("slug", game.getSlug());
        redirectAttributes.addAttribute("commentPage", Math.max(1, commentPage));
        redirectAttributes.addAttribute("commentSort", CommentService.normalizeSort(commentSort));
        if (replyThread != null && !replyThread.equals(commentId)) {
            redirectAttributes.addAttribute("replyThread", replyThread);
            redirectAttributes.addAttribute("replyPage", Math.max(1, replyPage));
            return "redirect:/games/{slug}#comment-" + replyThread;
        }
        return "redirect:/games/{slug}#comments";
    }
}
