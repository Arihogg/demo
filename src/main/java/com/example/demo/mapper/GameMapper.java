package com.example.demo.mapper;

import com.example.demo.model.CompanyRef;
import com.example.demo.model.CreatorRef;
import com.example.demo.model.Game;
import com.example.demo.model.GameFilter;
import com.example.demo.model.Genre;
import com.example.demo.model.PlatformRef;
import com.example.demo.model.Score;
import com.example.demo.model.TagRef;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 游戏资料的 Mapper 接口（数据访问层）。
 *
 * <p>SQL 全部放在 resources/mapper/GameMapper.xml，便于后续维护者审查。
 * 列表页的关联数据采用 IN 批量查询，不会出现 “12 条游戏触发 40 次查询” 的 N+1 问题。</p>
 */
@Mapper
public interface GameMapper {

    /** 按条件分页查询游戏主表；排序字段在 XML 中用白名单 choose 控制。 */
    List<Game> findPage(@Param("filter") GameFilter filter,
                        @Param("offset") int offset,
                        @Param("limit") int limit);

    /** 与 findPage 使用完全相同的 where 条件，保证总数和列表一致。 */
    long count(@Param("filter") GameFilter filter);

    Game findBySlug(@Param("slug") String slug);

    List<Game> findFeatured(@Param("limit") int limit);

    List<Game> findTopRated(@Param("limit") int limit);

    List<Game> findLatest(@Param("limit") int limit);

    List<Game> findByIds(@Param("ids") List<Long> ids);

    /** 优先推荐与当前游戏共享更多类型的作品，其次参考编辑热度。 */
    List<Game> findSimilar(@Param("gameId") long gameId,
                           @Param("genreSlugs") List<String> genreSlugs,
                           @Param("limit") int limit);

    List<Genre> findGenresByGameIds(@Param("ids") List<Long> ids);

    List<CompanyRef> findCompaniesByGameIds(@Param("ids") List<Long> ids);

    List<CreatorRef> findCreatorsByGameIds(@Param("ids") List<Long> ids);

    List<PlatformRef> findPlatformsByGameIds(@Param("ids") List<Long> ids);

    List<TagRef> findTagsByGameIds(@Param("ids") List<Long> ids);

    List<Score> findScoresByGameIds(@Param("ids") List<Long> ids);
}
