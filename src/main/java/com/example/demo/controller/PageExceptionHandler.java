package com.example.demo.controller;

import com.example.demo.exception.GameNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/** 页面异常：找不到游戏时回到设计过的 404 页面；其他异常不向访客暴露堆栈。 */
@ControllerAdvice(assignableTypes = PageController.class)
public class PageExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(PageExceptionHandler.class);

    @ExceptionHandler(GameNotFoundException.class)
    public ModelAndView gameNotFound(GameNotFoundException exception) {
        ModelAndView view = new ModelAndView("error/404");
        view.setStatus(HttpStatus.NOT_FOUND);
        view.addObject("activeNav", "error");
        view.addObject("pageTitle", "404 · 游戏没有找到｜FRAME 帧评");
        view.addObject("pageDescription", "这部游戏不在当前的 FRAME 游戏资料库里。");
        return view;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView unexpected(Exception exception) {
        log.error("渲染页面时出现未预期异常", exception);
        ModelAndView view = new ModelAndView("error/500");
        view.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        view.addObject("activeNav", "error");
        view.addObject("pageTitle", "500 · 暂时出了点状况｜FRAME 帧评");
        view.addObject("pageDescription", "页面暂时无法显示，请稍后再试。");
        return view;
    }
}
