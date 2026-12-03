/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.filter;

import com.zekun.common.utils.ServletRequestUtil;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 语言设置Filter
 *
 * @since 2023-07-29
 */
public class LanguageFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        // 设置语言
        ServletRequestUtil.setLocale(request, response);
        filterChain.doFilter(request, response);
    }
}
