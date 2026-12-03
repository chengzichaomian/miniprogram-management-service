/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.audit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 显式关闭审计，优先级高于 {@link AuditLog}。
 *
 * <p>用于健康检查、心跳等高频且无业务含义的接口，避免淹没审计流水。
 *
 * @since 2024-01-20
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface NoAuditLog {
    /**
     * 不记录审计的原因，便于评审时快速判断是否合理。
     *
     * @return 原因说明
     */
    String reason() default "";
}
