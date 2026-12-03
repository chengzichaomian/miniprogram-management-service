/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.common.result.ZekunResult;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 上传包服务
 *
 * @author Zekun
 * @since 2022-03-12
 */
public interface VersionUploadService {
    /**
     * 上传小程序版本包
     *
     * @param request HttpServletRequest
     * @param resp HttpServletResponse
     * @return ZekunResult
     */
    ZekunResult uploadVersion(HttpServletRequest request, HttpServletResponse resp);
}
