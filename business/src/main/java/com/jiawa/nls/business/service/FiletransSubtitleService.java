package com.jiawa.nls.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiawa.nls.business.domain.FiletransSubtitle;
import com.jiawa.nls.business.domain.FiletransSubtitleExample;
import com.jiawa.nls.business.mapper.FiletransSubtitleMapper;
import com.jiawa.nls.business.req.FiletransSubtitleQueryReq;
import com.jiawa.nls.business.req.GenTextReq;
import com.jiawa.nls.business.resp.FiletransSubtitleQueryResp;
import com.jiawa.nls.business.resp.PageResp;
import com.jiawa.nls.business.util.VodUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

@Service
@Slf4j
public class FiletransSubtitleService {

    @Resource
    private FiletransSubtitleMapper filetransSubtitleMapper;

    @Value("${filetrans.srt.path:D:/springboot/srt}")
    private String srtPath;

    @Value("${filetrans.srt.temp-dir:D:/springboot/srt-temp/}")
    private String tempDir;

    @Transactional
    public void saveSubtitle(Long filetransId, JSONObject result) {
        Date now = new Date();

        FiletransSubtitleExample filetransSubtitleExample = new FiletransSubtitleExample();
        filetransSubtitleExample.createCriteria().andFiletransIdEqualTo(filetransId);
        filetransSubtitleMapper.deleteByExample(filetransSubtitleExample);

        JSONArray sentences = result.getJSONArray("Sentences");
        for (int i = 0; i < sentences.size(); i++) {
            JSONObject sentence = (JSONObject) sentences.get(i);
            String text = sentence.getString("Text");
            Integer beginTime = sentence.getInteger("BeginTime");
            Integer endTime = sentence.getInteger("EndTime");

            FiletransSubtitle filetransSubtitle = new FiletransSubtitle();
            filetransSubtitle.setId(IdUtil.getSnowflakeNextId());
            filetransSubtitle.setFiletransId(filetransId);
            filetransSubtitle.setIndex(i + 1);
            filetransSubtitle.setBegin(beginTime);
            filetransSubtitle.setEnd(endTime);
            filetransSubtitle.setText(text);
            filetransSubtitle.setCreatedAt(now);
            filetransSubtitle.setUpdatedAt(now);

            filetransSubtitleMapper.insert(filetransSubtitle);
        }
    }

    public PageResp<FiletransSubtitleQueryResp> query(FiletransSubtitleQueryReq req) {
        FiletransSubtitleExample filetransSubtitleExample = new FiletransSubtitleExample();
        FiletransSubtitleExample.Criteria criteria = filetransSubtitleExample.createCriteria();

        criteria.andFiletransIdEqualTo(req.getFiletransId());
        filetransSubtitleExample.setOrderByClause("`index` asc");

        PageHelper.startPage(req.getPage(), req.getSize());
        List<FiletransSubtitle> filetransSubtitleList = filetransSubtitleMapper.selectByExample(filetransSubtitleExample);

        PageResp<FiletransSubtitleQueryResp> pageResp = new PageResp<>();
        PageInfo<FiletransSubtitle> pageInfo = new PageInfo<>(filetransSubtitleList);
        pageResp.setTotal(pageInfo.getTotal());

        List<FiletransSubtitleQueryResp> filetransSubtitleQueryRespList =
                BeanUtil.copyToList(filetransSubtitleList, FiletransSubtitleQueryResp.class);
        pageResp.setList(filetransSubtitleQueryRespList);

        return pageResp;
    }

