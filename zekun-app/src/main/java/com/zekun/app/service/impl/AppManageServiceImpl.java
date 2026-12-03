/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.impl;

import static com.zekun.app.constants.RestConstants.MANAGER_ACTIVE_APP_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_DEPRECATE_APP_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_INACTIVE_APP_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_APP_BASE_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_APP_LIST_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_APP_MEMBERS_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_APP_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_AUDITAPP_LIST_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_AUDIT_RESULT_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_RECORD_LIST_PATH;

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
import com.zekun.app.service.AppManageService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.rest.service.ZekunRestService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * 应用管理相关业务实现
 *
 * @since 2022-3-1
 */

@Service
public class AppManageServiceImpl implements AppManageService {
    @Value("${zekun.service.zekunServiceName}")
    private String zekunServiceName;

    @Autowired
    private ZekunRestService zekunRestService;

    private static class ZekunResultTypeReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<MiniAppInfo>>> {
    }

    private static class ZekunResultBaseInfoReference extends ParameterizedTypeReference<ZekunResult<MiniAppInfo>> {
    }

    private static class ZekunResultAppVersionsReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<VersionInfo>>> {
    }

    private static class ZekunResultAppMembersReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<AppMemberInfo>>> {
    }

    private static class ZekunResultAuditAppReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<AuditAppListResponseEntry>>> {
    }

    private static class ZekunResultRecordReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<RecordListReponse>>> {
    }

    private static class ZekunResultAuditReference extends ParameterizedTypeReference<ZekunResult> {
    }

    /**
     * 超管账号下的所有应用信息和分页信息
     *
     * @param appListRequest 请求参数
     * @return 超管账号下的所有应用信息和分页信息
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(AppListRequest appListRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_APP_LIST_PATH, appListRequest,
                new ZekunResultTypeReference());
    }

    /**
     * 管理员查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    @Override
    public ZekunResult<MiniAppInfo> queryAppBaseInfo(QueryAppDetailRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_APP_BASE_PATH, request,
                new ZekunResultBaseInfoReference());
    }

    /**
     * 管理员查询某个小程序的版本信息
     *
     * @param request 请求体
     * @return 小程序版本信息
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    @Override
    public ZekunResult<MiniAppResponse<VersionInfo>> queryAppVersions(QueryAppDetailWithPaginationRequest request)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_APP_VERSIONS_PATH, request,
                new ZekunResultAppVersionsReference());
    }

    /**
     * 管理员查询某个小程序的成员信息
     *
     * @param request 请求体
     * @return 小程序成员信息
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    @Override
    public ZekunResult<MiniAppResponse<AppMemberInfo>> queryAppMembers(QueryAppDetailWithPaginationRequest request)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_APP_MEMBERS_PATH, request,
                new ZekunResultAppMembersReference());
    }

    /**
     * 管理员查询所有待审核小程序
     *
     * @param auditAppListRequest 请求体
     * @return 所有待审核列表
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult<MiniAppResponse<AuditAppListResponseEntry>> queryAuditAppList(
            AuditAppListRequest auditAppListRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_AUDITAPP_LIST_PATH, auditAppListRequest,
                new ZekunResultAuditAppReference());
    }

    /**
     * 管理员审核小程序结果
     *
     * @param auditResultRequest 请求参数
     * @return 审核更新结果
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult auditAppResult(AuditResultRequest auditResultRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_AUDIT_RESULT_PATH, auditResultRequest,
                new ZekunResultAuditReference());
    }

    /**
     * 管理员查询所有审核记录
     *
     * @param recordListRequest 请求体
     * @return 所有审核记录列表
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult<MiniAppResponse<RecordListReponse>> queryAuditRecordAppList(RecordListRequest recordListRequest)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_RECORD_LIST_PATH, recordListRequest,
                new ZekunResultRecordReference());
    }

    /**
     * 管理员禁用应用
     *
     * @param request 请求体
     * @return 禁用成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-4-1
     */
    @Override
    public ZekunResult inactive(QueryAppDetailRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_INACTIVE_APP_PATH, request,
                new ZekunResultAuditReference());
    }

    @Override
    public ZekunResult deprecate(QueryAppDetailRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_DEPRECATE_APP_PATH, request,
            new ZekunResultAuditReference());
    }

    /**
     * 管理员解禁应用
     *
     * @param request 请求体
     * @return 解禁成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-4-1
     */
    @Override
    public ZekunResult active(QueryAppDetailRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_ACTIVE_APP_PATH, request,
                new ZekunResultAuditReference());
    }
}
