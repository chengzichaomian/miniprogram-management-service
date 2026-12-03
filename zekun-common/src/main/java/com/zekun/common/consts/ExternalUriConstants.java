/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.consts;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 对外接口定义。
 *
 * <p>这里的 URI 属于「不需要透传登录态」的外部接口，例如 CSRF 令牌的获取与校验，
 * 由 {@code ZekunRestService} 在转发时跳过鉴权头。
 *
 * @since 2023-06-26
 */
public final class ExternalUriConstants {
    /**
     * 获取 csrf token
     */
    public static final String FETCH_CSRF_TOKEN = "u-route/baas/sys/v1.0/csrf/get";

    /**
     * 校验 csrf token
     */
    public static final String VERIFY_CSRF_TOKEN = "u-route/baas/sys/v1.0/csrf/validate";

    /**
     * 对外接口集合，后续上面新增的 uri 也添加到下面的集合中
     */
    public static final List<String> EXTERNAL_URI_LIST = Collections.unmodifiableList(
            Arrays.asList(
                    FETCH_CSRF_TOKEN,
                    VERIFY_CSRF_TOKEN
            )
    );

    private ExternalUriConstants() {
    }
}
