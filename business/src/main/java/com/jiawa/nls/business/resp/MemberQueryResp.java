package com.jiawa.nls.business.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import java.util.Date;

@Data
public class MemberQueryResp {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String mobile;

    private String name;

    private Date createdAt;

}
