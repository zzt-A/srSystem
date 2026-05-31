package com.jiawa.nls.business.controller.web;

import com.alibaba.fastjson.JSONObject;
import com.jiawa.nls.business.context.LoginMemberContext;
import com.jiawa.nls.business.nls.NlsUtil;
import com.jiawa.nls.business.req.FiletransPayReq;
import com.jiawa.nls.business.req.FiletransQueryReq;
import com.jiawa.nls.business.req.FiletransSubtitleQueryReq;
import com.jiawa.nls.business.req.GenTextReq;
import com.jiawa.nls.business.resp.CommonResp;
import com.jiawa.nls.business.resp.FiletransQueryResp;
import com.jiawa.nls.business.resp.FiletransSubtitleQueryResp;
import com.jiawa.nls.business.resp.OrderInfoPayResp;
import com.jiawa.nls.business.resp.PageResp;
import com.jiawa.nls.business.service.FiletransService;
import com.jiawa.nls.business.service.FiletransSubtitleService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/web/filetrans")
public class WebFileTransController {

    @Resource
    private FiletransService filetransService;

    @Resource
    private FiletransSubtitleService filetransSubtitleService;

    @PostMapping("/pay")
    public CommonResp<Object> pay(@Valid @RequestBody FiletransPayReq req) throws Exception {
        log.info("语音识别支付开始");
        OrderInfoPayResp orderInfoPayResp= filetransService.pay(req);
        log.info("语音识别支付结束");
        return new CommonResp<>(orderInfoPayResp);
    }

    @GetMapping("/query")
    public CommonResp<PageResp<FiletransQueryResp>> query(FiletransQueryReq req) {
        req.setMemberId(LoginMemberContext.getId());
        PageResp<FiletransQueryResp> pageResp = filetransService.query(req);
        return new CommonResp<>(pageResp);
    }

    /**
     * 手动查询阿里云语音识别任务状态（用于调试回调问题）
     */
    @GetMapping("/query-task/{taskId}")
    public CommonResp<Object> queryTask(@PathVariable String taskId) {
        log.info("手动查询任务状态，taskId: {}", taskId);
        try {
            JSONObject result = NlsUtil.queryTask(taskId);
            log.info("查询结果: {}", result.toJSONString());
            return new CommonResp<>(result);
        } catch (Exception e) {
            log.error("查询任务失败", e);
            return new CommonResp<>("查询失败: " + e.getMessage());
        }
    }

    /**
     * 手动触发回调处理（用于调试，当阿里云回调无法到达时使用）
     * 先调用 /query-task/{taskId} 查询结果，然后用此接口手动处理
     */
    @PostMapping("/manual-callback")
    public CommonResp<Object> manualCallback(@RequestBody JSONObject jsonResult) {
        log.info("手动触发回调处理，参数: {}", jsonResult.toJSONString());
        try {
            filetransService.afterTrans(jsonResult);
            log.info("手动回调处理完成！");
            return new CommonResp<>("回调处理成功！数据库已更新。");
        } catch (Exception e) {
            log.error("手动回调处理失败", e);
            return new CommonResp<>("处理失败: " + e.getMessage());
        }
    }

    /**
     * 11-3: 查询语音识别字幕
     */
    @GetMapping("/subtitle/query")
    public CommonResp<PageResp<FiletransSubtitleQueryResp>> querySubtitle(FiletransSubtitleQueryReq req) {
        log.info("查询字幕，filetransId: {}", req.getFiletransId());
        PageResp<FiletransSubtitleQueryResp> pageResp = filetransSubtitleService.query(req);
        return new CommonResp<>(pageResp);
    }

    /**
     * 11-4: 生成SRT字幕文件并返回文件路径
     */
    @PostMapping("/gen-text")
    public CommonResp<String> genText(@Valid @RequestBody GenTextReq req) throws Exception {
        log.info("生成SRT字幕文件，filetransId: {}", req.getFiletransId());
        String srtFilePath = filetransSubtitleService.genText(req.getFiletransId());
        return new CommonResp<>(srtFilePath);
    }
}
