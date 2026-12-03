/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.appcenter.AppListRequest;
import com.zekun.server.bean.hostapp.HostAppInfoWithoutBundle;
import com.zekun.server.bean.hostapp.HostAppWithMappId;
import com.zekun.server.bean.hostapp.HostAppWithMappName;
import com.zekun.server.bean.site.SiteInfo;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 应用中心 Mapper
 *
 * @since 2022-3-3
 */
@Mapper
public interface AppCenterMapper {
    /**
     * 查询小程序列表
     *
     * @param mappIds 小程序Id列表
     * @param appListRequest 请求体
     * @return 小程序信息
     */
    List<MiniAppInfo> queryAppList(@Param("mappIds") List<String> mappIds,
            @Param("requestParam") AppListRequest appListRequest);

    /**
     * 根据小程序Id列表查询小程序列表
     *
     * @param mappIds 小程序Id列表
     * @return 小程序信息
     */
    List<MiniAppInfo> queryAppListByMappIds(@Param("mappIds") List<String> mappIds);

    /**
     * 根据租户ID获取该租户下全部小程序ID
     *
     * @param tenantId 租户ID
     * @return mappIds
     */
    List<String> queryAppIdsByTenantId(@Param("tenantId") String tenantId);

    /**
     * 根据accountId和tenantId获取mappIds
     *
     * @param accountId 账号ID
     * @param tenantId 租户ID
     * @return mappIds
     */
    List<String> queryAppIds(@Param("accountId") String accountId, @Param("tenantId") String tenantId);

    /**
     * 根据userId和tenantId获取mappIds
     *
     * @param accountId 账号ID
     * @param tenantId 租户ID
     * @return mappIds
     */
    List<String> queryAppIdsByTenantIdAndOwnerId(@Param("accountId") String accountId,
            @Param("tenantId") String tenantId);

    /**
     * 删除小程序信息
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     */
    void deleteApp(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 批量删除小程序信息
     *
     * @param mappIdList 小程序Id列表
     * @param tenantId 租户Id
     */
    void deleteAppByMappIds(@Param("mappIdList") List<String> mappIdList, @Param("tenantId") String tenantId);

    /**
     * 批量删除小程序成员信息
     *
     * @param mappIdList 小程序Id列表
     * @param tenantId 租户Id
     */
    void deleteAppMembersByMappIds(@Param("mappIdList") List<String> mappIdList, @Param("tenantId") String tenantId);

    /**
     * 删除小程序成员信息
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     */
    void deleteAppMembers(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 删除小程序与宿主APP的关联记录
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     */
    void deleteAppHost(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 批量删除小程序与宿主APP的关联记录
     *
     * @param mappIdList 小程序Id列表
     * @param tenantId 租户Id
     */
    void deleteAppHostByMappIds(@Param("mappIdList") List<String> mappIdList, @Param("tenantId") String tenantId);

    /**
     * 删除小程序成员信息
     *
     * @param accountId 帐户Id
     * @param tenantId 租户Id
     */
    void deleteAsMember(@Param("accountId") String accountId, @Param("tenantId") String tenantId);

    /**
     * 删除小程序包信息
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     */
    void deleteAppPackages(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 删除小程序审核资源
     *
     * @param mappVersionIds 小程序版本Ids
     * @param tenantId 租户Id
     */
    void deleteAuditResource(@Param("mappVersionIds") List<String> mappVersionIds, @Param("tenantId") String tenantId);

    /**
     * 删除小程序历史审核信息
     *
     * @param mappVersionIds 小程序版本Ids
     * @param tenantId 租户Id
     */
    void deleteHisAudit(@Param("mappVersionIds") List<String> mappVersionIds, @Param("tenantId") String tenantId);

    /**
     * 删除小程序版本信息
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     */
    void deleteAppVersions(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 查询小程序的白名单信息
     *
     * @param mappId 小程序id
     * @return 白名单列表
     */
    String queryAppWhiteList(@Param("mappId") String mappId);

    /**
     * 新增小程序的白名单列表
     *
     * @param mappId 小程序id
     * @param whiteList 小程序白名单列表
     */
    void insertAppWhiteList(@Param("mappId") String mappId, @Param("whiteList") String whiteList);

    /**
     * 更新小程序的白名单列表
     *
     * @param mappId 小程序id
     * @param whiteList 小程序白名单列表
     */
    void updateAppWhiteList(@Param("mappId") String mappId, @Param("whiteList") String whiteList);

    /**
     * 通过小程序ID列表查询涉及的所有宿主APP
     *
     * @param mappIdList 小程序ID列表
     * @return 过滤后的小程序ID列表
     */
    List<HostAppInfoWithoutBundle> findHostAppByMappIdList(@Param("mappIdList") List<String> mappIdList);

    /**
     * 通过小程序ID列表和宿主app的租户ID查询宿主APP名
     *
     * @param mappIdList 小程序ID列表
     * @param tenantId 宿主app的租户ID
     * @return 过滤后的小程序ID列表
     */
    List<HostAppWithMappId> queryHostAppByMappIdListAndTenantId(@Param("mappIdList") List<String> mappIdList,
            @Param("tenantId") String tenantId);

    /**
     * 通过三方ID过滤小程序ID
     *
     * @param mappIdList 小程序ID列表
     * @param thirdPartyId 三方ID
     * @return 过滤后的小程序ID列表
     */
    List<String> filterByThirdPartyId(@Param("mappIdList") List<String> mappIdList,
            @Param("thirdPartyId") String thirdPartyId);

    /**
     * 删除指定小程序的白名单
     *
     * @param mappId 小程序id
     */
    void deleteAppWhiteList(@Param("mappId") String mappId);

    /**
     * 根据站点id查询站点信息
     *
     * @param siteId 站点id
     * @return 站点信息
     */
    SiteInfo querySiteInfoBySiteId(@Param("siteId") String siteId);

    /**
     * 根据宿主应用Id列表查询所有小程序
     *
     * @param hostAppIdList 宿主应用Id列表
     * @return MiniAppInfo列表
     */
    List<MiniAppInfo> queryMiniAppListByHostAppList(@Param("hostAppIdList") List<String> hostAppIdList);

    /**
     * 基于宿主列表查询上线或曾上线的小程序
     *
     * @param hostAppIds 宿主应用Id列表
     * @return MiniAppInfo列表
     */
    List<MiniAppInfo> queryMappsByHostAppIdsAndStatus(@Param("hostAppIdList") List<String> hostAppIds);

    /**
     * 通过小程序Id查询绑定的宿主应用Id
     *
     * @param mappId 小程序Id
     * @return list
     */
    List<HostAppWithMappName> findHostAndMappNameByMappId(@Param("mappId") String mappId);

    /**
     * Find host app by host app id host app info without bundle.
     *
     * @param hostAppId the host app id
     * @param tenantId the tenant id
     * @return the host app info without bundle
     */
    HostAppInfoWithoutBundle findHostAppByHostAppId(@Param("hostAppId") String hostAppId,
        @Param("tenantId") String tenantId);

    /**
     * 通过小程序Id查询小程序名称
     *
     * @param mappId 小程序Id
     * @return String
     */
    String findMappNameByMappId(@Param("mappId") String mappId);
}
