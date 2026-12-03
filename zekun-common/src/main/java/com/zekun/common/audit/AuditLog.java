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
 * 操作审计注解，标注在控制器方法上，由 {@link AuditLogAspect} 统一织入。
 *
 * <p>每��次带此注解的调用都会产生一条结构化审计日志，包含：模块、对象类型、
 * 操作类型、耗时、成功与否、操作者与租户。用于满足操作可追溯要求。
 *
 * @since 2024-01-20
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface AuditLog {
    /**
     * 业务模块名，例如 {@code version-management}。
     *
     * @return 模块名
     */
    String moduleName() default "";

    /**
     * 被操作对象的类型，通常为「接口路径 + 动作」。
     *
     * @return 对象类型
     */
    String objectType() default "";

    /**
     * 操作类型，取值见 {@code LogData.OperateType}：ADD/MODIFY/DELETE/QUERY。
     *
     * @return 操作类型
     */
    String operationName() default "";

    /**
     * 用于提取业务主键的 SpEL 表达式，例如 {@code "#request.mappId"}。
     *
     * @return SpEL 表达式，默认不提取
     */
    String paramSpel() default "";

    /**
     * 判断调用是否成功的校验器，需实现 {@link AuditResultChecker}。
     *
     * @return 校验器类型
     */
    Class<? extends AuditResultChecker> resultChecker() default AuditResultChecker.class;

    /**
     * 是否必须记录。为 false 时即使发生异常也不会向外抛错，仅记录告警。
     *
     * @return 是否必须记录
     */
    boolean required() default true;
}
