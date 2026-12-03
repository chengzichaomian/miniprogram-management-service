/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.log.processor;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.log.annotation.ApiLog;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.log.collector.LogCollector;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.utils.ServletRequestUtil;

import lombok.extern.slf4j.Slf4j;

import org.apache.hc.core5.util.TextUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

/**
 * 日志切面处理器
 *
 * @since 2023-01-13
 */
@Component
@Slf4j
public class AopLogProcessor {
    final ApplicationContext applicationContext;

    final ResultChecker resultChecker;


    private final Map<Class<? extends LogCollector>, LogCollector> collectors = new HashMap<>();

    public AopLogProcessor(ApplicationContext applicationContext, ResultChecker resultChecker) {
        this.applicationContext = applicationContext;
        this.resultChecker = resultChecker;
    }

    /**
     * 接口日志处理方法
     *
     * @param processLog 接口日志注解
     * @param point 接口日志切点
     * @return 接口方法返回值
     * @throws Throwable 接口方法抛出异常
     */
    public Object proceedApi(ApiLog processLog, ProceedingJoinPoint point) throws Throwable {
        try {
            LogData data = LogData.getCurrent();
            data.setCollector(processLog.collector());
            data.setLoggerName(processLog.loggerName());
            data.putParams("ApiName", processLog.apiName());
            return proceedApi(data, point);
        } finally {
            LogData.removeCurrent();
        }
    }

    /**
     * 处理过程方法
     *
     * @param processLog 过程日志注解
     * @param point 过程方法切点
     * @return 过程方法返回值
     * @throws Throwable 过程方法抛出异常
     */
    public Object proceedProcess(ProcessLog processLog, ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        MethodSignature signature = (MethodSignature) point.getSignature();
        Logger logger = LoggerFactory.getLogger(processLog.logName());
        logger.info("Start : {}#{}", point.getTarget().getClass().getSimpleName(), signature.getMethod().getName());
        Object result = null;
        boolean success = false;
        try {
            result = point.proceed();
            if (result != null && !(result instanceof ZekunResult)) {
                success = true;
            } else {
                success = dealResult(result);
            }
            return result;
        } catch (Throwable throwable) {
            if (TextUtils.isEmpty(throwable.getMessage())) {
                logger.error("Fail: " + throwable);
            } else {
                logger.error("Fail: " + throwable.getMessage());
            }

            throw buildThrowable(throwable);
        } finally {
            logger.info("End: {}#{}, result: {}, cost: {}", point.getTarget().getClass().getSimpleName(), signature.getMethod().getName(), success, System.currentTimeMillis() - startTime);
        }
    }

    private boolean dealResult(Object result) {
        if (result == null) {
            return true;
        } else {
            return resultChecker.isSuccess(result);
        }
    }

    /**
     * 处理接口日志
     *
     * @param data 日志数据
     * @param point 日志切点
     * @return 接口方法返回值
     * @throws Throwable 接口方法抛出异常
     */
    public Object proceedApi(LogData data, ProceedingJoinPoint point) throws Throwable {
        Object result = null;
        boolean success = false;
        HttpServletRequest request = ServletRequestUtil.getRequest();
        String reqUrl = "";
        String method = "";
        if (request != null && request.getRequestURL() != null) {
            reqUrl = request.getRequestURL().toString();
            method = request.getMethod();
        }
        Logger logger = LoggerFactory.getLogger(data.getLoggerName());
        logger.info("{} start", reqUrl);
        try {
            result = point.proceed();
            success = dealResult(result);
            return result;
        } catch (Throwable throwable) {
            if (TextUtils.isEmpty(throwable.getMessage())) {
                logger.error("Fail: " + throwable);
            } else {
                logger.error("Fail: " + throwable.getMessage());
            }
            throw buildThrowable(throwable);
        } finally {
            if (data != null) {
                if (data.getLogDate() != null) {
                    data.setCostTime(System.currentTimeMillis() - data.getLogDate().getTime());
                }
                MethodSignature signature = (MethodSignature) point.getSignature();
                data.setMethod(signature.getDeclaringTypeName() + "#" + signature.getName());
                data.setHttpMethod(method);
                data.setReqUrl(reqUrl);
                data.setSuccess(success);
                if (!success && result instanceof ZekunResult) {
                    LogData.step("fail reason: {}", ((ZekunResult<?>) result).getMessage());
                }
                LogData.setCurrent(data);
                selectLogCollector(data.getCollector()).collect(data);
            }
        }
    }

    private ZekunRuntimeException buildThrowable(Throwable throwable) {
        if (throwable instanceof ZekunRuntimeException) {
            return new ZekunRuntimeException(((ZekunRuntimeException) throwable).getResult());
        }

        return new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, throwable.getMessage()));
    }

    /**
     * 选择一个收集器进行执行
     *
     * @param  logCollectorClz 收集器
     * @return 收集器
     */
    private LogCollector selectLogCollector(Class<? extends LogCollector> logCollectorClz) {
        LogCollector collector;
        try {
            collector = applicationContext.getBean(logCollectorClz);
        } catch (Exception e) {
            log.error("selectLogCollector Exception");
            collector = collectors.get(logCollectorClz);
            if (collector == null) {
                collector = BeanUtils.instantiateClass(logCollectorClz);
                collectors.put(logCollectorClz, collector);
            }
        }
        return collector;
    }
}
