package com.example.demo.mapper;

import com.example.demo.model.AppUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 用户表访问接口。 */
@Mapper
public interface UserMapper {
    AppUser findByUsername(@Param("username") String username);

    AppUser findById(@Param("id") long id);

    List<AppUser> findAll();

    long countAll();

    long countByRole(@Param("role") String role);

    void insert(AppUser user);

    int updateRole(@Param("id") long id, @Param("role") String role);

    int updateEnabled(@Param("id") long id, @Param("enabled") boolean enabled);
}
