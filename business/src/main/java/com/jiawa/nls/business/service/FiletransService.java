package com.jiawa.nls.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.vod.model.v20170321.GetMezzanineInfoResponse;
import com.aliyuncs.vod.model.v20170321.GetVideoInfoResponse;
import com.aliyuncs.vod.model.v20170321.SearchMediaResponse;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiawa.nls.business.context.LoginMemberContext;
import com.jiawa.nls.business.domain.Filetrans;
import com.jiawa.nls.business.domain.FiletransExample;
import com.jiawa.nls.business.enums.BusinessExceptionEnum;
import com.jiawa.nls.business.enums.FiletransPayStatusEnum;
import com.jiawa.nls.business.enums.FiletransStatusEnum;
import com.jiawa.nls.business.enums.OrderInfoOrderTypeEnum;
import com.jiawa.nls.business.exception.BusinessException;
import com.jiawa.nls.business.mapper.FiletransMapper;
import com.jiawa.nls.business.nls.NlsUtil;
import com.jiawa.nls.business.req.FiletransPayReq;
import com.jiawa.nls.business.req.FiletransQueryReq;
import com.jiawa.nls.business.req.OrderInfoPayReq;
import com.jiawa.nls.business.resp.FiletransQueryResp;
import com.jiawa.nls.business.resp.OrderInfoPayResp;
import com.jiawa.nls.business.resp.PageResp;
import com.jiawa.nls.business.util.VodUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import com.alibaba.nacos.client.naming.utils.CollectionUtils;

@Service
@Slf4j
public class FiletransService {
    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private FiletransMapper filetransMapper;

    // 注入字幕服务
    @Resource
    private FiletransSubtitleService filetransSubtitleService;

    public OrderInfoPayResp pay(FiletransPayReq req) throws Exception {
        Date now = new Date();
        // 获取视频信息
        GetVideoInfoResponse videoInfo = VodUtil.getVideoInfo(req.getVod());
        Float duration = videoInfo.getVideo().getDuration();
        log.info("视频: {}, 时长: {}", req.getVod(), duration);
        int second = Math.round(duration);
        Filetrans filetrans = new Filetrans();
        long id = IdUtil.getSnowflakeNextId();
        filetrans.setId(id);
        filetrans.setMemberId(LoginMemberContext.getMember().getId());
        filetrans.setName(req.getName());
        filetrans.setSecond(second);
        filetrans.setAmount(req.getAmount());
        filetrans.setAudio(req.getAudio());
        filetrans.setFileSign(req.getFileSign());
        filetrans.setPayStatus(FiletransPayStatusEnum.I.getCode());
        filetrans.setStatus(FiletransStatusEnum.INIT.getCode());
        filetrans.setLang(req.getLang());
        filetrans.setVod(req.getVod());
        filetrans.setCreatedAt(now);
        filetrans.setUpdatedAt(now);
        filetransMapper.insert(filetrans);

        // 保存订单信息
        OrderInfoPayReq orderInfoPayReq = new OrderInfoPayReq();
        orderInfoPayReq.setOrderType(OrderInfoOrderTypeEnum.FILETRANS_PAY.getCode());
        // 订单表的info字段保存语音识别表的id
        orderInfoPayReq.setInfo(String.valueOf(id));
        orderInfoPayReq.setAmount(req.getAmount());
        orderInfoPayReq.setChannel(req.getChannel());
        orderInfoPayReq.setDesc("语音识别付费");
        return orderInfoService.pay(orderInfoPayReq);
    }

    /**
     * 支付成功后处理
     */
    public void afterPaySuccess(Long id) {
        Date now = new Date();
        Filetrans filetrans = new Filetrans();
        filetrans.setId(id);
        filetrans.setPayStatus(FiletransPayStatusEnum.S.getCode());
        filetrans.setStatus(FiletransStatusEnum.SUBTITLE_INIT.getCode());
        filetrans.setUpdatedAt(now);
        filetransMapper.updateByPrimaryKeySelective(filetrans);

        // 发起语音识别任务
        log.info("发起语音识别任务");
        Filetrans filetransDB = filetransMapper.selectByPrimaryKey(id);

        // 实时获取带签名的音频URL，避免URL过期或无签名导致NLS服务403
        String audioUrl = filetransDB.getAudio();
        if (StrUtil.isNotBlank(filetransDB.getVod())) {
            try {
                GetMezzanineInfoResponse mezzanineInfo = VodUtil.getMezzanineInfo(filetransDB.getVod());
                audioUrl = mezzanineInfo.getMezzanine().getFileURL();
                log.info("通过VOD获取带签名音频URL: {}", audioUrl);
            } catch (Exception e) {
                log.error("获取VOD源文件URL失败，使用原始audio URL: {}", audioUrl, e);
            }
        }
        log.info("发起语音识别任务，音频URL: {}, 语言: {}", audioUrl, filetransDB.getLang());
        CommonResponse commonResponse = NlsUtil.trans(audioUrl, filetransDB.getLang());

        // 增加判空处理
        if (commonResponse == null || commonResponse.getHttpStatus() != 200) {
            log.error("录音文件识别请求失败，响应为空或状态码非200");
            throw new BusinessException(BusinessExceptionEnum.FILETRANS_TRANS_ERROR);
        }

        JSONObject result = JSONObject.parseObject(commonResponse.getData());
        Integer statusCode = result.getInteger("StatusCode");
        String statusText = result.getString("StatusText");
        String taskId = result.getString("TaskId");

        if ("SUCCESS".equals(statusText)) {
            log.info("录音文件识别请求成功响应：" + result.toJSONString());
        } else {
            log.error("录音文件识别请求失败：statusCode={}, statusText={}, response={}", statusCode, statusText, result.toJSONString());
            throw new BusinessException(BusinessExceptionEnum.FILETRANS_TRANS_ERROR, "语音识别任务创建失败，状态码：" + statusCode);
        }

        log.info("更新语音识别状态为：生成字幕中");
        Filetrans filetransAfterNls = new Filetrans();
        filetransAfterNls.setId(id);
        filetransAfterNls.setStatus(FiletransStatusEnum.SUBTITLE_PENDING.getCode());
        filetransAfterNls.setUpdatedAt(now);
        filetransAfterNls.setTaskId(taskId);
        filetransAfterNls.setTransTime(now);
        filetransAfterNls.setTransStatusCode(statusCode);
        filetransAfterNls.setTransStatusText(statusText);
        filetransMapper.updateByPrimaryKeySelective(filetransAfterNls);
    }

