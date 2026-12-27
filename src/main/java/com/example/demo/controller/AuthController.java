package com.example.demo.controller;

import com.example.demo.service.UserService;
import com.example.demo.util.RedirectUtils;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 登录页、注册页以及注册提交。POST /login 由 Spring Security 过滤器处理。 */
@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Authentication authentication, Model model) {
        if (isLoggedIn(authentication)) {
            return "redirect:/";
        }
        model.addAttribute("activeNav", "");
        model.addAttribute("pageTitle", "登录｜FRAME 帧评");
        model.addAttribute("pageDescription", "登录 FRAME 帧评，为游戏打分并写下你的评论。");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (isLoggedIn(authentication)) {
            return "redirect:/";
        }
        addRegisterPageAttributes(model);
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam(defaultValue = "") String username,
                           @RequestParam(defaultValue = "") String password,
                           @RequestParam(defaultValue = "") String confirmPassword,
                           @RequestParam(required = false) String redirect,
                           Authentication authentication,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (isLoggedIn(authentication)) {
            return "redirect:/";
        }
        try {
            userService.register(username, password, confirmPassword);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("username", username);
            addRegisterPageAttributes(model);
            return "register";
        }

        redirectAttributes.addAttribute("registered", "1");
        if (RedirectUtils.isSafeLocal(redirect)) {
            redirectAttributes.addAttribute("redirect", redirect);
        }
        return "redirect:/login";
    }

    private static void addRegisterPageAttributes(Model model) {
        model.addAttribute("activeNav", "");
        model.addAttribute("pageTitle", "注册｜FRAME 帧评");
        model.addAttribute("pageDescription", "注册 FRAME 帧评账号，收藏你的游戏评分与评论。");
    }

    private static boolean isLoggedIn(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
