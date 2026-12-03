/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.filter;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.filter.wrapper.ModifyHttpServletRequestWrapper;
import com.zekun.common.utils.TransIdUtils;

import org.apache.hc.core5.util.TextUtils;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 日志增加功能Filter
 *
 * @since 2023-01-12
 */
public class InterfaceLogFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String srcTransId = request.getHeader(ZekunConst.SRC_TRANS_ID);
        if (!TextUtils.isEmpty(srcTransId)) {
            return;
        }
        srcTransId = TransIdUtils.getUUID(24);
        MDC.put("tid", srcTransId);
        ModifyHttpServletRequestWrapper modifyHttpServletRequestWrapper = new ModifyHttpServletRequestWrapper(request);
        modifyHttpServletRequestWrapper.addHeader(ZekunConst.SRC_TRANS_ID, srcTransId);

        filterChain.doFilter(modifyHttpServletRequestWrapper, response);
    }
}
