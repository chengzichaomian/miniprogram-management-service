/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.ConfigInfo;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.ConfigManagementService;
import com.zekun.server.service.keymanagement.KeyManagementService;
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
@RequestMapping(RestConstants.INNER_CONFIG_MANAGEMENT_PATH)
public class ConfigManagementRest {
    @Autowired
    private ConfigManagementService configManagementService;

    @Autowired
    private KeyManagementService keyManagementService;

    /**
     * 获取配置信息
     *
     * @return 配置信息
     * @since 2022-11-22
     */
    @AuditLog(moduleName = RestConstants.CONFIG_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_CONFIG_MANAGEMENT_PATH + RestConstants.GET_CONFIG_INTO,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.GET_CONFIG_INTO)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<ConfigInfo> getConfigInfo() {
        return this.configManagementService.getConfigInfo();
    }

    /**
     * 管理员更新签名秘钥配置
     *
     * @return 配置信息
     * @since 2022-11-22
     */
    @AuditLog(moduleName = RestConstants.CONFIG_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_CONFIG_MANAGEMENT_PATH + RestConstants.UPDATE_KEY_CONFIG,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE_KEY_CONFIG)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult updateKeyInfo() {
        return this.keyManagementService.updateKeysInfo();
    }
}
