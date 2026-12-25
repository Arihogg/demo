package com.example.demo.mapper;


import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmpMapper {

    List<Map<String,Object>> dynamicSelect(Map<String,Object> parameter);

}
