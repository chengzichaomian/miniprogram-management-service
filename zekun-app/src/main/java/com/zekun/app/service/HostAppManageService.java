/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service;

import javax.servlet.http.HttpServletRequest;

import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.hostapp.HostAppInfo;
import com.zekun.app.bean.hostapp.QueryHostAppRequest;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

/**
 * 宿主应用管理Service
 *
 * @since 2023-06-09
 */

public interface HostAppManageService {
    /**
     * 注册宿主应用
     *
     * @param request 请求
     * @return 创建信息
     * @throws ZekunException 异常
     */
    ZekunResult registerHostApp(HttpServletRequest request) throws ZekunException;

    /**
     * 更新宿主应用
     *
     * @param request 请求
     * @return 更新信息
     * @throws ZekunException 异常
     */
    ZekunResult updateHostApp(HttpServletRequest request) throws ZekunException;

    /**
     * 按名称查询本租间下宿主应用的基本信息
     *
     * @param request 请求
     * @return 宿主应用详细信息
     * @throws ZekunException 异常
     */
    ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppByName(QueryHostAppRequest request) throws ZekunException;

    /**
     * 查询所有宿主应用的信息
     *
     * @param request 请求
     * @return 宿主应用详细信息
     * @throws ZekunException 异常
     */
    ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppList(QueryHostAppRequest request) throws ZekunException;
}
