/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.zekun.app.csrf.CsrfService;
import com.zekun.app.csrf.VerifyCsrfResult;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunReturn;
import com.zekun.common.ctx.ZekunConfigContext;

import lombok.extern.slf4j.Slf4j;

/**
 * csrf校验过滤器
 *
 * @since 2022-09-23
 */
@Slf4j
@Component
public class CsrfVerifyFilter extends OncePerRequestFilter {
    @Autowired
    private CsrfService csrfService;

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
        // 未开启CSRF鉴权时直接放行
        if (!ZekunConfigContext.get().isCsrfEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }
        log.debug("Handle CSRF verification.");

        checkHttpEntity(request);

        // 调用校验CSRF的接口
        ZekunResult<VerifyCsrfResult> zekunResult = this.csrfService.verifyCsrfToken(request);
        if (zekunResult == null || ZekunResultType.SUCCESS != zekunResult.getType()) {
            log.error("validate csrf error.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
        }
        filterChain.doFilter(request, response);
    }

    private void checkHttpEntity(HttpServletRequest request) {
        String ct = request.getHeader("csrf-token");
        if (StringUtils.isEmpty(ct)) {
            log.error("Missing or invalid csrf-token in Authorization header.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
        }
    }
}
