/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner.version;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.versionmanagement.config.QueryVersionConfigRequest;
import com.zekun.server.bean.versionmanagement.config.SaveVersionConfigRequest;
import com.zekun.server.bean.versionmanagement.config.VersionConfigResponse;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.versionmanagement.VersionConfigService;
import com.zekun.server.service.versionmanagement.VersionManagementService;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 版本启动参数管理接口
 *
 * @since 2023-10-28
 */
@RestController
@RequestMapping(value = RestConstants.INNER_VERSION_CONFIG_PATH)
public class VersionConfigManageRest {
    @Autowired
    private VersionManagementService versionManagementService;

    @Autowired
    private VersionConfigService versionConfigService;

    /**
     * 保存版本启动参数
     *
     * @param request the save version config request
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
        objectType = RestConstants.INNER_VERSION_CONFIG_PATH + RestConstants.SAVE,
        operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.SAVE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult saveVersionConfig(@RequestBody SaveVersionConfigRequest request) {
        versionManagementService.checkMappAndVersion(request.getMappId(), request.getMappVersionId());
        versionConfigService.saveVersionConfig(request);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 查询版本配置参数
     *
     * @param request the query version config request
     * @return 小程序版本启动信息
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
        objectType = RestConstants.INNER_VERSION_CONFIG_PATH + RestConstants.QUERY,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<VersionConfigResponse> queryVersionConfig(@RequestBody QueryVersionConfigRequest request) {
        versionManagementService.checkMappAndVersionExcludeStatus(request.getMappId(), request.getMappVersionId());
        VersionConfigResponse data = this.versionConfigService.queryVersionConfig(request.getMappId(),
            request.getMappVersionId());
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }
}
