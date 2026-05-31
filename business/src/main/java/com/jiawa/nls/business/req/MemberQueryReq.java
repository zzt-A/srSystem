package com.jiawa.nls.business.req;

import lombok.Data;

@Data
public class MemberQueryReq extends PageReq {

    private String mobile;
    private String name;

}
