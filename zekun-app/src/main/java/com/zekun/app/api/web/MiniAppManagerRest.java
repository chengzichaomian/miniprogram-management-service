/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.web;

import com.zekun.app.bean.AppMemberInfo;
import com.zekun.app.bean.MiniAppInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.appcenter.QueryAppDetailRequest;
import com.zekun.app.bean.appmanage.AppListRequest;
import com.zekun.app.bean.appmanage.QueryAppDetailWithPaginationRequest;
import com.zekun.app.bean.auditmanagement.AuditAppListRequest;
import com.zekun.app.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.app.bean.auditmanagement.AuditResultRequest;
import com.zekun.app.bean.auditmanagement.RecordListReponse;
import com.zekun.app.bean.auditmanagement.RecordListRequest;
import com.zekun.app.bean.versionmanagement.VersionInfo;
import com.zekun.app.constants.WebRestConstants;
import com.zekun.app.service.AppManageService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序运营管理相关接口
 *
 * @since 2022-3-1
 */
@RestController
@RequestMapping(WebRestConstants.MINIAPP_MANAGEMENT_V1)
public class MiniAppManagerRest {
    @Autowired
    private AppManageService appManageService;

    /**
     * 查询超管下所有小程序列表
     *
     * @param appListRequest 请求体
     * @return 查询超管下所有小程序列表
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_APPLIST,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_APPLIST)
    public ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(@RequestBody AppListRequest appListRequest)
            throws ZekunException {
        return this.appManageService.queryAppList(appListRequest);
    }

    /**
     * 管理员查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_APP_BASE_INFO,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_APP_BASE_INFO)
    public ZekunResult<MiniAppInfo> queryAppBaseInfo(@RequestBody QueryAppDetailRequest request) throws ZekunException {
        return this.appManageService.queryAppBaseInfo(request);
    }

    /**
     * 管理员查询某个小程序的版本信息
     *
     * @param request 请求体
     * @return 小程序版本信息
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_APP_VERSION_INFO,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_APP_VERSION_INFO)
    public ZekunResult<MiniAppResponse<VersionInfo>> queryAppVersions(
            @RequestBody QueryAppDetailWithPaginationRequest request) throws ZekunException {
        return this.appManageService.queryAppVersions(request);
    }

    /**
     * 管理员查询某个小程序的成员信息
     *
     * @param request 请求体
     * @return 小程序成员信息
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_APP_MEMBER_INFO,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_APP_MEMBER_INFO)
    public ZekunResult<MiniAppResponse<AppMemberInfo>> queryAppMembers(
            @RequestBody QueryAppDetailWithPaginationRequest request) throws ZekunException {
        return this.appManageService.queryAppMembers(request);
    }

    /**
     * 管理员查询所有待审核小程序
     *
     * @param auditAppListRequest 请求体
     * @return 所有待审核列表
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_AUDIT_APPLIST,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_AUDIT_APPLIST)
    public ZekunResult<MiniAppResponse<AuditAppListResponseEntry>> queryAuditAppList(
            @RequestBody AuditAppListRequest auditAppListRequest) throws ZekunException {
        return this.appManageService.queryAuditAppList(auditAppListRequest);
    }

    /**
     * 管理员审核小程序结果
     *
     * @param auditResultRequest 请求体
     * @return 审核更新结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_AUDIT_RESULT,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_AUDIT_RESULT)
    public ZekunResult auditAppResult(@RequestBody AuditResultRequest auditResultRequest) throws ZekunException {
        return this.appManageService.auditAppResult(auditResultRequest);
    }

    /**
     * 管理员查询所有审核记录
     *
     * @param recordListRequest 请求体
     * @return 审核记录列表
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_AUDIT_RECORD_LIST,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_AUDIT_RECORD_LIST)
    public ZekunResult<MiniAppResponse<RecordListReponse>> queryAuditRecordList(
            @RequestBody RecordListRequest recordListRequest) throws ZekunException {
        return this.appManageService.queryAuditRecordAppList(recordListRequest);
    }

    /**
     * 管理员解禁应用
     *
     * @param request 请求体
     * @return 解禁成功或失败
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.ACTIVE_MINIAPP,
            operationName = LogData.OperateType.MODIFY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.ACTIVE_MINIAPP)
    public ZekunResult active(@RequestBody QueryAppDetailRequest request) throws ZekunException {
        return this.appManageService.active(request);
    }

    /**
     * 管理员禁用应用
     *
     * @param request 请求体
     * @return 禁用成功或失败
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
            objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.INACTIVE_MINIAPP,
            operationName = LogData.OperateType.MODIFY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.INACTIVE_MINIAPP)
    public ZekunResult inactive(@RequestBody QueryAppDetailRequest request) throws ZekunException {
        return this.appManageService.inactive(request);
    }

    /**
     * 管理员废弃应用
     *
     * @param request 请求体
     * @return 废弃成功或失败
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_MANAGE_MODULE,
        objectType = WebRestConstants.MINIAPP_MANAGEMENT_V1 + WebRestConstants.DEPRECATE_MINIAPP,
        operationName = LogData.OperateType.MODIFY,
        resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.DEPRECATE_MINIAPP)
    public ZekunResult deprecate(@RequestBody QueryAppDetailRequest request) throws ZekunException {
        return this.appManageService.deprecate(request);
    }
}
