/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rolecheck.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * api角色权限校验
 *
 * @since 2022-03-11
 */
@Retention(RetentionPolicy.RUNTIME)
@Target( {ElementType.METHOD})
public @interface ApiPermission {
    /**
     * Value api permission
     *
     * @return the api role type
     */
    RoleType[] value() default RoleType.DEVELOPER;
}
