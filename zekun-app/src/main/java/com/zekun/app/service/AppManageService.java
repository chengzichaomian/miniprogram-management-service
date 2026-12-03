/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service;

import com.zekun.app.bean.appcenter.QueryAppDetailRequest;
import com.zekun.app.bean.AppMemberInfo;
import com.zekun.app.bean.MiniAppInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.appmanage.AppListRequest;
import com.zekun.app.bean.appmanage.QueryAppDetailWithPaginationRequest;
import com.zekun.app.bean.auditmanagement.AuditAppListRequest;
import com.zekun.app.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.app.bean.auditmanagement.AuditResultRequest;
import com.zekun.app.bean.auditmanagement.RecordListReponse;
import com.zekun.app.bean.auditmanagement.RecordListRequest;
import com.zekun.app.bean.versionmanagement.VersionInfo;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

/**
 * 应用管理Service
 *
 * @since 2022-3-1
 */

public interface AppManageService {
    /**
     * 超管查询所有小程序信息
     *
     * @param appListRequest 请求参数
     * @return 超管查询所有小程序信息
     * @throws ZekunException 异常
     * @since 2022-3-1
     */
    ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(AppListRequest appListRequest) throws ZekunException;

    /**
     * 管理员查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    ZekunResult<MiniAppInfo> queryAppBaseInfo(QueryAppDetailRequest request) throws ZekunException;

    /**
     * 管理员查询某个小程序的版本信息
     *
     * @param request 请求体
     * @return 小程序版本信息
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    ZekunResult<MiniAppResponse<VersionInfo>> queryAppVersions(QueryAppDetailWithPaginationRequest request)
            throws ZekunException;

    /**
     * 管理员查询某个小程序的成员信息
     *
     * @param request 请求体
     * @return 小程序成员信息
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    ZekunResult<MiniAppResponse<AppMemberInfo>> queryAppMembers(QueryAppDetailWithPaginationRequest request)
            throws ZekunException;

    /**
     * 管理员查询所有待审核小程序
     *
     * @param auditAppListRequest 请求体
     * @return 所有待审核列表
     * @throws ZekunException 异常
     * @since 2022-3-14
     */
    ZekunResult<MiniAppResponse<AuditAppListResponseEntry>> queryAuditAppList(AuditAppListRequest auditAppListRequest)
            throws ZekunException;

    /**
     * 管理员审核小程序结果
     *
     * @param auditResultRequest 请求参数
     * @return 审核更新结果
     * @throws ZekunException 异常
     * @since 2022-3-15
     */
    ZekunResult auditAppResult(AuditResultRequest auditResultRequest) throws ZekunException;

    /**
     * 管理员查询所有审核记录
     *
     * @param recordListRequest 请求体
     * @return 所有审核记录列表
     * @throws ZekunException 异常
     * @since 2022-3-21
     */
    ZekunResult<MiniAppResponse<RecordListReponse>> queryAuditRecordAppList(RecordListRequest recordListRequest)
            throws ZekunException;

    /**
     * 激活
     *
     * @param request 请求体
     * @return 解禁成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-4-1
     */
    ZekunResult active(QueryAppDetailRequest request) throws ZekunException;

    /**
     * 去激活
     *
     * @param request 请求体
     * @return 禁用成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-4-1
     */
    ZekunResult inactive(QueryAppDetailRequest request) throws ZekunException;

    /**
     * 废弃
     *
     * @param request 请求体
     * @return 废弃成功或失败
     * @throws ZekunException 异常处理
     * @since 2023-8-17
     */
    ZekunResult deprecate(QueryAppDetailRequest request) throws ZekunException;
}
