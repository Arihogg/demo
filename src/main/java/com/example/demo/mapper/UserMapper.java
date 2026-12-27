package com.example.demo.mapper;

import com.example.demo.model.AppUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 用户表访问接口。 */
@Mapper
public interface UserMapper {
    AppUser findByUsername(@Param("username") String username);

    void insert(AppUser user);
}
