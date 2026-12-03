/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.filter.strategy;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 认证策略入口：统一委托给JWT认证策略。
 *
 * @since 2023-05-31
 */
@Service
public class Strategy {
    @Autowired
    private JwtAuthStrategy jwtAuthStrategy;

    /**
     * 执行认证
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    public void operate(HttpServletRequest request, HttpServletResponse response) {
        jwtAuthStrategy.filter(request, response);
    }
}
