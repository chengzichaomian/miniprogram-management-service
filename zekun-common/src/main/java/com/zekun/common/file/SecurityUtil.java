/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file;

import javax.servlet.http.HttpServletResponse;

/**
 * 功能描述
 *
 * @author Zekun
 * @since 2022-03-16
 */
public class SecurityUtil {
    /**
     * set Response Header about security
     *
     * @param httpResponse httpResponse
     */
    public static void setSecurityResponseHeader(HttpServletResponse httpResponse) {
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000 ; includeSubDomains");
        httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
    }
}
