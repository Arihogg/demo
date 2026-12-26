package com.example.demo.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
    public interface EmpMapper {
        // 提交评分
        int addScore(Map<String, Object> params);
        // 查询评分列表
        List<Map<String, Object>> selectScoreList(Map<String, Object> params);
        // 查询平均分和评分人数
        Map<String, Object> selectScoreStat(Map<String, Object> params);
    }
