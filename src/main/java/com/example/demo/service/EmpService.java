package com.example.demo.service;

import com.example.demo.mapper.EmpMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 业务层的类--用于处理业务数据
@Service
public class EmpService {

    //依赖注入---将映射层的接口注入到业务层
    @Resource
    private EmpMapper empMapper;

    // 提交评分
    public Map<String, Object> addScore(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();       //结果的Map

        int rows = empMapper.addScore(params);         //rows表示插入了几行

        if (rows > 0) {
            result.put("code", 0);                    //状态码 程序判断用的
            result.put("flag", true);                 //操作是否成功
            result.put("message", "评分成功!");
        } else {
            result.put("code", 1);
            result.put("flag", false);
            result.put("message", "评分失败!");
        }

        return result;
    }

    // 查询评分列表
    public Map<String, Object> selectScoreList(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> list = empMapper.selectScoreList(params);

        result.put("code", 0);
        result.put("flag", true);
        result.put("message", "查询成功!");
        result.put("data", list);

        return result;
    }

    // 查询平均分和评分人数
    public Map<String, Object> selectScoreStat(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> stat = empMapper.selectScoreStat(params);

        result.put("code", 0);
        result.put("flag", true);
        result.put("message", "查询成功!");
        result.put("data", stat);

        return result;
    }
}