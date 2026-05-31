package com.jiawa.nls.business.exception;

import com.jiawa.nls.business.enums.BusinessExceptionEnum;

public class BusinessException extends RuntimeException {
    private BusinessExceptionEnum e;

    public BusinessException(BusinessExceptionEnum e) {
        super(e.getDesc());
        this.e = e;
    }

    public BusinessException(BusinessExceptionEnum e, String message) {
        super(message);
        this.e = e;
    }

    /**
     * 不写入堆栈信息，简化日常日志，提高性能
     */
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }

    public BusinessExceptionEnum getE() {
        return e;
    }
}