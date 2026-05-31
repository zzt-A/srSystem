package com.jiawa.nls.business.controller.admin;

import com.jiawa.nls.business.req.MemberQueryReq;
import com.jiawa.nls.business.resp.CommonResp;
import com.jiawa.nls.business.resp.MemberQueryResp;
import com.jiawa.nls.business.resp.PageResp;
import com.jiawa.nls.business.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/member")
public class AdminMemberController {

    @Resource
    private MemberService memberService;

    @GetMapping("/query")
    public CommonResp<PageResp<MemberQueryResp>> query(@Valid MemberQueryReq req) {
        PageResp<MemberQueryResp> pageResp = memberService.query(req);
        return new CommonResp<>(pageResp);
    }

    @DeleteMapping("/delete/{id}")
    public CommonResp<Object> delete(@PathVariable Long id) {
        memberService.delete(id);
        return new CommonResp<>();
    }

}
