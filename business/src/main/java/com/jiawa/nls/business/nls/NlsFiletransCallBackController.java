package com.jiawa.nls.business.nls;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jiawa.nls.business.service.FiletransService;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RestController
public class NlsFiletransCallBackController {

    @Resource
    private FiletransService filetransService;

    // 以4开头的状态码是客户端错误。
    private static final Pattern PATTERN_CLIENT_ERR = Pattern.compile("4105[0-9]*");
    // 以5开头的状态码是服务端错误。
    private static final Pattern PATTERN_SERVER_ERR = Pattern.compile("5105[0-9]*");
    // 必须是post方式
    @PostMapping("/filetrans/callback")
    public void GetResult(HttpServletRequest request) {
        byte [] buffer = new byte[request.getContentLength()];
        ServletInputStream in = null;
        try {
            in = request.getInputStream();
            in.read(buffer, 0 ,request.getContentLength());
            in.close();
            // 获取JSON格式的文件识别结果。
            String result = new String(buffer);
            log.info("录音转换回调结果: {}", result);
            JSONObject jsonResult = JSONObject.parseObject(result);
            String taskId = jsonResult.getString("TaskId");
            String statusCode = jsonResult.getString("StatusCode");
            String statusText = jsonResult.getString("StatusText");
            // 解析并输出相关结果内容。
            log.info("录音转换回调结果: TaskId：{}，StatusCode：{}，StatusText：{}", taskId, statusCode, statusText);
            Matcher matcherClient = PATTERN_CLIENT_ERR.matcher(jsonResult.getString("StatusCode"));
            Matcher matcherServer = PATTERN_SERVER_ERR.matcher(jsonResult.getString("StatusCode"));

            filetransService.afterTrans(jsonResult);
            // 以2开头状态码为正常状态码，回调方式正常状态只返回"21050000"。
            if("21050000".equals(statusCode)) {

                log.info("录音文件识别成功！taskId：{}", taskId);

                log.info("RequestTime: {}", jsonResult.getString("RequestTime"));
                log.info("SolveTime: {}", jsonResult.getString("SolveTime"));
                log.info("BizDuration: {}", jsonResult.getString("BizDuration"));

                JSONObject resultObj = jsonResult.getJSONObject("Result");
                if (resultObj != null) {
                    JSONArray sentences = resultObj.getJSONArray("Sentences");
                    if (sentences != null) {
                        log.info("Result.Sentences.size: {}", sentences.size());
                        for (int i = 0; i < sentences.size(); i++) {
                            JSONObject sentence = sentences.getJSONObject(i);
                            log.info("Result.Sentences[{}].BeginTime: {}", i, sentence.getString("BeginTime"));
                            log.info("Result.Sentences[{}].EndTime: {}", i, sentence.getString("EndTime"));
                            log.info("Result.Sentences[{}].SilenceDuration: {}", i, sentence.getString("SilenceDuration"));
                            log.info("Result.Sentences[{}].Text: {}", i, sentence.getString("Text"));
                            log.info("Result.Sentences[{}].ChannelId: {}", i, sentence.getString("ChannelId"));
                            log.info("Result.Sentences[{}].SpeechRate: {}", i, sentence.getString("SpeechRate"));
                            log.info("Result.Sentences[{}].EmotionValue: {}", i, sentence.getString("EmotionValue"));
                        }
                    }
                }

                log.info("录音转换回调处理完成！taskId：{}", taskId);
            }
            else if(matcherClient.matches()) {
                log.error("录音文件识别失败！状态码以4开头表示客户端错误：{}, {}", statusCode, statusText);
            }
            else if(matcherServer.matches()) {
                log.error("录音文件识别失败！状态码以5开头表示服务端错误：{}, {}", statusCode, statusText);
            }
            else {
                log.error("录音文件识别失败！状态码：{}, {}", statusCode, statusText);
            }
        } catch (IOException e) {
            log.error("录音转换回调处理异常！！", e);
        }
    }
}
