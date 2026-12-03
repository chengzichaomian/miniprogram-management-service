/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.zekun.app.filter.strategy.Strategy;
import com.zekun.common.exception.ZekunRuntimeException;

import lombok.extern.slf4j.Slf4j;

/**
 * 接口过滤器
 * 1.解析jwt
 * 2.创建/更新用户信息
 *
 * @since 2022-03-11
 */
@Slf4j
public class InterfaceAuthFilter extends OncePerRequestFilter {
    @Autowired
    Strategy strategy;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;

    /**
     * 过滤器实现
     *
     * @param request ServletRequest
     * @param response ServletResponse
     * @param filterChain FilterChain
     * @throws IOException 异常
     * @throws ServletException 异常
     */
    @Override
    public final void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws IOException, ServletException {
        log.info("Enter interfaceAuthFilter.");
        try {
            strategy.operate(request, response);
        } catch (ZekunRuntimeException e) {
            log.error("ZekunRuntimeException", e.getMessage());
            resolver.resolveException(request, response, null, e);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
