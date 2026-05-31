package com.jiawa.nls.business.controller.web;

import com.jiawa.nls.business.req.FiletransSubtitleQueryReq;
import com.jiawa.nls.business.req.GenTextReq;
import com.jiawa.nls.business.resp.CommonResp;
import com.jiawa.nls.business.resp.FiletransSubtitleQueryResp;
import com.jiawa.nls.business.resp.PageResp;
import com.jiawa.nls.business.service.FiletransSubtitleService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/web/filetrans-subtitle")
public class WebFiletransSubtitleController {

    @Resource
    private FiletransSubtitleService filetransSubtitleService;

    @GetMapping("/query")
    public CommonResp<PageResp<FiletransSubtitleQueryResp>> query(FiletransSubtitleQueryReq req) {
//        log.info("查询字幕，filetransId: {}", req.getFiletransId());
        PageResp<FiletransSubtitleQueryResp> pageResp = filetransSubtitleService.query(req);
        return new CommonResp<>(pageResp);
    }

    @GetMapping("/gen-subtitle")
    public CommonResp<String> genSubtitle(@Valid GenTextReq req){
            String url=filetransSubtitleService.genSubtitle(req);
        return new CommonResp<>(url);
    }
    @GetMapping("/gen-text")
    public CommonResp<String> genText(@Valid GenTextReq req) {
        String url = filetransSubtitleService.genSubtitle(req);
        return new CommonResp<>(url);
    }
}
