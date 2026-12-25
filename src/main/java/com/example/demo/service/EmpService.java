package com.example.demo.service;

import com.example.demo.mapper.EmpMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 业务层的类--用于处理业务数据（获取映射层查询的员工信息）
@Service
public class EmpService {

    //依赖注入---将映射层的接口注入到业务层
    @Resource
    private EmpMapper empMapper;

    // 根据部门编号查询指定的员工信息
    public Map<String,Object> searchEmpInfo(Map<String,Object> parameter){
        Map<String,Object> map = new HashMap<>();
        // 调用映射层的接口方法查询指定的员工信息
        List<Map<String,Object>> list = this.empMapper.dynamicSelect(parameter);
        if (!list.isEmpty()){
            map.put("code",0);
            map.put("flag",true);
            map.put("message","查询成功！");
            map.put("data",list);
        }
        else {
            map.put("code",1);
            map.put("flag",false);
            map.put("message","很抱歉，暂无数据");
        }
        return  map;
    }


}