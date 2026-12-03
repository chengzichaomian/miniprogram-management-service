/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.VersionUploadService;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 小程序包管理服务
 *
 * @since 2022-05-11
 */
@RestController
@RequestMapping(RestConstants.INNER_PKG_MANAGEMENT_PATH)
@Slf4j
public class PkgManageRest {
    @Autowired
    private VersionUploadService versionUploadService;

    @Autowired
    private AppCenterService appCenterService;

    /**
     * 上传开发版本,增加多包场景
     *
     * @param request HttpServletRequest
     * @param resp HttpServletResponse
     * @return ZekunResult 上传结果
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_PKG_MANAGEMENT_PATH + RestConstants.INNER_UPLOAD_PACKAGE,
            operationName = LogData.OperateType.ADD, paramSpel = "#request.getParameter(\"mappId\")",
            resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.INNER_UPLOAD_PACKAGE, method = RequestMethod.POST)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult uploadMiniAppPkg(HttpServletRequest request, HttpServletResponse resp) {
        String mappId = request.getParameter("mappId");
        appCenterService.checkMappUnderSite(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        return this.versionUploadService.uploadVersion(request, resp);
    }
}
