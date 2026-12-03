/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.filter.strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zekun.common.exception.ZekunRuntimeException;

/**
 * 认证策略入口：统一委托给JWT认证策略。
 *
 * @since 2022-05-25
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
     * @throws ZekunRuntimeException 异常
     */
    public void operate(HttpServletRequest request, HttpServletResponse response) throws ZekunRuntimeException {
        jwtAuthStrategy.filter(request, response);
    }
}
