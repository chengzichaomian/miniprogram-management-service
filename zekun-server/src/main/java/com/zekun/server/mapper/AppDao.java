/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.MappHostRelationInfo;
import com.zekun.server.bean.MiniAppBean;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.appcenter.ChangeSuspendStatusRequest;
import com.zekun.server.bean.appcenter.UpdateAppBean;
import com.zekun.server.bean.AppMemberInfo;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * AppDao
 *
 * @ClassName : AppDao
 * @Description :
 * @author Zekun
 * @Version : V1.0
 * @since 2022/3/1 20:28
 */
@Component
public interface AppDao {
    /**
     * 新增app记录
     *
     * @param miniAppInfo app信息
     */
    void insertApp(@Param("appInfo") MiniAppBean miniAppInfo);

    /**
     * 新增小程序成员记录
     *
     * @param appMemberInfo 小程序成员信息
     */
    void insertAppMember(@Param("appMemberInfo") AppMemberInfo appMemberInfo);

    /**
     * 新增小程序与宿主APP的关联记录
     *
     * @param appHostInfo 小程序与宿主APP的关联信息
     */
    void insertAppHost(@Param("appHostInfo") List<MappHostRelationInfo> appHostInfo);

    /**
     * 查找与小程序有关联关系的宿主应用Id列表
     *
     * @param mappId 小程序id
     * @return 宿主应用Id列表
     */
    List<String> queryHostAppIdsByMappId(@Param("mappId") String mappId);

    /**
     * 更新小程序与宿主APP的关联记录，补充测试版本号
     *
     * @param mappId 小程序Id
     * @param testVersionId 测试版本id
     * @param appHostIds 关联关系id列表
     */
    void updateAppHostWithTestVersion(@Param("mappId") String mappId, @Param("testVersionId") String testVersionId,
            @Param("appHostIds") List<String> appHostIds);

    /**
     * 更新小程序与宿主APP的关联记录，补充体验版本号
     *
     * @param mappId 小程序Id
     * @param trialVersionId 体验版本id
     * @param appHostIds 关联关系id列表
     */
    void updateAppHostWithTrialVersion(@Param("mappId") String mappId, @Param("trialVersionId") String trialVersionId,
            @Param("appHostIds") List<String> appHostIds);

    /**
     * 删除测试版本与宿主id的关联关系
     *
     * @param testVersionId 测试版本id
     */
    void deleteTestVersionOnAppHost(@Param("testVersionId") String testVersionId);

    /**
     * 删除体验版本与宿主id的关联关系
     *
     * @param trialVersionId 测试版本id
     */
    void deleteTrialVersionOnAppHost(@Param("trialVersionId") String trialVersionId);

    /**
     * 批量新增小程序成员记录
     *
     * @param appMemberInfoList 小程序成员信息列表
     */
    void batchInsertAppMember(@Param("appMemberInfoList") List<AppMemberInfo> appMemberInfoList);

    /**
     * 检查名称
     *
     * @param mappName 小程序名
     * @param hostAppIds 宿主APP标识
     * @return List<String>  mappId List
     */
    List<MiniAppInfo> findByName(@Param("mappName") String mappName, @Param("hostAppIds") List<String> hostAppIds);

    /**
     * 检查app记录数
     *
     * @param accountId 账号id
     * @param tenantId 租户id
     * @return Integer app记录数
     */
    int getAllAppCount(@Param("accountId") String accountId, @Param("tenantId") String tenantId);

    /**
     * 根据应用Id和用户Id查找对应的小程序数量
     *
     * @param mappId 小程序应用Id
     * @param accountId 用户Id
     * @param tenantId 租户id
     * @return 查询到的小程序数量
     */
    int getAppCount(@Param("mappId") String mappId, @Param("accountId") String accountId,
            @Param("tenantId") String tenantId);

