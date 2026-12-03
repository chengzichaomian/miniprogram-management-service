/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.web;

import com.zekun.app.bean.ConfigInfo;
import com.zekun.app.constants.WebRestConstants;
import com.zekun.app.service.ConfigManagementService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 配置管理
 *
 * @since 2022-11-22
 */
@RestController
@RequestMapping(WebRestConstants.CONFIG_MANAGEMENT_V1)
public class ConfigManagementRest {
    @Autowired
    private ConfigManagementService configManagementService;

    /**
     * 获取配置项
     *
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-11-22
     */
    @AuditLog(moduleName = WebRestConstants.CONFIG_MANAGEMENT,
            objectType = WebRestConstants.CONFIG_MANAGEMENT_V1 + WebRestConstants.GET_CONFIG_INTO,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = WebRestConstants.GET_CONFIG_INTO)
    public ZekunResult<ConfigInfo> getConfigInfo() throws ZekunException {
        return this.configManagementService.getConfigInfo();
    }

    /**
     * 更新秘钥信息
     *
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-11-22
     */
    @AuditLog(moduleName = WebRestConstants.CONFIG_MANAGEMENT,
            objectType = WebRestConstants.CONFIG_MANAGEMENT_V1 + WebRestConstants.UPDATE_KEY_CONFIG,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.UPDATE_KEY_CONFIG)
    public ZekunResult<ConfigInfo> updateKeysInfo() throws ZekunException {
        return this.configManagementService.updateKeysInfo();
    }
}
