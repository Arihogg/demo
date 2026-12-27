package com.example.demo.util;

/**
 * 登录、注册后的站内跳转地址校验。
 *
 * <p>只允许以单个斜杠开头的本地路径，避免 {@code //evil.example} 这类开放重定向；
 * 同时拒绝回到登录/注册页本身，避免登录成功后再次回到表单。</p>
 */
public final class RedirectUtils {
    private RedirectUtils() {
    }

    public static boolean isSafeLocal(String target) {
        if (target == null || target.isBlank()) {
            return false;
        }
        if (!target.startsWith("/") || target.startsWith("//") || target.startsWith("/\\")) {
            return false;
        }
        if (target.contains("\r") || target.contains("\n")) {
            return false;
        }
        return !target.startsWith("/login") && !target.startsWith("/register");
    }

    public static String safeLocal(String target, String fallback) {
        return isSafeLocal(target) ? target : fallback;
    }
}
