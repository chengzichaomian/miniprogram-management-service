/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.AppMemberExtendInfo;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.appmanage.AppManageRequest;
import com.zekun.server.bean.appmanage.QueryAppDetailWithPaginationRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.enums.AppStatus;
import com.zekun.server.service.AppManagementService;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 应用管理 Rest接口
 *
 * @since 2022-3-3
 */
@RestController
@RequestMapping(RestConstants.INNER_APP_MANAGEMENT_PATH)
public class AppManageRest {
    @Autowired
    private AppManagementService appManagementService;

    /**
     * 管理员查询小程序列表（可查询租户下宿主APP所绑定的小程序，也可查询租户下创建的小程序）
     *
     * @param appListRequest AppManageRequest
     * @return 小程序列表
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.QUERY_APPLIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_APPLIST)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(@RequestBody AppManageRequest appListRequest) {
        // 暂时按请求中是否携带账号字段判断是否为宿主APP粒度查询小程序列表
        boolean isHostAppScope = appListRequest.getAccountId() == null;
        MiniAppResponse<MiniAppInfo> data = appManagementService.queryAppList(appListRequest, isHostAppScope);
        ZekunResult<MiniAppResponse<MiniAppInfo>> result = new ZekunResult<>();
        result.setType(ZekunResultType.SUCCESS);
        result.setData(data);
        return result;
    }

    /**
     * 管理员查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.QUERY_MINIAPP_INFO,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_MINIAPP_INFO)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppInfo> queryAppBaseInfo(@RequestBody QueryAppDetailRequest request) {
        return this.appManagementService.queryAppBaseInfo(request);
    }

    /**
     * 管理员查询某个小程序的版本信息
     *
     * @param request 请求体
     * @return 小程序版本信息
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.ADMIN_QUERY_APP_VERSIONS,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.ADMIN_QUERY_APP_VERSIONS)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<VersionInfo>> queryAppVersions(
            @RequestBody QueryAppDetailWithPaginationRequest request) {
        return this.appManagementService.queryAppVersions(request);
    }

    /**
     * 管理员查询某个小程序的成员信息
     *
     * @param request 请求体
     * @return 小程序成员信息
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.ADMIN_QUERY_APP_MEMBERS,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.ADMIN_QUERY_APP_MEMBERS)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<AppMemberExtendInfo>> queryAppMembers(
            @RequestBody QueryAppDetailWithPaginationRequest request) {
        return appManagementService.queryAppMembers(request);
    }

    /**
     * 管理员解禁应用
     *
     * @param request 请求体
     * @return 解禁成功或失败
     * @since 2022-4-1
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.ADMIN_ACTIVE_APP,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.ADMIN_ACTIVE_APP)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult active(@RequestBody QueryAppDetailRequest request) {
        return appManagementService.updateAppStatus(request, AppStatus.ACTIVE);
    }

    /**
     * 管理员禁用应用
     *
     * @param request 请求体
     * @return 禁用成功或失败
     * @since 2022-4-1
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.ADMIN_INACTIVE_APP,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.ADMIN_INACTIVE_APP)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult inactive(@RequestBody QueryAppDetailRequest request) {
        return appManagementService.updateAppStatus(request, AppStatus.INACTIVE);
    }

    /**
     * 管理员废弃应用
     *
     * @param request 请求体
     * @return 废弃成功或失败
     * @since 2023-8-17
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_MANAGEMENT_PATH + RestConstants.ADMIN_DEPRECATE_APP,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.ADMIN_DEPRECATE_APP)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult deprecate(@RequestBody QueryAppDetailRequest request) {
        return appManagementService.updateAppStatus(request, AppStatus.DEPRECATED);
    }
}
