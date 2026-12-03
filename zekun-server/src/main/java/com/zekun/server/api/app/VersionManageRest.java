/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.app;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.bean.versionmanagement.config.QueryVersionConfigRequest;
import com.zekun.server.bean.versionmanagement.config.VersionConfigResponse;
import com.zekun.server.constants.Constants;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.MiniappManagementService;
import com.zekun.server.service.versionmanagement.VersionConfigService;
import com.zekun.server.service.versionmanagement.VersionManagementService;
import com.zekun.common.audit.AuditLog;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * sdk查询版本启动参数接口
 *
 * @since 2022-03-15
 */
@RestController
@RequestMapping(value = RestConstants.VERSION_MANAGE_PATH, produces = "application/json")
public class VersionManageRest {
    @Autowired
    private MiniappManagementService miniappManagementService;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private VersionManagementService versionManagementService;

    @Autowired
    private VersionConfigService versionConfigService;

    /**
     * 获取版本启动参数
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param request 请求
     * @return 启动参数列表
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE, objectType = RestConstants.VERSION_MANAGE_PATH
        + RestConstants.QUERY_VERSION_CONFIG, operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(RestConstants.QUERY_VERSION_CONFIG)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<VersionConfigResponse> queryVersionConfig(
        @RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId, @RequestBody QueryVersionConfigRequest request) {
        String mappId = request.getMappId();
        // 先校验三方ID是否有权操作请求体中mappId对应的小程序
        miniappManagementService.checkThirdPartyIdValid(mappId, thirdPartyId);
        // 小程序是否为激活态
        appCenterService.checkMiniAppStatus(mappId);
        String versionId = request.getMappVersionId();
        if (StringUtils.isNotEmpty(versionId)) {
            versionManagementService.checkMappVersionId(mappId, versionId);
        } else {
            VersionInfo versionInfo = miniappManagementService.getVersionInfo(mappId, thirdPartyId);
            versionId = versionInfo == null ? null : versionInfo.getMappVersionId();
        }

        VersionConfigResponse data = versionConfigService.queryVersionConfig(mappId, versionId);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }
}