    /**
     * 识别完成后，更新对应语音识别表
     */
    public void afterTrans(JSONObject jsonResult) {
        Date now = new Date();
        String taskId = jsonResult.getString("TaskId");
        Integer statusCode = jsonResult.getInteger("StatusCode");
        String statusText = jsonResult.getString("StatusText");

        Filetrans filetrans = new Filetrans();
        filetrans.setUpdatedAt(now);
        filetrans.setTransStatusCode(statusCode);
        filetrans.setTransStatusText(statusText);

        if ("21050000".equals(statusCode.toString())) {
            filetrans.setSolveTime(new Date(jsonResult.getLong("SolveTime")));
            filetrans.setStatus(FiletransStatusEnum.SUBTITLE_SUCCESS.getCode());
        } else {
            filetrans.setStatus(FiletransStatusEnum.SUBTITLE_FAILURE.getCode());
        }

        FiletransExample filetransExample = new FiletransExample();
        filetransExample.createCriteria()
                .andTaskIdEqualTo(taskId)
                .andStatusEqualTo(FiletransStatusEnum.SUBTITLE_PENDING.getCode());

        // ↓↓↓↓↓ 你截图的代码 完美放在这里 ↓↓↓↓↓
        int i = filetransMapper.updateByExampleSelective(filetrans, filetransExample);

        // 保存字幕结果
        if (i == 0) {
            log.info("未更新到taskId={}, 状态={}/{}, 不保存字幕表",
                    taskId, FiletransStatusEnum.SUBTITLE_PENDING.getCode(),
                    FiletransStatusEnum.SUBTITLE_PENDING.getDesc());
            return;
        }

        if ("21050000".equals(statusCode.toString())) {
            FiletransExample example = new FiletransExample();
            example.createCriteria().andTaskIdEqualTo(taskId);
            List<Filetrans> filetransList = filetransMapper.selectByExample(example);
            Filetrans filetransDB = filetransList.get(0);

            JSONObject result = jsonResult.getJSONObject("Result");
            filetransSubtitleService.saveSubtitle(filetransDB.getId(), result);
        }
    }

    public PageResp<FiletransQueryResp> query(FiletransQueryReq req) {
        FiletransExample filetransExample = new FiletransExample();
        FiletransExample.Criteria criteria = filetransExample.createCriteria();

        if (ObjectUtil.isNotNull(req.getMemberId())) {
            criteria.andMemberIdEqualTo(req.getMemberId());
        }
        if (StrUtil.isNotBlank(req.getLang())) {
            criteria.andLangEqualTo(req.getLang());
        }
        if (StrUtil.isNotBlank(req.getStatus())) {
            criteria.andStatusEqualTo(req.getStatus());
        }
        if (StrUtil.isNotBlank(req.getName())) {
            criteria.andNameLike("%" + req.getName() + "%");
        }

        filetransExample.setOrderByClause("id desc");

        // 开启分页
        PageHelper.startPage(req.getPage(), req.getSize());
        List<Filetrans> filetransList = filetransMapper.selectByExample(filetransExample);

        // 构造分页返回信息
        PageResp<FiletransQueryResp> pageResp = new PageResp<>();
        PageInfo<Filetrans> pageInfo = new PageInfo<>(filetransList);
        pageResp.setTotal(pageInfo.getTotal());

        // 转换为响应对象列表
        List<FiletransQueryResp> respList = BeanUtil.copyToList(filetransList, FiletransQueryResp.class);
        pageResp.setList(respList);

        return pageResp;
    }

    /*
    no usages  new
     */
    public void deleteVodJob() {
        try {
            Date date = new Date();
            Date start = DateUtil.offsetDay(date, -30);
            String startStr = DateUtil.format(start, "yyyy-MM-dd") + "T00:00:00Z";
            Date end = DateUtil.offsetDay(date, -15);
            String endStr = DateUtil.format(end, "yyyy-MM-dd") + "T00:00:00Z";
            log.info("删除过期VOD，查询列表日期范围：" + startStr + ", " + endStr);
            SearchMediaResponse searchMediaResponse = VodUtil.searchByCreationTime(startStr, endStr);
            List<SearchMediaResponse.Media> mediaList = searchMediaResponse.getMediaList();
            if (!CollectionUtils.isEmpty(mediaList)) {
                for (SearchMediaResponse.Media media : mediaList) {
                    try {
                        VodUtil.deleteVideo(media.getMediaId());
                    } catch (Exception e) {
                        log.error("删除过期VOD异常：" + media.getMediaId(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("删除期VOD异常", e);
        }
    }

}