/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rolecheck.annotation;

/**
 * 功能描述
 *
 * @since 2022-03-11
 */
public enum RoleType {
    /**
     * 管理员
     */
    ADMIN("Admin"),

    /**
     * 开发者
     */
    DEVELOPER("Developer"),

    /**
     * 走其他权限控制，不做校验
     */
    ALL("ALL");


    String str;

    RoleType(String str) {
        this.str = str;
    }

    /**
     * 默认值是开发者
     *
     * @return RoleType
     */

    public static RoleType getDefault() {
        return DEVELOPER;
    }

    /**
     * getStr
     *
     * @return String
     */
    public String getStr() {
        return str;
    }
}
