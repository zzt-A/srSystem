package com.jiawa.nls.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum OrderInfoChannelEnum {

    ALIPAY("A", "支付宝"),
    WXPAY("W", "微信");

    private String code;
    private String desc;
}