/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.log.aspect;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.annotation.ApiLog;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.log.processor.AopLogProcessor;

import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.stereotype.Component;

/**
 * 切面处理类，操作日志异常日志记录处理
 *
 * @since 2023-01-09
 */
@Aspect
@Component
@Slf4j
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class LogAspect {
    @Autowired
    AopLogProcessor aopLogProcessor;

    private static final String PROCESS_LOG_POINTCUT = "@annotation(com.zekun.common.log.annotation.ProcessLog) || @within(com.zekun.common.log.annotation.ProcessLog)";

    private static final String API_LOG_POINTCUT = "@annotation(com.zekun.common.log.annotation.ApiLog)";

    /**
     * 接口日志切面方法
     *
     * @param point 切点
     * @return 接口方法返回值
     * @throws Throwable 接口方法抛出异常
     */
    @Around(value = LogAspect.API_LOG_POINTCUT)
    public Object apiLogAround(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        ApiLog apiLog = signature.getMethod().getAnnotation(ApiLog.class);

        if (apiLog == null) {
            apiLog = point.getTarget().getClass().getAnnotation(ApiLog.class);
        }

        if (apiLog == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }

        return aopLogProcessor.proceedApi(apiLog, point);
    }

    /**
     * 过程日志切面
     *
     * @param point 切点
     * @return 过程方法产生的返回值
     * @throws Throwable 过程产生的异常
     */
    @Around(value = LogAspect.PROCESS_LOG_POINTCUT)
    public Object processLogAround(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        ProcessLog processLog = signature.getMethod().getAnnotation(ProcessLog.class);

        if (processLog == null) {
            processLog = point.getTarget().getClass().getAnnotation(ProcessLog.class);
        }

        if (processLog == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }

        return aopLogProcessor.proceedProcess(processLog, point);
    }
}
