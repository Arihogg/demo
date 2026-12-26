package com.example.demo.exception;

/** 请求的 slug 不在游戏库中。页面层转成 404，API 层转成 404 JSON。 */
public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String slug) {
        super("未找到游戏：" + slug);
    }
}
