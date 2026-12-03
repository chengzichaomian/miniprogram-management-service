/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.hostapp.HostAppAssociationInfo;
import com.zekun.server.bean.hostapp.HostAppBean;
import com.zekun.server.bean.hostapp.HostAppInfo;
import com.zekun.server.bean.hostapp.HostAppBundleInfo;
import com.zekun.server.bean.hostapp.HostAppWithMappId;
import com.zekun.server.bean.hostapp.HostAppWithPlatform;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 宿主管理Mapper
 *
 * @since 2023-06-08
 */
@Mapper
public interface HostAppMapper {
    /**
     * 新增宿主应用记录
     *
     * @param hostAppBean 宿主应用信息
     */
    void insertHostApp(@Param("hostApp") HostAppBean hostAppBean);

    /**
     * 根据宿主Id和租户Id查找对应的小程序数量
     *
     * @param hostAppId 宿主应用编号
     * @param tenantId 租户id
     * @return 查询到的小程序数量 host app count
     */
    int getHostAppCount(@Param("hostAppId") String hostAppId, @Param("tenantId") String tenantId);

    /**
     * 根据宿主app的ID列表查询宿主app列表
     *
     * @param hostAppIds the host app id
     * @param tenantId 租户Id
     * @return the host app bean
     */
    List<HostAppBean> findById(@Param("hostAppIds") List<String> hostAppIds, @Param("tenantId") String tenantId);

    /**
     * 更新宿主app
     *
     * @param hostApp the host app
     */
    void updateHostApp(@Param("hostApp") HostAppBean hostApp);

    /**
     * 根据宿主app名字查询宿主信息
     *
     * @param hostAppName the host app name
     * @return the host app bean
     */
    HostAppBean findByName(@Param("hostAppName") String hostAppName);

    /**
     * 根据宿主app名和租户ID及站点ID查询宿主app列表
     *
     * @param hostAppName the host app name
     * @param tenantId the tenant id
     * @param siteId the site id
     * @return the list
     */
    List<HostAppInfo> findByNameAndTenantId(@Param("hostAppName") String hostAppName,
            @Param("tenantId") String tenantId, @Param("siteId") String siteId);

    /**
     * 为创建或更新bundle信息查询buncle记录条数
     *
     * @param bundleId bundleId
     * @param platform platform
     * @param hostAppId hostAppId
     * @return 该bundleId的记录信息条数
     */
    int queryBundleCount(@Param("bundleId") String bundleId, @Param("platform") String platform,
            @Param("hostAppId") String hostAppId);

    /**
     * 根据宿主的hostAppId和platform查询bundle信息
     *
     * @param hostAppId hostAppId
     * @param platform platform
     * @return 该hostApp的bundle信息
     */
    List<HostAppBundleInfo> queryBundleByHostAppIdPlatform(@Param("hostAppId") String hostAppId,
            @Param("platform") String platform);

    /**
     * 根据id和hostAppId查询Bundle记录
     *
     * @param id id
     * @param hostAppId hostAppId
     * @return 该bundle的记录信息
     */
    HostAppBundleInfo queryAppBundleByIdAndHostAppId(@Param("id") String id, @Param("hostAppId") String hostAppId);

    /**
     * 新增宿主应用的bundle记录
     *
     * @param bundleInfo bundleInfo
     */
    void insetHostAppBundle(@Param("bundleInfo") HostAppBundleInfo bundleInfo);

    /**
     * 更新宿主应用的bundle记录
     *
     * @param bundleInfo bundleInfo
     */
    void updateHostAppBundle(@Param("bundleInfo") HostAppBundleInfo bundleInfo);

    /**
     * 通过三方ID查询所属的宿主APP ID
     *
     * @param thirdPartyId 三方ID
     * @return host app with platform
     */
    HostAppWithPlatform queryHostAppBundleByThirdPartyId(@Param("thirdPartyId") String thirdPartyId);

    /**
     * 批量新增租户与宿主应用的关联记录
     *
     * @param associationInfoList associationInfoList
     */
    void batchInsetHostAppAssociation(@Param("associationInfoList") List<HostAppAssociationInfo> associationInfoList);

    /**
     * 租户解除与宿主应用的关联关系
     *
     * @param hostAppIdList hostAppIdList
     * @param tenantId 租户ID
     */
    void deleteHostAppAssociation(@Param("hostAppIdList") List<String> hostAppIdList,
            @Param("tenantId") String tenantId);

    /**
     * 查询当前租户所绑定的所有宿主应用
     *
     * @param hostAppName 宿主APP名称
     * @param tenantId 租户ID
     * @return 当前租户下所绑定的所有宿主应用
     */
    List<HostAppInfo> queryAssociatedHosts(@Param("hostAppName") String hostAppName,
            @Param("tenantId") String tenantId);

    /**
     * 查询当前站点的所有宿主应用
     *
     * @param hostAppIds 宿主应用Id列表
     * @param siteId 站点Id
     * @return 当前站点的所有宿主应用
     */
    List<HostAppBean> queryHostAppBySiteId(@Param("hostAppIds") List<String> hostAppIds,
            @Param("siteId") String siteId);

    /**
     * 根据站点查询站点的租户信息
     *
     * @param siteId 站点Id
     * @return 站点的租户信息
     */
    String querySiteInfo(@Param("siteId") String siteId);

    /**
     * 根据租户Id和站点Id联合过滤宿主应用列表
     *
     * @param siteId 站点Id
     * @param tenantId 租户Id
     * @return 宿主应用列表
     */
    List<HostAppBean> queryHostAppListBySiteId(@Param("siteId") String siteId, @Param("tenantId") String tenantId);

    /**
     * 删除宿主应用
     *
     * @param hostAppId 宿主应用Id
     */
    void deleteHostApp(@Param("hostAppId") String hostAppId);

    /**
     * 查询测试类型的宿主应用数量
     *
     * @param hostAppIdList 宿主应用Id列表
     * @return int 数量
     */
    int countTestHostApp(@Param("hostAppIdList") List<String> hostAppIdList);

    /**
     * 根据宿主应用和小程序id查找与之关联的测试版本小程序
     *
     * @param hostAppId 宿主应用id
     * @param mappIds 小程序Id列表
     * @return List<String> 测试版本id列表
     */
    List<String> queryTestVersionByHost(@Param("hostAppId") String hostAppId, @Param("mappIds") List<String> mappIds);

    /**
     * 根据宿主应用和小程序id查找与之关联的体验版本小程序
     *
     * @param hostAppId 宿主应用id
     * @param mappIds 小程序Id列表
     * @return List<String> 体验版本id列表
     */
    List<String> queryTrialVersionByHost(@Param("hostAppId") String hostAppId, @Param("mappIds") List<String> mappIds);

    /**
     * Query by host app id and tenant id list.
     *
     * @param hostAppId the host app id
     * @param tenantId the tenant id
     * @return the list
     */
    List<HostAppWithMappId> queryByHostAppIdAndTenantId(@Param("hostAppId") String hostAppId,
        @Param("tenantId") String tenantId);

    /**
     * Delete host bundle.
     *
     * @param hostAppId the host app id
     */
    void deleteHostBundle(@Param("hostAppId") String hostAppId);

    /**
     * Delete mini app host.
     *
     * @param hostAppId the host app id
     */
    void deleteMiniAppHost(@Param("hostAppId") String hostAppId);
}
