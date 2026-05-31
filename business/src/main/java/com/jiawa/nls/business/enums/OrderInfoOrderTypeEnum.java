package com.jiawa.nls.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum OrderInfoOrderTypeEnum {

    FILETRANS_PAY("1", "语音识别单次付费"),
    ;

    private String code;
    private String desc;
}