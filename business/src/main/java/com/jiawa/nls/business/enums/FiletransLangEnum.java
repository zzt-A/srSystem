package com.jiawa.nls.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum FiletransLangEnum {

    LANG0("YjJd0EB68lsIPSuY", "普通话"),
    LANG1("9m1OUjAzQDushaks", "英语"),
    LANG2("KI3vPo7KdFoydvn", "中英混合"),
    LANG3("94bhkKG58HfDjwjZ", "日语"),
    LANG4("GXV9QmdC95i0fzDL", "泰语"),
    LANG5("mzMlxHVrhyMtB1Hy", "韩语")
    ;

    @Getter
    private final String code;

    @Getter
    private final String desc;

}
