/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.jwt;

/**
 * jwt服务
 *
 * @since 2023-05-31
 */
public interface JwtService {
    /**
     * 获取JWT秘钥
     *
     * @return String
     */
    String fetchJwtKey();
}
