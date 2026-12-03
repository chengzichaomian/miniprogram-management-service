/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.log.annotation;

import com.zekun.common.log.collector.ConsoleLogCollector;
import com.zekun.common.log.collector.LogCollector;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 功能描述
 *
 * @since 2023-01-10
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@Documented
public @interface ApiLog {
    String apiName();

    String loggerName() default "Zekun interface";

    Class<? extends LogCollector> collector() default ConsoleLogCollector.class;
}
