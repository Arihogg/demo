package com.example.demo.config;

import com.example.demo.util.RedirectUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 给所有 Thymeleaf 页面补充登录用户名和登录后返回地址。
 * 不使用额外 Thymeleaf Spring Security 标签库，避免增加前端依赖。
 */
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute
    public void addCurrentUser(Model model, Authentication authentication, HttpServletRequest request) {
        boolean loggedIn = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        model.addAttribute("currentUsername", loggedIn ? authentication.getName() : null);
        model.addAttribute("isAdmin", loggedIn && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
        model.addAttribute("loginRedirect", resolveLoginRedirect(request));
    }

    private static String resolveLoginRedirect(HttpServletRequest request) {
        String path = request.getRequestURI();
        String redirect = request.getParameter("redirect");
        if ("/login".equals(path) || "/register".equals(path)) {
            return RedirectUtils.safeLocal(redirect, "/");
        }
        if (path.startsWith("/error")) {
            return "/";
        }
        String query = request.getQueryString();
        return query == null || query.isBlank() ? path : path + "?" + query;
    }
}
