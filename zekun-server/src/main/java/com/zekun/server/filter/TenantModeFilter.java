/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.filter;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunReturn;
import com.zekun.server.utils.AdminModeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 判断租户模型配置与数据是否合法
 *
 * @since 2022-08-17
 */
@Slf4j
public class TenantModeFilter extends OncePerRequestFilter {
    /**
     * 管理员模式：central一个管理员跨租户集中管理；dispersal各个租户管理员自己管理
     */
    @Value("${zekun.adminMode:central}")
    private String adminMode;

    /**
     * Same contract as for {@code doFilter}, but guaranteed to be
     * just invoked once per request within a single request thread.
     * See {@link #shouldNotFilterAsyncDispatch()} for details.
     * <p>Provides HttpServletRequest and HttpServletResponse arguments instead of the
     * default ServletRequest and ServletResponse ones.
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param filterChain FilterChain
     * @throws ServletException 异常
     * @throws IOException 异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!AdminModeUtil.adminModeConfigCorrect(adminMode)) {
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.TENANT.MODE.ERROR");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
