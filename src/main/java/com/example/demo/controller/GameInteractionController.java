package com.example.demo.controller;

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

/** 评分、发表评论、删除自己评论的写接口。 */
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
        return "redirect:/games/{slug}#comments";
    }

    @PostMapping("/games/{slug}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable String slug,
                                @PathVariable long commentId,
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
        return "redirect:/games/{slug}#comments";
    }
}
