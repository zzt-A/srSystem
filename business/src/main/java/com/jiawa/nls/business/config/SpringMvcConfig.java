package com.jiawa.nls.business.config;

import com.jiawa.nls.business.interceptor.AdminLoginInterceptor;
import com.jiawa.nls.business.interceptor.LogInterceptor;
import com.jiawa.nls.business.interceptor.WebLoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class SpringMvcConfig implements WebMvcConfigurer {

    @Resource
    private LogInterceptor logInterceptor;

    @Resource
    private WebLoginInterceptor webLoginInterceptor;
    @Resource
    private AdminLoginInterceptor adminLoginInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(logInterceptor)
                .addPathPatterns("/**");

        // 登录拦截器：拦截 /web/** 下的接口，排除不需要token校验的路径
        registry.addInterceptor(webLoginInterceptor)
                .addPathPatterns("/web/**")
                .excludePathPatterns(
                        "/web/kaptcha/image-code/*",
                        "/web/member/login",
                        "/web/member/register",
                        "/web/member/reset",
                        "/web/sms-code/send-for-register",
                        "/web/sms-code/send-for-reset",
                        "/web/filetrans/query-task/*",
                        "/web/filetrans/manual-callback"
                );
        // 路径不要包含context-path
        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns(
                        "/admin/kaptcha/image-code/*",
                        "/admin/user/login",
                        "/admin/report/**"
                );
    }
}