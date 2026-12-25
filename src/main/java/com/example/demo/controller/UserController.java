package com.example.demo.controller;


import com.example.demo.service.EmpService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin

public class UserController {
    @Resource
    EmpService empService;

    @RequestMapping("/searchEmpInfo")
    public Map<String,Object> searchEmpInfo(@RequestBody Map<String,Object> parameter){
        return  empService.searchEmpInfo(parameter);




    }


}
