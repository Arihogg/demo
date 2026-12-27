package com.example.demo.mapper;

import com.example.demo.dto.RatingSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 玩家评分表访问接口。 */
@Mapper
public interface RatingMapper {
    Integer findScore(@Param("gameId") long gameId, @Param("userId") long userId);

    RatingSummary findSummary(@Param("gameId") long gameId);

    int upsert(@Param("gameId") long gameId, @Param("userId") long userId, @Param("score") int score);
}
