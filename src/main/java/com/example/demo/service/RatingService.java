package com.example.demo.service;

import com.example.demo.dto.RatingSummary;
import com.example.demo.mapper.RatingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 玩家评分：每个用户对每部游戏保留一条 1–10 分的评分，可重复提交覆盖。 */
@Service
@Transactional(readOnly = true)
public class RatingService {
    private final RatingMapper ratingMapper;

    public RatingService(RatingMapper ratingMapper) {
        this.ratingMapper = ratingMapper;
    }

    public RatingSummary getSummary(long gameId) {
        RatingSummary summary = ratingMapper.findSummary(gameId);
        return summary == null ? new RatingSummary() : summary;
    }

    public Integer getUserScore(long gameId, Long userId) {
        if (userId == null) {
            return null;
        }
        return ratingMapper.findScore(gameId, userId);
    }

    @Transactional
    public void rate(long gameId, long userId, Integer score) {
        if (score == null || score < 1 || score > 10) {
            throw new IllegalArgumentException("评分必须是 1–10 分");
        }
        ratingMapper.upsert(gameId, userId, score);
    }
}
