/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import lombok.Data;

/**
 * 查询小程序详情的请求体
 *
 * @since 2022-03-12
 */

@Data
public class QueryAppDetailRequest {
    /**
     * 小程序Id
     */
    private String mappId;
}
