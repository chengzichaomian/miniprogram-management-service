/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.csrf;

import com.zekun.common.result.ZekunResult;

import javax.servlet.http.HttpServletRequest;

/**
 * csrf服务
 *
 * @since 2022-07-23
 */
public interface CsrfService {
    /**
     * 获取CSRF TOKEN
     *
     * @return CsrfResult
     */
    ZekunResult<FetchCsrfResult> fetchCsrfToken();

    /**
     * 校验CSRF TOKEN
     *
     * @param request HttpServletRequest
     * @return ZekunResult
     */
    ZekunResult<VerifyCsrfResult> verifyCsrfToken(HttpServletRequest request);
}
