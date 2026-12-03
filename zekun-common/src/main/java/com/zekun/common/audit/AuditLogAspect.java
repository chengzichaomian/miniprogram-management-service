/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.audit;

import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.data.LogData;

import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.annotation.Order;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 操作审计切面：拦截所有标注 {@link AuditLog} 的方法，记录结构化审计日志。
 *
 * <p>记录字段：模块、对象类型、操作类型、业务主键、操作者、租户、耗时、结果。
 * 审计本身绝不能影响主流程，因此内部异常一律吞掉并降级为 warn 日志。
 *
 * @since 2024-01-20
 */
@Slf4j
@Aspect
@Component
@Order(-100)
public class AuditLogAspect implements ApplicationContextAware {
    private static final ExpressionParser PARSER = new SpelExpressionParser();

    private static final String DEFAULT_OPERATOR = "-";

    @Autowired(required = false)
    private StructuredAuditWriter auditWriter;

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext ctx) throws BeansException {
        this.applicationContext = ctx;
    }

    /**
     * 织入带审计注解的方法。
     *
     * @param joinPoint 连接点
     * @param auditLog  审计注解
     * @return 原方法返回值
     * @throws Throwable 原方法异常
     */
    @Around("@annotation(auditLog)")
    public Object aroundAudit(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            error = t;
            throw t;
        } finally {
            try {
                record(joinPoint, auditLog, result, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                if (auditLog.required()) {
                    log.warn("Failed to write audit log for {}.", joinPoint.getSignature().toShortString());
                } else {
                    log.debug("Skip audit log for {}.", joinPoint.getSignature().toShortString());
                }
            }
        }
    }

    private void record(ProceedingJoinPoint jp, AuditLog auditLog, Object result, Throwable error, long cost)
            throws IllegalAccessException, InstantiationException {
        boolean success = error == null && resolveChecker(auditLog).isSuccess(result);
        String bizId = resolveBizId(auditLog, jp);
        String operator = safeGet(() -> ZekunContext.getUserId(), DEFAULT_OPERATOR);
        String tenant = safeGet(() -> ZekunContext.getTenantId(), DEFAULT_OPERATOR);

        String line = String.format(
                "AUDIT module=%s object=%s action=%s bizId=%s operator=%s tenant=%s success=%s cost=%dms",
                auditLog.moduleName(), auditLog.objectType(), auditLog.operationName(),
                bizId, operator, tenant, success, cost);

        if (success) {
            log.info(line);
        } else {
            log.warn(line + " error=" + (error == null ? "business-failed" : error.getClass().getSimpleName()));
        }

        // 同步到线程内的日志上下文，便于上层流程日志串联
        try {
            LogData.putParams("bizId", bizId);
            LogData.putParams("action", auditLog.operationName());
            LogData.step(line);
        } catch (Exception ignored) {
            log.debug("LogData context not available.");
        }

        if (auditWriter != null) {
            auditWriter.write(new StructuredAuditEntry(auditLog.moduleName(), auditLog.objectType(),
                    auditLog.operationName(), bizId, operator, tenant, success, cost,
                    error == null ? null : error.getClass().getName()));
        }
    }

    private AuditResultChecker resolveChecker(AuditLog auditLog) throws IllegalAccessException, InstantiationException {
        Class<? extends AuditResultChecker> type = auditLog.resultChecker();
        if (type == AuditResultChecker.class || type.isInterface()) {
            return new AuditResultChecker() {
            };
        }
        if (applicationContext != null) {
            try {
                return applicationContext.getBean(type);
            } catch (Exception ignored) {
                // 无对应 Bean 时退化为反射创建
            }
        }
        return type.newInstance();
    }

    private String resolveBizId(AuditLog auditLog, ProceedingJoinPoint jp) {
        String spel = auditLog.paramSpel();
        if (spel == null || spel.isEmpty()) {
            return "-";
        }
        try {
            MethodSignature signature = (MethodSignature) jp.getSignature();
            String[] names = signature.getParameterNames();
            Object[] args = jp.getArgs();
            StandardEvaluationContext ctx = new StandardEvaluationContext();
            if (names != null) {
                for (int i = 0; i < names.length && i < args.length; i++) {
                    ctx.setVariable(names[i], args[i]);
                }
            }
            ctx.setVariable("args", args);
            Object value = PARSER.parseExpression(spel).getValue(ctx);
            return value == null ? "-" : String.valueOf(value);
        } catch (Exception e) {
            log.debug("Failed to evaluate bizId expression: {}", spel);
            return "-";
        }
    }

    private String safeGet(java.util.function.Supplier<String> supplier, String fallback) {
        try {
            String v = supplier.get();
            return v == null ? fallback : v;
        } catch (Exception e) {
            return fallback;
        }
    }

    /**
     * 便于单测直接调用方法上的注解。
     *
     * @param method 方法
     * @return 注解或 null
     */
    static AuditLog find(Method method) {
        return method.getAnnotation(AuditLog.class);
    }
}
