package com.jiawa.nls.business.enums;

import lombok.Getter;

public enum BusinessExceptionEnum {

    DEMO_MOBILE_NOT_NULL("手机号不能为空！！！"),
    SMS_CODE_SEND_ERROR("短信发送失败，请联系管理员或稍后联系"),
    MEMBER_MOBILE_HAD_REGISTER("手机号已被注册"),
    MEMBER_MOBILE_NOT_REGISTER("手机号未注册"),
    SMS_CODE_ERROR("短信验证码不正确"),
    SMS_CODE_EXPIRED("短信验证码未发送或已过期，请重新发送短信"),
    IMAGE_CODE_ERROR("图片验证码不正确"),
    IMAGE_CODE_EXPIRED("图片验证码已过期，请刷新重试"),
    SMS_CODE_TOO_FREQUENT("短信请求过于频繁"),
    FILETRANS_TRANS_ERROR("录音文件识别请求失败"),
    GET_SUBTITLE_ERROR("生成字幕文件失败"),
    FILETRANS_CAL_AMOUNT_ERROR("收费金额计算异常"),
    MEMBER_LOGIN_ERROR("手机号未注册或密码错误"),
    USER_LOGIN_ERROR("管理员登录失败"),
    GEN_SUBTITLE_ERROR("获取错误"),
    PAY_ERROR("支付失败"),
    ALIPAY_ERROR("支付宝支付失败"),
    FILETRANS_AUDIO_PRICE_ERROR("音频转字幕收费金额计算异常");

    @Getter
    private final String desc;

    BusinessExceptionEnum(String desc) {
        this.desc = desc;
    }
}