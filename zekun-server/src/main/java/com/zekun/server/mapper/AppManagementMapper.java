/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.AppMemberExtendInfo;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.appmanage.AppManageRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 应用管理 Mapper
 *
 * @since 2022-3-3
 */
@Mapper
public interface AppManagementMapper {
    /**
     * 查询小程序列表
     *
     * @param appListRequest 请求体
     * @param statusList 状态列表
     * @param mappIdList 当前租户宿主APP下所有的小程序ID
     * @param tenantId 租户ID
     * @return 小程序信息
     */
    List<MiniAppInfo> queryAppList(@Param("request") AppManageRequest appListRequest,
            @Param("list") List<String> statusList, @Param("mappIdList") List<String> mappIdList,
            @Param("tenantId") String tenantId);

    /**
     * 查询小程序版本
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     * @return 小程序版本信息
     */
    List<VersionInfo> queryAppVersions(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 查询小程序成员
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     * @return 小程序成员信息
     */
    List<AppMemberExtendInfo> queryAppMembers(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 查询当前租户下某一站点下所有的宿主APP绑定的所有小程序ID
     *
     * @param siteId 站点Id
     * @param tenantId 租户Id
     * @return 当前站点下所有的宿主APP绑定的所有小程序ID
     */
    List<String> queryMappIdsOnAllHostApps(@Param("tenantId") String tenantId, @Param("siteId") String siteId);

    /**
     * 查询当前小程序下的审批、体验和测试版本数
     *
     * @param mappId the mapp id
     * @return 版本数
     */
    int getCountByVersionStatus(@Param("mappId") String mappId);
}