    public String genText(Long filetransId) throws Exception {
        log.info("开始生成SRT字幕文件并上传VOD，filetransId: {}", filetransId);

        FiletransSubtitleExample example = new FiletransSubtitleExample();
        example.createCriteria().andFiletransIdEqualTo(filetransId);
        example.setOrderByClause("`index` asc");
        List<FiletransSubtitle> subtitleList = filetransSubtitleMapper.selectByExample(example);

        if (subtitleList == null || subtitleList.isEmpty()) {
            log.warn("未找到字幕数据，filetransId: {}", filetransId);
            throw new RuntimeException("未找到字幕数据");
        }

        StringBuilder srtContent = new StringBuilder();
        DecimalFormat timeFormat = new DecimalFormat("00");

        for (int i = 0; i < subtitleList.size(); i++) {
            FiletransSubtitle subtitle = subtitleList.get(i);
            srtContent.append(i + 1).append("\n");
            String beginTime = formatSrtTime(subtitle.getBegin());
            String endTime = formatSrtTime(subtitle.getEnd());
            srtContent.append(beginTime).append(" --> ").append(endTime).append("\n");
            srtContent.append(subtitle.getText()).append("\n\n");
        }

        java.io.File dir = new java.io.File(srtPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fileName = filetransId + ".srt";
        String fullPath = srtPath + java.io.File.separator + fileName;

        try (FileWriter writer = new FileWriter(fullPath)) {
            writer.write(srtContent.toString());
            log.info("SRT字幕文件生成成功: {}", fullPath);
        }

        log.info("开始上传SRT文件到VOD辅助媒资: {}", fullPath);
        String vodFileUrl = VodUtil.uploadSubtitle(fullPath);
        log.info("SRT文件上传到VOD成功，URL: {}", vodFileUrl);

        return vodFileUrl;
    }

    private String formatSrtTime(Integer millis) {
        if (millis == null) {
            return "00:00:00,000";
        }
        long totalSeconds = millis / 1000;
        int hours = (int) (totalSeconds / 3600);
        int minutes = (int) ((totalSeconds % 3600) / 60);
        int seconds = (int) (totalSeconds % 60);
        int milliseconds = millis % 1000;

        return String.format("%02d:%02d:%02d,%03d", hours, minutes, seconds, milliseconds);
    }

    private StringBuffer formatSubtitle(List<FiletransSubtitle> list) {
        log.info("拼接字幕数据，总行数：{}", list.size());
        StringBuffer buffer = new StringBuffer();

        for (int i = 0, l = list.size(); i < l; i++) {
            FiletransSubtitle item = list.get(i);
            buffer.append(i + 1);
            buffer.append(System.getProperty("line.separator"));
            buffer.append(this.convertMs(Long.valueOf(item.getBegin())) + " --> " + this.convertMs(Long.valueOf(item.getEnd())));
            buffer.append(System.getProperty("line.separator"));
            buffer.append(item.getText());
            buffer.append(System.getProperty("line.separator"));
            buffer.append(System.getProperty("line.separator"));
        }

        log.info("拼接字幕完成，字符数：{}", buffer.length());
        return buffer;
    }

    public String convertMs(Long ms) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss,SSS");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("ETC/GMT-8"));
        return simpleDateFormat.format(ms);
    }

    public String genSubtitle(GenTextReq req) {
        String suffix = ".txt";
        Long filetransId = req.getFiletransId();
        log.info("获取文本");

        FiletransSubtitleExample filetransSubtitleExample = new FiletransSubtitleExample();
        FiletransSubtitleExample.Criteria criteria = filetransSubtitleExample.createCriteria();
        criteria.andFiletransIdEqualTo(req.getFiletransId());
        List<FiletransSubtitle> filetransSubtitleList = filetransSubtitleMapper.selectByExample(filetransSubtitleExample);

        log.info("格式化文本");
        StringBuffer buffer = this.formatSubtitle(filetransSubtitleList);

//        String subtitleFullPath = tempDir + filetransId + suffix;
//        log.info("生成字幕文件: {}", subtitleFullPath);
//
//        FileUtil.mkdir(tempDir);
//        FileUtil.writeBytes(buffer.toString().getBytes(), subtitleFullPath);
//
//        String url = VodUtil.uploadSubtitle(subtitleFullPath);
//        log.info("上传字幕文件到辅助媒资成功: {}", url);
//        log.info("删除本地字幕临时文件：{}", subtitleFullPath);
//        FileUtil.del(subtitleFullPath);
//        return url;
        return uploadFile(filetransId, buffer, suffix);
    }

    private String uploadFile(Long filetransId, StringBuffer buffer, String suffix) {
        String fullPath = tempDir + filetransId + suffix;
        log.info("生成临时文件: {}", fullPath);

        FileUtil.mkdir(tempDir);
        FileUtil.writeBytes(buffer.toString().getBytes(), fullPath);

        String url = VodUtil.uploadSubtitle(fullPath);
        log.info("上传临时文件成功: {}", url);

        log.info("删除临时文件: {}", fullPath);
        FileUtil.del(fullPath);

        return url;
    }
    /**
     * 格式化纯文本
     */
    private StringBuffer formatText(List<FiletransSubtitle> list) {
        log.info("拼接纯文本数据，总行数：{}", list.size());
        StringBuffer buffer = new StringBuffer();

        for (FiletransSubtitle item : list) {
            buffer.append(item.getText());
            buffer.append(System.getProperty("line.separator"));
        }

        log.info("拼接纯文本完成，字符数：{}", buffer.length());
        return buffer;
    }
}