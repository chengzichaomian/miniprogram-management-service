/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.versionmanagement;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.bean.versionmanagement.VersionRequest;
import com.zekun.server.bean.versionmanagement.VersionResponse;

import java.util.List;

/**
 * 版本管理Service
 *
 * @since 2022-3-10
 */
public interface VersionManagementService {
    /**
     * 创建版本
     *
     * @param appVersion 版本信息
     * @return 版本实例
     */
    VersionInfo createVersion(VersionInfo appVersion);

    /**
     * 开发者查询版本信息
     *
     * @param versionRequest 版本请求体
     * @param members List
     * @return 版本信息
     * @since 2022-3-10
     */
    VersionResponse queryVersions(VersionRequest versionRequest, List<String> members);

    /**
     * 根据小程序Id查询小程序成员
     *
     * @param mappId 小程序Id
     * @return 小程序相关成员
     * @since 2022-3-10
     */
    List<String> getMembersByMappId(String mappId);

    /**
     * getPackageQuantity
     *
     * @param appId appId
     * @return int
     */
    int getPkgVersionCount(String appId);

    /**
     * 获取版本信息
     *
     * @param appId app ID
     * @param version 版本号
     * @return version info
     */
    VersionInfo getMappVersion(String appId, String version);

    /**
     * 检查请求合法性
     *
     * @param mappId 小程序Id
     * @param version 版本号
     * @return ZekunResult
     */
    ZekunResult checkUploadMiniAppPkgReq(String mappId, String version);

    /**
     * 开发者或者小程序owner校验
     *
     * @param mappId 小程序Id
     */
    void checkDevOrOwner(String mappId);

    /**
     * 保存之前校验小程序
     *
     * @param mappId 小程序Id
     * @param versionId 版本id
     */
    void checkMappAndVersion(String mappId, String versionId);

    /**
     * 校验小程序, 不校验小程序和版本状态
     *
     * @param mappId 小程序Id
     * @param versionId 版本id
     */
    void checkMappAndVersionExcludeStatus(String mappId, String versionId);

    /**
     * 校验小程序
     *
     * @param mappId 小程序Id
     * @param mappVersionId 版本id
     * @return versionInfo
     */
    VersionInfo checkMappVersionId(String mappId, String mappVersionId);

    /**
     * check version status develop、trial or test
     *
     * @param mappId the mapp id
     * @param versionId the version id
     */
    void checkVersionStatus(String mappId, String versionId);
}
