package com.example.demo.mapper;

import com.example.demo.dto.AdminCommentView;
import com.example.demo.dto.CommentView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 玩家评论表访问接口。 */
@Mapper
public interface CommentMapper {
    List<CommentView> findByGameId(@Param("gameId") long gameId);

    List<AdminCommentView> findAllForAdmin();

    long countAll();

    int insert(@Param("gameId") long gameId,
               @Param("userId") long userId,
               @Param("content") String content);

    int deleteOwn(@Param("commentId") long commentId,
                  @Param("gameId") long gameId,
                  @Param("userId") long userId);

    int deleteAny(@Param("commentId") long commentId);
}
