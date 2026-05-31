package com.jiawa.nls.business.aspect;

import com.alibaba.fastjson.JSONObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Aspect
@Component
public class LogAspect {
    @Pointcut("execution(public * com.jiawa..*Controller.*(..))")
    public void pointcut(){
    }
    //    @Before("pointcut()")
//    public void doBefore(JoinPoint joinPoint){
//        log.info("前置通知");
//    }
    @Around("pointcut()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable{
//        MDC.put("LOG_ID", IdUtil.getSnowflakeNextIdStr());
        log.info("------------- 环绕通知开始 -------------");
        long startTime = System.currentTimeMillis();
        // 开始打印请求日志
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        Signature signature = proceedingJoinPoint.getSignature();
        String name = signature.getName();

        // 打印请求信息
        log.info("请求地址: {} {}", request.getRequestURL().toString(), request.getMethod());
        log.info("类名方法: {}.{}", signature.getDeclaringTypeName(), name);
        log.info("远程地址: {}", request.getRemoteAddr());

        // 打印请求参数
        Object[] args = proceedingJoinPoint.getArgs();
        log.info("请求参数: {}", safeToJson(args));

        Object result=proceedingJoinPoint.proceed();
        log.info("------------- 环绕通知结束 -------------");
        return result;
    }
//    @After("pointcut()")
//    public void doAfter(JoinPoint joinPoint){
//        log.info("后置通知");
//    }

    private String safeToJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj instanceof Object[]) {
            List<Object> safeArgs = new ArrayList<>();
            for (Object arg : (Object[]) obj) {
                if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) {
                    safeArgs.add("[Servlet Object Skipped]");
                } else {
                    safeArgs.add(arg);
                }
            }
            return JSONObject.toJSONString(safeArgs);
        }
        return JSONObject.toJSONString(obj);
    }
}
