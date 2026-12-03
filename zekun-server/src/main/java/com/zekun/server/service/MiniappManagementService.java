/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryLatestVersionRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryReleaseAppsRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.ReleaseAppInfo;
import com.zekun.server.bean.hostapp.miniappmanagement.MiniAppInfoWithoutHost;
import com.zekun.server.bean.hostapp.miniappmanagement.SdkHeaderRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.SubPackageRequest;
import com.zekun.server.bean.versionmanagement.TrialAppRequest;
import com.zekun.server.bean.versionmanagement.VersionAppRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;

/**
 * 宿主 app 对应的小程序管理 Service
 *
 * @since 2022-3-16
 */
public interface MiniappManagementService {
    /**
     * 查询已上线的小程序
     *
     * @param request 线上小程序包请求体
     * @param thirdPartyId 三方ID
     * @return 线上小程序包信息
     * @since 2022-3-16
     */
    MiniAppResponse<ReleaseAppInfo> queryReleaseApps(QueryReleaseAppsRequest request, String thirdPartyId);

    /**
     * 查询小程序最新版本
     *
     * @param request QueryLatestVersionRequest
     * @param sdkHeaderRequest 请求头中的信息
     * @return ZekunResult 小程序最新版本信息
     * @since 2022-3-17
     */
    MiniAppInfoWithoutHost queryLatestVersion(QueryLatestVersionRequest request, SdkHeaderRequest sdkHeaderRequest);

    /**
     * 扫描二维码获取体验版本的小程序
     *
     * @param request 请求体
     * @return 体验版本信息
     * @since 2022-4-8
     */
    ReleaseAppInfo queryTrialApp(TrialAppRequest request);

    /**
     * 查询小程序子包信息
     *
     * @param request 请求体
     * @return 子包信息
     * @since 2022-4-13
     */
    ReleaseAppInfo querySubPkg(SubPackageRequest request);

    /**
     * 查询小程序的白名单列表
     *
     * @param appId 小程序id
     * @return 小程序白名单
     */
    String queryAppWhiteList(String appId);

    /**
     * 拼接小程序包中的URL
     *
     * @param appPackage 小程序包
     * @return 小程序包
     */
    MiniAppPackage assemblyPackageUrl(MiniAppPackage appPackage);

    /**
     * 对于需要操作的体验版小程序，检查是否为非法三方ID
     *
     * @param mappId 小程序ID
     * @param thirdPartyId 三方ID
     * @param version 版本
     */
    void checkThirdPartyIdForTrial(String mappId, String thirdPartyId, String version);

    /**
     * 对于需要操作的小程序，检查是否为非法三方ID
     *
     * @param mappId 小程序ID
     * @param thirdPartyId 三方ID
     */
    void checkThirdPartyIdValid(String mappId, String thirdPartyId);

    /**
     * 校验签名信息，包括小程序版本信息正确，以及有效期
     *
     * @param request 体验版本请求
     */
    void checkTrialSign(TrialAppRequest request);

    /**
     * 获取版本信息
     *
     * @param mappId 小程序id
     * @param thirdPartyId 三方ID
     * @return 小程序白名单
     */
    VersionInfo getVersionInfo(String mappId, String thirdPartyId);

    /**
     * Check version app request.
     *
     * @param request the request
     */
    void checkVersionAppRequest(VersionAppRequest request);

    /**
     * Query app version sdk app info.
     *
     * @param request the request
     * @param sdkHeaderRequest the sdk header request
     * @return the sdk app info
     */
    MiniAppInfoWithoutHost queryAppVersion(VersionAppRequest request, SdkHeaderRequest sdkHeaderRequest);
}
