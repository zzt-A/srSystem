package com.jiawa.nls.business.controller.web;

import com.alibaba.fastjson.JSONObject;
import com.aliyun.vod.upload.resp.UploadVideoResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.vod.model.v20170321.CreateUploadVideoResponse;
import com.aliyuncs.vod.model.v20170321.GetMezzanineInfoResponse;
import com.aliyuncs.vod.model.v20170321.SearchMediaResponse;
import com.jiawa.nls.business.properties.DemoProperties;
import com.jiawa.nls.business.req.GetUploadAuthReq;
import com.jiawa.nls.business.resp.CommonResp;
import com.jiawa.nls.business.resp.GetUploadAuthResp;
import com.jiawa.nls.business.util.VodUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/web/vod")
public class WebVodController {

    private static final Logger LOG = LoggerFactory.getLogger(WebVodController.class);

    @Resource
    private DemoProperties demoProperties;

    @PostMapping("/get-upload-auth")
    public CommonResp<Object> getUploadAuth(@Valid @RequestBody GetUploadAuthReq req) throws Exception {
        LOG.info("获取上传凭证开始: ");
        CommonResp<Object> commonResp = new CommonResp<>();
        DefaultAcsClient client = VodUtil.initVodClient();
        String title = req.getKey() + "-" + req.getName();
        SearchMediaResponse searchMediaResponse = VodUtil.searchByTitle(title);
        if (searchMediaResponse.getTotal() > 0) {
            LOG.info("该文件已上传过 = {}", title);
            SearchMediaResponse.Media media = searchMediaResponse.getMediaList().get(0);
            String vid = media.getMediaId();
            GetMezzanineInfoResponse getMezzanineInfoResponse = VodUtil.getMezzanineInfo(vid);
            String fileUrl = getMezzanineInfoResponse.getMezzanine().getFileURL();
            // 保留签名参数，去掉签名会导致阿里云NLS服务无法访问私有Bucket的文件（403 FORBIDDEN）
            // fileUrl = fileUrl.split("\\?")[0];
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fileUrl", fileUrl);
            jsonObject.put("videoId", vid);
            commonResp.setContent(jsonObject);
        } else {
            try {
                CreateUploadVideoResponse videoResponse = VodUtil.createUploadVideo(client, title);
                GetUploadAuthResp authResp = new GetUploadAuthResp();
                authResp.setUploadAuth(videoResponse.getUploadAuth());
                authResp.setUploadAddress(videoResponse.getUploadAddress());
                authResp.setVideoId(videoResponse.getVideoId());
                LOG.info("授权码 = {}", videoResponse.getUploadAuth());
                LOG.info("地址 = {}", videoResponse.getUploadAddress());
                LOG.info("videoId = {}", videoResponse.getVideoId());
                commonResp.setContent(authResp);
            } catch (Exception e) {
                LOG.error("获取上传凭证错误", e);
            }
        }
        LOG.info("获取上传凭证结束");
        return commonResp;
    }

    @GetMapping("/get-file-url/{videoId}")
    public CommonResp<String> getFileUrl(@PathVariable String videoId) throws Exception {
        LOG.info("获取文件URL开始, videoId: {}", videoId);
        GetMezzanineInfoResponse getMezzanineInfoResponse = VodUtil.getMezzanineInfo(videoId);
        String fileUrl = getMezzanineInfoResponse.getMezzanine().getFileURL();
        // 保留签名参数，去掉签名会导致阿里云NLS服务无法访问私有Bucket的文件（403 FORBIDDEN）
        LOG.info("获取文件URL结束, fileUrl: {}", fileUrl);
        return new CommonResp<>(fileUrl);
    }

    @GetMapping("/cal-amount/{videoId}")
    public CommonResp<BigDecimal> calAmount(@PathVariable String videoId) {
        BigDecimal amount = VodUtil.calAmount(videoId);
        return new CommonResp<>(amount);
    }

    @GetMapping("/upload-demo")
    public CommonResp<DemoProperties> uploadDemo() throws Exception {
        String title = demoProperties.getKey() + "-" + demoProperties.getName();
        SearchMediaResponse searchMediaResponse = VodUtil.searchByTitle(title);
        String vid = "";
        if (searchMediaResponse.getTotal() > 0) {
            LOG.info("该文件已上传过 = {}", title);
            SearchMediaResponse.Media media = searchMediaResponse.getMediaList().get(0);
            vid = media.getMediaId();
        } else {
            UploadVideoResponse videoResponse = VodUtil.uploadLocalFile(title, demoProperties.getName());
            vid = videoResponse.getVideoId();
            Thread.sleep(2000);
        }
        demoProperties.setVid(vid);

        GetMezzanineInfoResponse getMezzanineInfoResponse = VodUtil.getMezzanineInfo(vid);
        String fileUrl = getMezzanineInfoResponse.getMezzanine().getFileURL();
        // 保留签名参数，去掉签名会导致阿里云NLS服务无法访问私有Bucket的文件（403 FORBIDDEN）
        // fileUrl = fileUrl.split("\\?")[0];
        demoProperties.setAudio(fileUrl);

        BigDecimal amount = VodUtil.calAmount(vid);
        demoProperties.setAmount(amount);
        return new CommonResp<>(demoProperties);
    }
}
