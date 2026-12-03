/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rolecheck.service;

import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.rolecheck.annotation.RoleType;
import lombok.extern.slf4j.Slf4j;

/**
 * 校验登录上下文中的帐户角色是否与注解一致
 *
 * @since 2022-03-11
 */
@Slf4j
public class Validate {
    /**
     * 角色校验方法
     *
     * @param paramValue String
     * @return boolean
     */
    public static boolean validateParam(String paramValue) {
        if (RoleType.ALL.getStr().equalsIgnoreCase(paramValue)) {
            log.warn("Rest api can be visited all.");
            return true;
        }
        if (paramValue.equalsIgnoreCase(ZekunContext.getAccountType())) {
            return true;
        }
        return false;
    }
}
