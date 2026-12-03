/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.AppMemberExtendInfo;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.appmanage.AppManageRequest;
import com.zekun.server.bean.appmanage.QueryAppDetailWithPaginationRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.AppStatus;

/**
 * 应用管理 Service
 *
 * @since 2022-3-3
 */

public interface AppManagementService {
    /**
     * 管理员查询小程序列表
     *
     * @param appListRequest 请求体
     * @param isHostAppScope 是否按宿主应用粒度查询，是则查询当前租户下所有宿主APP绑定的小程序列表，否则查询当前租户下创建的小程序列表
     * @return 小程序分页信息
     * @since 2022-3-3
     */
    MiniAppResponse<MiniAppInfo> queryAppList(AppManageRequest appListRequest, boolean isHostAppScope);

    /**
     * 管理员查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     * @since 2022-3-23
     */
    ZekunResult<MiniAppInfo> queryAppBaseInfo(QueryAppDetailRequest request);

    /**
     * 管理员查询某个小程序的版本信息
     *
     * @param request 请求体
     * @return 小程序版本信息
     * @since 2022-3-23
     */
    ZekunResult<MiniAppResponse<VersionInfo>> queryAppVersions(QueryAppDetailWithPaginationRequest request);

    /**
     * 管理员查询某个小程序的成员信息
     *
     * @param request 请求体
     * @return 小程序成员信息
     * @since 2022-3-23
     */
    ZekunResult<MiniAppResponse<AppMemberExtendInfo>> queryAppMembers(QueryAppDetailWithPaginationRequest request);

    /**
     * 管理员禁用或解禁或废弃应用
     *
     * @param request 请求体
     * @param status 状态
     * @return 成功或失败
     * @since 2022-4-1
     */
    ZekunResult updateAppStatus(QueryAppDetailRequest request, AppStatus status);
}
