/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner.hostapp;

import javax.servlet.http.HttpServletRequest;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.hostapp.HostAppInfo;
import com.zekun.server.bean.hostapp.QueryHostAppRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.HostAppManagementService;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 宿主管理开放管理
 *
 * @since 2023-06-08
 */
@RestController
@RequestMapping(value = RestConstants.INNER_HOST_APP_PATH, produces = "application/json")
@Slf4j
public class HostAppManageRest {
    @Autowired
    private HostAppManagementService hostAppManagementService;

    /**
     * 注册宿主应用
     *
     * @param request The create host app request
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.INNER_HOST_APP_PATH + RestConstants.REGISTER_HOSTAPP,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.REGISTER_HOSTAPP)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult registerHostApp(HttpServletRequest request) {
        return this.hostAppManagementService.createHostApp(request);
    }

    /**
     * 更新宿主应用
     *
     * @param request The update host app request
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.INNER_HOST_APP_PATH + RestConstants.UPDATE_HOSTAPP,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE_HOSTAPP)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult updateHostApp(HttpServletRequest request) {
        return hostAppManagementService.updateHostApp(request);
    }

    /**
     * 按名称查询本站点下宿主应用的基本信息
     *
     * @param request 请求体
     * @return 宿主应用基本信息
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.INNER_HOST_APP_PATH + RestConstants.QUERY_HOSTAPP,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_HOSTAPP)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult<MiniAppResponse<HostAppInfo>> queryHostAppByName(@RequestBody QueryHostAppRequest request) {
        return this.hostAppManagementService.getHostAppByName(request);
    }

    /**
     * 查询所有已经绑定关联的宿主应用
     *
     * @param request 请求体
     * @return 宿主应用信息
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.INNER_HOST_APP_PATH + RestConstants.QUERY_HOSTAPP_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_HOSTAPP_LIST)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<HostAppInfo>> queryAssociatedHostList(@RequestBody QueryHostAppRequest request) {
        return this.hostAppManagementService.queryAssociatedHosts(request);
    }
}
