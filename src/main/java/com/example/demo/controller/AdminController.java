package com.example.demo.controller;

import com.example.demo.service.CatalogService;
import com.example.demo.service.CommentService;
import com.example.demo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 管理后台首页、用户管理与评论审核。 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final CommentService commentService;
    private final CatalogService catalogService;

    public AdminController(UserService userService,
                           CommentService commentService,
                           CatalogService catalogService) {
        this.userService = userService;
        this.commentService = commentService;
        this.catalogService = catalogService;
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("stats", catalogService.getStats());
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("commentCount", commentService.countAllComments());
        model.addAttribute("adminSection", "dashboard");
        addPageAttributes(model, "管理后台");
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Authentication authentication, Model model) {
        model.addAttribute("users", userService.listUsers());
        model.addAttribute("currentUserId", userService.currentUserId(authentication));
        model.addAttribute("adminSection", "users");
        addPageAttributes(model, "用户管理");
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable long id,
                             @RequestParam String role,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.updateRole(id, role, userService.currentUserId(authentication));
            redirectAttributes.addFlashAttribute("message", "用户角色已更新");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.toggleEnabled(id, userService.currentUserId(authentication));
            redirectAttributes.addFlashAttribute("message", "用户状态已更新");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/comments")
    public String comments(Model model) {
        model.addAttribute("comments", commentService.getAllForAdmin());
        model.addAttribute("adminSection", "comments");
        addPageAttributes(model, "评论管理");
        return "admin/comments";
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable long id, RedirectAttributes redirectAttributes) {
        boolean deleted = commentService.deleteAny(id);
        redirectAttributes.addFlashAttribute("message", deleted ? "评论已删除" : "评论不存在");
        return "redirect:/admin/comments";
    }

    private static void addPageAttributes(Model model, String title) {
        model.addAttribute("activeNav", "admin");
        model.addAttribute("pageTitle", title + "｜FRAME 帧评");
        model.addAttribute("pageDescription", "FRAME 帧评管理后台：" + title);
    }
}
