package com.jiawa.nls.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.jiawa.nls.business.domain.Demo;
import com.jiawa.nls.business.domain.DemoExample;
import com.jiawa.nls.business.exception.BusinessException;
import com.jiawa.nls.business.enums.BusinessExceptionEnum;
import com.jiawa.nls.business.mapper.DemoMapper;
import com.jiawa.nls.business.mapper.cust.DemoMapperCust;
import com.jiawa.nls.business.req.DemoQueryReq;
import com.jiawa.nls.business.resp.DemoQueryResp;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DemoService {
    @Resource
    private DemoMapperCust demoMapperCust;
    @Resource
    private DemoMapper demoMapper;
    public int count(){

        return Math.toIntExact(demoMapper.countByExample(null));
    }
    public List<Demo> query(String mobile){
        // 1. 创建 DemoExample 对象，用于封装查询条件
        DemoExample demoExample = new DemoExample();
        // 2. 设置排序子句，表示按 id 字段升序排列
        demoExample.setOrderByClause("id asc");
        // 3. 创建 Criteria 对象，用于添加具体的字段条件
        DemoExample.Criteria criteria = demoExample.createCriteria();
        // 4. 添加条件：mobile 字段等于传入的 mobile 参数
        if(mobile!=null){
            criteria.andMobileEqualTo(mobile);
        }
        // 5. 调用 Mapper 的 selectByExample 方法执行查询，返回符合条件的记录列表
        List<Demo> list = demoMapper.selectByExample(demoExample);
        // 6. 返回查询结果列表
        return list;
    }
    public List<DemoQueryResp> query(DemoQueryReq req){
        String mobile=req.getMobile();
        // 1. 创建 DemoExample 对象，用于封装查询条件
        DemoExample demoExample = new DemoExample();
        // 2. 设置排序子句，表示按 id 字段升序排列
        demoExample.setOrderByClause("id asc");
        // 3. 创建 Criteria 对象，用于添加具体的字段条件
        DemoExample.Criteria criteria = demoExample.createCriteria();
        // 4. 添加条件：mobile 字段等于传入的 mobile 参数
//        System.out.println(mobile);
//        if(mobile!=null){
//            criteria.andMobileEqualTo(mobile);
//        }
        if(StrUtil.isBlank(mobile)){
            throw new BusinessException(BusinessExceptionEnum.DEMO_MOBILE_NOT_NULL);
        }
        criteria.andMobileEqualTo(mobile);
        // 5. 调用 Mapper 的 selectByExample 方法执行查询，返回符合条件的记录列表
        List<Demo> list = demoMapper.selectByExample(demoExample);
        // 6. 将查询结果转换为 DemoQueryResp 列表
        List<DemoQueryResp> respList = BeanUtil.copyToList(list, DemoQueryResp.class);
        // 7. 返回查询结果列表
        return respList;
    }

}
