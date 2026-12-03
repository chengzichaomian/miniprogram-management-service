/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service;

import com.zekun.app.bean.appcenter.*;
import com.zekun.app.bean.MiniAppInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.versionmanagement.DeleteDevelopVersionRequest;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

import javax.servlet.http.HttpServletRequest;

/**
 * 应用中心相关业务
 *
 * @since 2022-9-1
 */

public interface AppCenterService {
    /**
     * 账号下所有小程序信息
     *
     * @param appListRequest 请求参数
     * @return 账号下所有小程序信息
     * @throws ZekunException 异常
     */
    ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(AppListRequest appListRequest) throws ZekunException;

    /**
     * 创建小程序
     *
     * @param request 请求
     * @return 账号下所有小程序信息
     * @throws ZekunException 异常
     */
    ZekunResult createMiniApp(HttpServletRequest request) throws ZekunException;

    /**
     * 查询某个小程序的详情
     *
     * @param queryAppDetailRequest 请求体
     * @return 小程序详情
     * @throws ZekunException 异常
     */
    ZekunResult queryAppDetail(QueryAppDetailRequest queryAppDetailRequest) throws ZekunException;

    /**
     * 更新指定的小程序信息
     *
     * @param updateAppRequest 请求参数
     * @return 更新处理结果
     * @throws ZekunException 异常
     */
    ZekunResult updateApp(HttpServletRequest updateAppRequest) throws ZekunException;

    /**
     * 基于宿主列表查询上线或曾上线的小程序列表
     *
     * @param request 请求参数
     * @return 查询结果
     * @throws ZekunException 异常
     */
    ZekunResult queryOnlinedAppList(OnlinedAppListRequest request) throws ZekunException;

    /**
     * 开发者删除小程序发布版本
     *
     * @param request 请求体
     * @return 删除结果
     * @throws ZekunException 异常
     * @since 2022-3-22
     */
    ZekunResult deleteDevelopVersion(DeleteDevelopVersionRequest request) throws ZekunException;

    /**
     * 根据小程序Id删除小程序
     *
     * @param request 请求体
     * @return 删除成功或失败
     * @throws ZekunException 异常
     * @since 2022-3-26
     */
    ZekunResult deleteAppById(QueryAppDetailRequest request) throws ZekunException;

    /**
     * 开发者暂停小程序服务
     *
     * @param request 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2022-3-28
     */
    ZekunResult changeSuspendStatus(ChangeSuspendStatusRequest request) throws ZekunException;

    /**
     * 查询某小程序白名单列表
     *
     * @param whiteListRequest MappIdInfo
     * @return 白名单列表
     * @throws ZekunException 异常
     */
    ZekunResult<String> getAppWhiteList(MappIdInfo whiteListRequest) throws ZekunException;

    /**
     * 新增某小程序白名单列表
     *
     * @param whiteListRequest WhiteListInfo
     * @return 白名单列表
     * @throws ZekunException 异常
     */
    ZekunResult<String> insertAppWhiteList(WhiteListInfo whiteListRequest) throws ZekunException;

    /**
     * 更新某小程序白名单列表
     *
     * @param whiteListRequest WhiteListInfo
     * @return 白名单列表
     * @throws ZekunException 异常
     */
    ZekunResult<String> updateAppWhiteList(WhiteListInfo whiteListRequest) throws ZekunException;
}
