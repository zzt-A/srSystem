package com.jiawa.nls.business.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.alipay.easysdk.payment.common.models.AlipayTradeQueryResponse;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.jiawa.nls.business.alipay.AliPayService;
import com.jiawa.nls.business.context.LoginMemberContext;
import com.jiawa.nls.business.domain.OrderInfo;
import com.jiawa.nls.business.domain.OrderInfoExample;
import com.jiawa.nls.business.enums.OrderInfoChannelEnum;
import com.jiawa.nls.business.enums.OrderInfoStatusEnum;
import com.jiawa.nls.business.exception.BusinessException;
import com.jiawa.nls.business.enums.BusinessExceptionEnum;
import com.jiawa.nls.business.mapper.OrderInfoMapper;
import com.jiawa.nls.business.req.OrderInfoPayReq;
import com.jiawa.nls.business.req.OrderInfoQueryReq;
import com.jiawa.nls.business.resp.OrderInfoPayResp;
import com.jiawa.nls.business.resp.OrderInfoQueryResp;
import com.jiawa.nls.business.resp.PageResp;
import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class OrderInfoService {

    @Resource
    private OrderInfoMapper orderInfoMapper;

    @Resource
    private AliPayService alipayService;

    @Resource
    private AfterPayService afterPayService;

    /**
     * 保存订单信息并发起支付
     */
    public OrderInfoPayResp pay(OrderInfoPayReq req) {
        Date now = new Date();

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setId(IdUtil.getSnowflakeNextId());
        String orderNo = genOrderNo();
        orderInfo.setOrderNo(orderNo);
        orderInfo.setOrderAt(now);
        orderInfo.setOrderType(req.getOrderType());
        orderInfo.setInfo(req.getInfo());
        orderInfo.setMemberId(LoginMemberContext.getMember().getId());
        orderInfo.setAmount(req.getAmount());
        orderInfo.setPayAt(now);
        orderInfo.setChannel(req.getChannel());
        orderInfo.setChannelAt(null);
        orderInfo.setStatus(OrderInfoStatusEnum.I.getCode()); // 未支付
        orderInfo.setDesc(req.getDesc());
        orderInfo.setCreatedAt(now);
        orderInfo.setUpdatedAt(now);

        orderInfoMapper.insert(orderInfo);

        // 按截图创建返回对象
        OrderInfoPayResp orderInfoPayResp = new OrderInfoPayResp();
        orderInfoPayResp.setOrderNo(orderNo);

        // 支付渠道判断
        if (OrderInfoChannelEnum.ALIPAY.getCode().equals(req.getChannel())) {
            // 调用支付宝下单接口
            AlipayTradePagePayResponse response = alipayService.pay(
                    req.getDesc(),
                    orderNo,
                    req.getAmount().toPlainString()
            );
            // 按截图把支付表单HTML设置到返回对象中
            orderInfoPayResp.setChannelResult(response.getBody());
            return orderInfoPayResp;
        } else {
            log.warn("支付渠道【{}】不存在", req.getChannel());
            throw new BusinessException(BusinessExceptionEnum.PAY_ERROR);
        }
    }

    /**
     * 生成订单号（时间戳 + 3位随机数）
     */
    public String genOrderNo() {
        String no = DateUtil.format(new Date(), "yyyyMMddHHmmssSSS");
        int random = (int) (Math.random() * 900 + 100);
        no = no + random;
        return no;
    }

    public String queryOrderStatus(String orderNo) {
        OrderInfo orderInfo = this.selectByOrderNo(orderNo);

        // 全链路查询
        if (OrderInfoStatusEnum.I.getCode().equals(orderInfo.getStatus())) {
            if (OrderInfoChannelEnum.ALIPAY.getCode().equals(orderInfo.getChannel())) {
                AlipayTradeQueryResponse response = alipayService.query(orderNo);
                String tradeStatus = response.getTradeStatus();
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    String sendPayDate = response.getSendPayDate();
                    Date date = DateUtil.parse(sendPayDate, "yyyy-MM-dd HH:mm:ss");
                    afterPayService.afterPaySuccess(orderNo, date);
                    return OrderInfoStatusEnum.S.getCode();
                }
            }
        }

        return orderInfo.getStatus();
    }

    public OrderInfo selectByOrderNo(String orderNo) {
        OrderInfoExample orderInfoExample = new OrderInfoExample();
        OrderInfoExample.Criteria criteria = orderInfoExample.createCriteria();
        criteria.andOrderNoEqualTo(orderNo);
        List<OrderInfo> list = orderInfoMapper.selectByExample(orderInfoExample);
        if (CollectionUtils.isEmpty(list)) {
            return new OrderInfo();
        }
        return list.get(0);
    }

    /**
     * 支付成功后，将订单更新成S，按状态更新，从I改成S
     * @param orderNo
     * @param channelTime
     */
    public int afterPaySuccess(String orderNo, Date channelTime) {
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setStatus(OrderInfoStatusEnum.S.getCode());
        orderInfo.setChannelAt(channelTime);
        orderInfo.setUpdatedAt(new Date());

        OrderInfoExample orderInfoExample = new OrderInfoExample();
        OrderInfoExample.Criteria criteria = orderInfoExample.createCriteria();
        criteria.andOrderNoEqualTo(orderNo)
                .andStatusEqualTo(OrderInfoStatusEnum.I.getCode());

        return orderInfoMapper.updateByExampleSelective(orderInfo, orderInfoExample);
    }

    public PageResp<OrderInfoQueryResp> query(OrderInfoQueryReq req) {
        OrderInfoExample orderInfoExample = new OrderInfoExample();
        OrderInfoExample.Criteria criteria = orderInfoExample.createCriteria();
        if (req.getStatus() != null) {
            criteria.andStatusEqualTo(req.getStatus());
        }
        orderInfoExample.setOrderByClause("id desc");

        PageHelper.startPage(req.getPage(), req.getSize());
        List<OrderInfo> list = orderInfoMapper.selectByExample(orderInfoExample);

        PageResp<OrderInfoQueryResp> pageResp = new PageResp<>();
        PageInfo<OrderInfo> pageInfo = new PageInfo<>(list);
        pageResp.setTotal(pageInfo.getTotal());
        List<OrderInfoQueryResp> respList = BeanUtil.copyToList(list, OrderInfoQueryResp.class);
        pageResp.setList(respList);

        return pageResp;
    }

    public void delete(Long id) {
        OrderInfoExample orderInfoExample = new OrderInfoExample();
        orderInfoExample.createCriteria().andIdEqualTo(id);
        orderInfoMapper.deleteByExample(orderInfoExample);
    }

}