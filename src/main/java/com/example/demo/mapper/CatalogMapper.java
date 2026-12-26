package com.example.demo.mapper;

import com.example.demo.dto.CatalogStats;
import com.example.demo.dto.FilterOption;
import com.example.demo.model.CollectionGameLink;
import com.example.demo.model.EditorialCollection;
import com.example.demo.model.Genre;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 首页、筛选项等「目录级」数据的 Mapper 接口。 */
@Mapper
public interface CatalogMapper {
    List<Genre> findGenresWithCounts();

    /** role 只能是 DEVELOPER 或 PUBLISHER，由 Service 传入常量。 */
    List<FilterOption> findCompanyOptions(@Param("role") String role);

    List<FilterOption> findCreatorOptions();

    List<FilterOption> findPlatformOptions();

    List<FilterOption> findYearOptions();

    CatalogStats getStats();

    List<EditorialCollection> findCollections();

    List<CollectionGameLink> findCollectionGameLinks();
}
