package com.jiawa.nls.business.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MemberResetReq {
@NotBlank(message = "手机号不能为空")
    private String mobile;
@NotBlank(message = "密码不能为空")
    private String password;
@NotBlank(message = "验证码不能为空")
    private String code;
}
