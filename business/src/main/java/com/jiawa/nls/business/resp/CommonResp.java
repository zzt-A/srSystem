package com.jiawa.nls.business.resp;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommonResp<T> {
    // 业务上成功或者失败
    private boolean success = true;

    private String message;

    // 返回泛型数据，自定义类型
    private T content;

    public CommonResp(T content) {
        this.content = content;
    }
}
