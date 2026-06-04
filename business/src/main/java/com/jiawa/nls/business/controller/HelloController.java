package com.jiawa.nls.business.controller;

import com.jiawa.nls.business.service.DemoService;
import com.jiawa.nls.business.resp.CommonResp;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class HelloController {

    @Resource
    private DemoService demoService;

    @NacosValue(value = "${test.name:TTT}",autoRefreshed = true)
    private String testName;

    @GetMapping("/hello-nacos")
    public CommonResp Hello(){
        return new CommonResp<>("hello World!"+testName);
    }
}