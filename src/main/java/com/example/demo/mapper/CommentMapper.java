package com.example.demo.mapper;

import com.example.demo.dto.AdminCommentView;
import com.example.demo.dto.CommentView;
import com.example.demo.model.CommentTarget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 玩家评论与点赞表访问接口。 */
@Mapper
public interface CommentMapper {
    long countRoots(@Param("gameId") long gameId);

    List<CommentView> findRootPage(@Param("gameId") long gameId,
                                   @Param("userId") Long userId,
                                   @Param("sort") String sort,
                                   @Param("limit") int limit,
                                   @Param("offset") int offset);

    List<CommentView> findReplyPreviews(@Param("ids") List<Long> rootIds,
                                        @Param("userId") Long userId);

    List<CommentView> findReplyPage(@Param("parentId") long parentId,
                                    @Param("userId") Long userId,
                                    @Param("limit") int limit,
                                    @Param("offset") int offset);

    long countReplies(@Param("parentId") long parentId);

    CommentTarget findTarget(@Param("commentId") long commentId, @Param("gameId") long gameId);

    List<AdminCommentView> findAllForAdmin();

    long countAll();

    int insert(@Param("gameId") long gameId,
               @Param("userId") long userId,
               @Param("content") String content);

    int insertReply(@Param("gameId") long gameId,
                    @Param("userId") long userId,
                    @Param("parentId") long parentId,
                    @Param("replyToId") long replyToId,
                    @Param("content") String content);

    int insertLikeIgnore(@Param("commentId") long commentId, @Param("userId") long userId);

    int deleteLike(@Param("commentId") long commentId, @Param("userId") long userId);

    int deleteOwn(@Param("commentId") long commentId,
                  @Param("gameId") long gameId,
                  @Param("userId") long userId);

    int deleteAny(@Param("commentId") long commentId);
}
