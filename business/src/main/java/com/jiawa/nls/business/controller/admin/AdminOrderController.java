package com.jiawa.nls.business.controller.admin;

import com.jiawa.nls.business.req.OrderInfoQueryReq;
import com.jiawa.nls.business.resp.CommonResp;
import com.jiawa.nls.business.resp.OrderInfoQueryResp;
import com.jiawa.nls.business.resp.PageResp;
import com.jiawa.nls.business.service.OrderInfoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Resource
    private OrderInfoService orderInfoService;

    @GetMapping("/query")
    public CommonResp<PageResp<OrderInfoQueryResp>> query(@Valid OrderInfoQueryReq req) {
        PageResp<OrderInfoQueryResp> pageResp = orderInfoService.query(req);
        return new CommonResp<>(pageResp);
    }

    @DeleteMapping("/delete/{id}")
    public CommonResp<Object> delete(@PathVariable Long id) {
        orderInfoService.delete(id);
        return new CommonResp<>();
    }

}
