/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.utils;

import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.utils.SpringUtils;
import com.zekun.server.service.AccountService;
import lombok.extern.slf4j.Slf4j;

import static com.zekun.server.constants.Constants.ADMIN_CENTRAL_MODE;

/**
 * 管理员模式判断
 *
 * @since 2022-08-17
 */
@Slf4j
public class AdminModeUtil {
    /**
     * 根据管理员模式判断是否要获取管理员的租户id
     *
     * @param adminMode 管理员模式
     * @return String
     */
    public static String useTenantIdByAdminMode(String adminMode) {
        String tenantId = null;
        if (!ADMIN_CENTRAL_MODE.equalsIgnoreCase(adminMode)) {
            log.info("Independent tenant administrator.");
            tenantId = ZekunContext.getTenantId();
        }
        return tenantId;
    }

    /**
     * 管理员集中模式只允许数据库有一个ADMIN帐号
     *
     * @param adminMode 管理员模式
     * @return 校验结果
     */
    public static boolean adminModeConfigCorrect(String adminMode) {
        AccountService accountService = SpringUtils.getBean(AccountService.class);
        int nums = accountService.countAdmins();
        if (ADMIN_CENTRAL_MODE.equalsIgnoreCase(adminMode) && nums > 1) {
            log.error("In centralized administrator mode, the database has multiple administrators.");
            return false;
        }
        return true;
    }
}
