package com.jiawa.nls.business.controller;

import com.jiawa.nls.business.req.DemoQueryReq;
import com.jiawa.nls.business.resp.CommonResp;
import com.jiawa.nls.business.resp.DemoQueryResp;
import com.jiawa.nls.business.service.DemoService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TestController {
    @Resource
    private DemoService demoService;
    @GetMapping("/hello")
    public CommonResp hello(){

        //打印日志信息 此处没有任何代码 但是还是打印日志---AOP
        //return "hello World!";
        return new CommonResp<>("hello World!");
        //打印日志信息 此处没有任何代码 但是还是打印日志---AOP
    }
    @GetMapping("/count")
    public CommonResp count(){

        return new CommonResp<>(demoService.count());
    }
    @GetMapping("/query")
    public CommonResp<List<DemoQueryResp>> query(@Valid DemoQueryReq req){
//        return demoService.query(req);
        List<DemoQueryResp> demoList = demoService.query(req);
        //代码书写方式1：
        CommonResp<List<DemoQueryResp>> commonResp = new CommonResp<>();
        commonResp.setContent(demoList);
        return commonResp;
        //代码书写方式2：
//        return new CommonResp<>(demoList);
    }

}
