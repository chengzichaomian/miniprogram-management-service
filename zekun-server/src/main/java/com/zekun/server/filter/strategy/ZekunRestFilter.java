/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.filter.strategy;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * rest过滤器接口
 *
 * @since 2022-05-25
 */
public interface ZekunRestFilter {
    /**
     * 过滤器接口
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    void filter(HttpServletRequest request, HttpServletResponse response);
}
