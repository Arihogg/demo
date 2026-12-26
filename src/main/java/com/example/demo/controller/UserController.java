package com.example.demo.controller;


import com.example.demo.service.EmpService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController  //添加该注解让该类具备请求和响应功能
@CrossOrigin  //添加该注解用于解决浏览器跨域问题

public class UserController {
    // 依赖注入---将业务层的类或者接口注入到控制层
    @Resource
    EmpService empService;

    // 提交评分
    @PostMapping("/score/add")
    public Map<String, Object> addScore(@RequestBody Map<String, Object> params) {
        return empService.addScore(params);
    }

    // 查询评分列表
    @PostMapping("/score/list")
    public Map<String, Object> selectScoreList(@RequestBody Map<String, Object> params) {
        return empService.selectScoreList(params);
    }

    // 查询平均分和评分人数
    @PostMapping("/score/stat")
    public Map<String, Object> selectScoreStat(@RequestBody Map<String, Object> params) {
        return empService.selectScoreStat(params);
    }
}


