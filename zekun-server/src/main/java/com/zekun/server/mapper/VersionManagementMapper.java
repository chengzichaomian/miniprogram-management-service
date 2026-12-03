/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.AuditApplicationInfo;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.versionmanagement.AuditResource;
import com.zekun.server.bean.versionmanagement.AuditVersion;
import com.zekun.server.bean.versionmanagement.InsertHisVersionParam;
import com.zekun.server.bean.versionmanagement.OnlineVersion;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.bean.versionmanagement.VersionOperateParam;
import com.zekun.server.enums.VersionStatus;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

/**
 * 版本管理Mapper
 *
 * @since 2022-3-10
 */
@Mapper
public interface VersionManagementMapper {
    /**
     * 根据小程序Id和租户Id查询小程序成员信息
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     * @return 小程序成员
     * @since 2022-3-10
     */
    List<String> queryMembersByTenantIdAndMappId(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 根据小程序Id和版本请求查询小程序版本信息
     *
     * @param tenantId 租户Id
     * @param mappId 小程序Id
     * @return 小程序版本信息
     * @since 2022-3-10
     */
    List<VersionInfo> queryVersions(@Param("tenantId") String tenantId, @Param("mappId") String mappId);

    /**
     * 根据小程序Id和版本请求查询小程序版本信息
     *
     * @param tenantId 租户Id
     * @param mappIds 小程序Id合集
     * @return 小程序版本信息
     * @since 2022-3-10
     */
    List<VersionInfo> queryVersionsBatch(@Param("tenantId") String tenantId, @Param("mappIds") List<String> mappIds);

    /**
     * 根据小程序Id和版本请求查询小程序版本信息
     *
     * @param tenantId 租户Id
     * @param mappId 小程序Id
     * @param version 版本号
     * @return 小程序版本信息
     */
    VersionInfo queryVersion(@Param("tenantId") String tenantId, @Param("mappId") String mappId,
            @Param("version") String version);

    /**
     * 插入小程序版本信息
     *
     * @param versionInfo 版本信息bean
     */
    void insertVersion(@Param("versionInfo") VersionInfo versionInfo);

    /**
     * 根据审核版本Ids查询审核结果等信息
     *
     * @param versionIds 审核版本Ids
     * @return 审核信息
     * @since 2022-3-10
     */
    List<AuditVersion> queryAuditInfo(@Param("versionIds") List<String> versionIds);

    /**
     * 根据mappIds查询线上版本
     *
     * @param mappIds 小程序id集合
     * @return 线上版本信息
     * @since 2022-3-10
     */
    List<OnlineVersion> queryOnlineVersions(@Param("mappIds") List<String> mappIds);

    /**
     * 根据mappIds查询线上版本
     *
     * @param mappIds 小程序id集合
     * @return 测试版本信息
     * @since 2023-10-17
     */
    List<VersionInfo> queryReleaseVersions(@Param("mappIds") List<String> mappIds);

    /**
     * 根据mappId查询线上版本
     *
     * @param mappId 小程序id
     * @return 线上版本信息
     * @since 2023-8-14
     */
    OnlineVersion queryOnlineVersionByMappId(@Param("mappId") String mappId);

    /**
     * 根据mappIds查询线上版本
     *
     * @param mappIds 小程序id列表
     * @return 线上版本信息
     * @since 2023-8-14
     */
    List<OnlineVersion> queryOnlineVersionByMappIdList(@Param("mappIds") List<String> mappIds);

    /**
     * 根据版本Id查询版本信息
     *
     * @param versionId 版本Id
     * @return 版本信息
     * @since 2022-3-15
     */
    VersionInfo queryVersionByVersionId(@Param("versionId") String versionId);

    /**
     * 根据版本Id列表查询版本信息
     *
     * @param versionIdList 版本Id
     * @return 版本信息
     * @since 2023-10-18
     */
    List<VersionInfo> queryVersionByVersionIdList(@Param("versionIdList") List<String> versionIdList);

    /**
     * 根据小程序Id获取小程序审核版本信息
     *
     * @param mappId 小程序Id
     * @return 小程序审核版本信息
     * @since 2022-3-15
     */
    VersionInfo queryAuditVersionByMappId(@Param("mappId") String mappId);

    /**
     * 新增审核版本信息
     *
     * @param auditApplicationInfo 审核版本信息
     * @since 2022-3-15
     */
    void insertAuditApplication(@Param("auditApplicationInfo") AuditApplicationInfo auditApplicationInfo);

    /**
     * 新增审核资料
     *
     * @param auditResourceList 审核材料
     * @since 2022-3-29
     */
    void insertAuditResource(@Param("auditResourceList") List<AuditResource> auditResourceList);

    /**
     * 更新版本表
     *
     * @param versionInfo 版本信息
     * @since 2022-3-15
     */
    void updateVersion(@Param("versionInfo") VersionInfo versionInfo);

    /**
     * 删除审核申请记录
     *
     * @param mappApplicationId 申请Id
     * @since 2022-3-30
     */
    void deleteAuditApplicationByAppId(@Param("mappApplicationId") String mappApplicationId);

    /**
     * 删除审核申请记录列表
     *
     * @param mappApplicationIds 申请Id
     * @since 2022-3-30
     */
    void deleteAuditApplicationByAppIds(@Param("mappApplicationIds") List<String> mappApplicationIds);

    /**
     * 删除审核资源
     *
     * @param mappApplicationId 申请Id
     * @since 2022-3-30
     */
    void deleteAuditResource(@Param("mappApplicationId") String mappApplicationId);

    /**
     * 查询当前小程序下的版本数
     *
     * @param mappId mapp ID
     * @param tenantId 租户ID
     * @return 版本数
     */
    int getPkgVersionCount(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 根据versionId更新发布信息
     *
     * @param versionOperateParam 版本操作参数
     * @param lastVersionId 上个版本id
     * @since 2022-3-17
     */
    void releaseVersionById(@Param("versionOperateParam") VersionOperateParam versionOperateParam,
            @Param("lastVersionId") String lastVersionId);

    /**
     * 已有release版本下架
     *
     * @param versionOperateParam 版本操作参数
     * @since 2022-3-17
     */
    void offReleasedVersion(@Param("versionOperateParam") VersionOperateParam versionOperateParam);

    /**
     * 已有release版本下架
     *
     * @param mappId 小程序id
     * @param tenantId 租户id
     * @param releaseStatus 发布状态
     * @return String
     * @since 2022-3-17
     */
    String getLastVersionId(@Param("mappId") String mappId, @Param("tenantId") String tenantId,
            @Param("releaseStatus") VersionStatus releaseStatus);

    /**
     * 退回开发版本
     *
     * @param mappVersionId 版本id
     * @param returnTime 返回时间
     * @param accountId 帐户id
     * @param versionStatus 版本状态
     * @since 2022-3-22
     */
    void rollbackVesionById(@Param("mappVersionId") String mappVersionId, @Param("returnTime") Instant returnTime,
            @Param("accountId") String accountId, @Param("versionStatus") VersionStatus versionStatus);

    /**
     * 回滚至上一发布版本
     *
     * @param versionOperateParam VersionOperateParam
     * @since 2022-3-26
     */
    void backToPreVersionById(@Param("versionOperateParam") VersionOperateParam versionOperateParam);

    /**
     * 根据版本Id、账号Id、租户Id查询对应的开发版本类型
     *
     * @param accountId 账号ID
     * @param tenantId 租户ID
     * @param mappVersionId 版本ID
     * @return 开发版本数
     */
    VersionInfo queryDevelopVersionCount(@Param("accountId") String accountId, @Param("tenantId") String tenantId,
            @Param("mappVersionId") String mappVersionId);

    /**
     * 根据版本Id删除对应的开发版本信息
     *
     * @param mappVersionId 版本ID
     */
    void deleteDevelopVersionInfo(@Param("mappVersionId") String mappVersionId);

    /**
     * 根据版本Id删除对应的版本包信息
     *
     * @param mappVersionId 版本ID
     */
    void deletePackageInfo(@Param("mappVersionId") String mappVersionId);

    /**
     * 插入his版本信息
     *
     * @param insertHisVersionParam 插入历史版本参数
     * @since 2022-3-23
     */
    void insertHisVersion(@Param("insertHisVersionParam") InsertHisVersionParam insertHisVersionParam);

    /**
     * 查询待审核信息
     *
     * @param mappVersionId 小程序版本Id
     * @param tenantId 租户Id
     * @return 小程序待审核信息
     */
    AuditApplicationInfo queryAuditApplication(@Param("mappVersionId") String mappVersionId,
            @Param("tenantId") String tenantId);

    /**
     * 查询待审核信息列表
     *
     * @param mappVersionIds 小程序版本Id列表
     * @param tenantId 租户Id
     * @return 小程序待审核信息
     */
    List<AuditApplicationInfo> queryAuditApplicationList(@Param("mappVersionIds") List<String> mappVersionIds,
            @Param("tenantId") String tenantId);

    /**
     * 根据小程序Id和租户Id查询体验版本
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     * @return 体验版本
     * @since 2022-4-6
     */
    VersionInfo queryTrialVersion(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 设置或取消体验版本，更新版本表
     *
     * @param versionInfo 版本信息
     * @since 2022-4-6
     */
    void updateTrialVersion(@Param("versionInfo") VersionInfo versionInfo);

    /**
     * 扫描二维码后根据小程序Id查询体验版本
     *
     * @param mappId 小程序Id
     * @param version 版本
     * @return 体验版本
     * @since 2022-4-8
     */
    List<String> queryTrialVersionById(@Param("mappId") String mappId, @Param("version") String version);

    /**
     * 根据小程序Id和宿主Id查询体验版本Id
     *
     * @param mappId 小程序Id
     * @param hostAppId 宿主应用Id
     * @param version 版本
     * @return 体验版本Id
     * @since 2024-2-4
     */
    String queryTrialByMappAndHostApp(@Param("mappId") String mappId, @Param("hostAppId") String hostAppId, @Param("version") String version);

    /**
     * 根据小程序Id和租户Id查询测试版本
     *
     * @param mappId 小程序Id
     * @param tenantId 租户Id
     * @return 测试版本
     * @since 2023-10-16
     */
    VersionInfo queryTestVersion(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 设置或取消测试版本，更新版本表
     *
     * @param versionInfo 版本信息
     * @since 2022-4-6
     */
    void updateTestVersion(@Param("versionInfo") VersionInfo versionInfo);

    /**
     * 根据版本Id列表查询小程序基本信息列表
     *
     * @param mappVersionIds 版本Id列表
     * @return 小程序基本信息列表
     * @since 2022-4-6
     */
    List<MiniAppInfo> queryMappByVersionIds(@Param("mappVersionIds") List<String> mappVersionIds);
}
