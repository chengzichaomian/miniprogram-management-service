/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.AppListRequest;
import com.zekun.server.bean.appcenter.ChangeSuspendStatusRequest;
import com.zekun.server.bean.appcenter.OnlinedAppListRequest;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.hostapp.HostAppBean;
import com.zekun.server.bean.hostapp.UpdateHostAppRequest;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

/**
 * 应用中心Service
 *
 * @since 2022-3-3
 */
public interface AppCenterService {
    /**
     * 开发者创建应用
     *
     * @param request HttpServletRequest
     * @return ZekunResult
     * @since 2022-3-4
     */
    ZekunResult createMiniApp(HttpServletRequest request);

    /**
     * 删除文件
     *
     * @param objectKeys 文件对象
     */
    void deleteStorageFiles(List<String> objectKeys);

    /**
     * 应用中心开发者查询所有小程序
     *
     * @param appListRequest 请求体
     * @return 小程序分页信息
     * @since 2022-3-3
     */
    MiniAppResponse<MiniAppInfo> queryAppList(AppListRequest appListRequest);

    /**
     * 查询自研或第三方小程序
     *
     * @param isSelf 是否为自研
     * @return 自研或第三方小程序列表
     * @since 2023-8-14
     */
    List<MiniAppInfo> querySelfOrThirdAppList(boolean isSelf);

    /**
     * 查询某个小程序的详情
     *
     * @param queryAppDetailRequest 请求体
     * @return 小程序详情
     * @since 2022-03-12
     */
    ZekunResult<MiniAppInfo> queryAppDetail(QueryAppDetailRequest queryAppDetailRequest);

    /**
     * 更新指定的小程序信息
     *
     * @param httpServletRequest 请求参数
     * @return 更新处理结果
     * @since 2022-11-12
     */
    ZekunResult updateApp(HttpServletRequest httpServletRequest);

    /**
     * 开发者删除小程序数据
     *
     * @param request 请求体
     * @return 删除成功或失败
     * @since 2022-3-26
     */
    ZekunResult deleteApp(QueryAppDetailRequest request);

    /**
     * 开发者暂停/恢复小程序服务
     *
     * @param request 请求体
     * @return 处理结果
     * @since 2022-3-28
     */
    ZekunResult changeSuspendStatus(ChangeSuspendStatusRequest request);

    /**
     * 删除小程序
     *
     * @param tenantId 租户Id
     * @param mappIds 待删除的app Ids
     * @param forceDelete 是否强制删除
     * @return 删除结果
     */
    ZekunResult deleteApp(String tenantId, List<String> mappIds, int forceDelete);

    /**
     * 获取小程序列表，拼接图片资源 url
     *
     * @param mappIds 小程序id列表
     * @param appListRequest 请求
     * @return 小程序列表
     */
    List<MiniAppInfo> queryAppListWithGettingUrl(List<String> mappIds, AppListRequest appListRequest);

    /**
     * 获取小程序列表，拼接图片资源 url
     *
     * @param mappIds 小程序id列表
     * @return 小程序列表
     */
    List<MiniAppInfo> queryAppListByMappIdList(List<String> mappIds);

    /**
     * 获取小程序列表，拼接图片资源 url，不带宿主信息
     *
     * @param mappIds 小程序id列表
     * @return 小程序列表
     */
    List<MiniAppInfo> getMiniAppInfos(List<String> mappIds);

    /**
     * 查询小程序的白名单列表
     *
     * @param appId 小程序id
     * @return 白名单列表
     */
    String queryAppWhiteList(String appId);

    /**
     * 新增小程序的白名单列表
     *
     * @param appId 小程序id
     * @param whiteList 小程序白名单列表
     */
    void insertAppWhiteList(String appId, String whiteList);

    /**
     * 更新小程序的白名单列表
     *
     * @param appId 小程序id
     * @param whiteList 小程序白名单列表
     */
    void updateAppWhiteList(String appId, String whiteList);

    /**
     * 查看站点是否包含该小程序
     *
     * @param mappId 小程序id
     * @throws ZekunRuntimeException 异常
     */
    void checkMappUnderSite(String mappId);

    /**
     * 查看站点是否包含宿主应用
     *
     * @param hostAppIds 宿主应用id列表
     * @return 宿主应用信息
     * @throws ZekunRuntimeException 异常
     */
    List<HostAppBean> checkHostUnderSite(List<String> hostAppIds);

    /**
     * 小程序信息添加宿主信息
     *
     * @param appInfoList 小程序列表
     */
    void addHostAppInfoForMiniApps(List<? extends MiniAppInfo> appInfoList);

    /**
     * 根据站点Id查询小程序Id列表
     *
     * @param siteId 站点Id
     * @return 小程序信息列表
     */
    List<MiniAppInfo> queryMappIdsBySite(String siteId);

    /**
     * 基于宿主列表查询上线或者曾上线的小程序列表
     *
     * @param request 请求体
     * @return 处理结果
     */
    List<MiniAppInfo> queryOnlinedAppList(OnlinedAppListRequest request);

    /**
     * 校验小程序状态是否为active
     *
     * @param mappId 小程序Id
     */
    void checkMiniAppStatus(String mappId);

    /**
     * 校验宿主状态是否为active
     *
     * @param mappId 小程序Id
     */
    void checkHostAppStatus(String mappId);

    /**
     * 检查宿主状态是否为active
     *
     * @param hostAppBeans 宿主信息
     */
    void checkHostAppStatus(List<HostAppBean> hostAppBeans);

    /**
     * 检查宿主类型是否都是商用类型
     *
     * @param hostAppIds 宿主Id列表
     */
    void checkHostAppType(List<String> hostAppIds);

    /**
     * 更新小程序关联的宿主信息
     *
     * @param request 请求体
     * @return 更新小程序关联的宿主信息成功或失败
     */
    ZekunResult updateHostAppofMiniApp(UpdateHostAppRequest request);

    /**
     * 根据小程序Id查询小程序名称
     *
     * @param mappId 小程序Id
     * @return String
     */
    String queryMappNameById(String mappId);
}