    /**
     * 根据应用Id和账户Id查找对应的小程序成员数量
     *
     * @param mappId 小程序应用Id
     * @param accountId 用户Id
     * @param tenantId 租户id
     * @return 查询到的小程序数量
     */
    int getMemberCount(@Param("mappId") String mappId, @Param("accountId") String accountId,
            @Param("tenantId") String tenantId);

    /**
     * 查询某个小程序的详情
     *
     * @param mappId 小程序应用Id
     * @param tenantId 租户id
     * @return 小程序详情
     */
    MiniAppInfo queryAppDetail(@Param("mappId") String mappId, @Param("tenantId") String tenantId);

    /**
     * 查询某个小程序的详情
     *
     * @param mappId 小程序应用Id
     * @return 小程序详情
     */
    MiniAppInfo queryAppDetailByMappId(@Param("mappId") String mappId);

    /**
     * 批量查询小程序的详情
     *
     * @param mappIdList 小程序Id列表
     * @param tenantId 租户id
     * @return 小程序详情
     */
    List<MiniAppInfo> queryAppDetailByMappIds(@Param("mappIdList") List<String> mappIdList,
            @Param("tenantId") String tenantId);

    /**
     * 更新小程序应用信息
     *
     * @param updateParams 更新的依赖信息
     * @param modifyTime modifyTime
     */
    void updateAppData(@Param("updateParams") UpdateAppBean updateParams, @Param("modifyTime") Instant modifyTime);

    /**
     * 更新小程序状态信息
     *
     * @param mappId 小程序应用Id
     * @param modifyTime 修改时间
     * @param tenantId 租户Id
     * @param releaseStatus 发布状态
     */
    void updateMiniappReleaseStatus(@Param("mappId") String mappId, @Param("modifyTime") Instant modifyTime,
            @Param("tenantId") String tenantId, @Param("releaseStatus") Integer releaseStatus);

    /**
     * 更新应用状态
     *
     * @param mappId 小程序Id
     * @param modifyTime 修改时间
     * @param tenantId 租户Id
     * @param status 状态
     * @since 2022-4-1
     */
    void updateMiniappStatus(@Param("mappId") String mappId, @Param("modifyTime") Instant modifyTime,
            @Param("tenantId") String tenantId, @Param("status") String status);

    /**
     * 开发者暂停小程序服务
     *
     * @param params 参数
     * @param suspendServiceDate 暂停服务时间
     * @since 2022-3-28
     */
    void changeSuspendStatus(@Param("params") ChangeSuspendStatusRequest params,
            @Param("suspendServiceDate") Instant suspendServiceDate);

    /**
     * 更新小程序平均分
     *
     * @param mappId 小程序Id
     * @param averageRatings 平均分
     * @since 2022-3-28
     */
    void updateAverageRatings(@Param("mappId") String mappId, @Param("averageRatings") Double averageRatings);

    /**
     * 通过小程序Id查询绑定的宿主APP Id
     *
     * @param mappId 小程序Id
     * @return String  hostAppId
     */
    List<String> findHostAppIdByMappId(@Param("mappId") String mappId);

    /**
     * 查询小程序绑定的宿主APP所属的租户
     *
     * @param mappId 小程序Id
     * @return String tenantId
     */
    String findHostAppTenantIdByMappId(@Param("mappId") String mappId);

    /**
     * 删除小程序关联的宿主信息
     *
     * @param mappId 小程序Id
     */
    void deleteMiniAppHostByMappId(@Param("mappId") String mappId);

    /**
     * 查询测试版小程序关联的宿主信息
     *
     * @param testVersionId 测试小程序版本号
     * @return 宿主应用Id集合
     */
    List<String> queryHostAppIdByTestVersionId(@Param("testVersionId") String testVersionId);

    /**
     * 查询测试版小程序关联的宿主信息
     *
     * @param trialVersionId 测试小程序版本号
     * @return 宿主应用Id集合
     */
    List<String> queryHostAppIdByTrialVersionId(@Param("trialVersionId") String trialVersionId);
}
