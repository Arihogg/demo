package com.example.demo.mapper;

import com.example.demo.model.Game;
import com.example.demo.model.TagRef;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/** 管理后台专用：游戏主表、关联关系和多来源评分的写入。 */
@Mapper
public interface AdminGameMapper {
    List<Game> findAll();

    Game findById(@Param("id") long id);

    Long findIdBySlug(@Param("slug") String slug);

    void insert(Game game);

    int update(Game game);

    int delete(@Param("id") long id);

    List<TagRef> findAllTags();

    void deleteGenres(@Param("gameId") long gameId);
    void insertGenres(@Param("gameId") long gameId, @Param("slugs") List<String> slugs);

    void deletePlatforms(@Param("gameId") long gameId);
    void insertPlatforms(@Param("gameId") long gameId, @Param("slugs") List<String> slugs);

    void deleteTags(@Param("gameId") long gameId);
    void insertTags(@Param("gameId") long gameId, @Param("slugs") List<String> slugs);

    void deleteCompanies(@Param("gameId") long gameId);
    void insertDevelopers(@Param("gameId") long gameId, @Param("slugs") List<String> slugs);
    void insertPublishers(@Param("gameId") long gameId, @Param("slugs") List<String> slugs);

    void deleteCreators(@Param("gameId") long gameId);
    void insertCreator(@Param("gameId") long gameId,
                       @Param("slug") String slug,
                       @Param("roleLabel") String roleLabel,
                       @Param("displayOrder") int displayOrder);

    int upsertScore(@Param("gameId") long gameId,
                    @Param("sourceCode") String sourceCode,
                    @Param("score") int score,
                    @Param("reviewCount") int reviewCount,
                    @Param("platformLabel") String platformLabel,
                    @Param("sourceUrl") String sourceUrl,
                    @Param("scoreDate") LocalDate scoreDate);
}
