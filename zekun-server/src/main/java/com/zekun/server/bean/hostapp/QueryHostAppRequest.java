/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import com.zekun.server.bean.ZekunPagingRequest;

import lombok.Getter;
import lombok.Setter;

/**
 * 查询宿主应用请求体
 *
 * @since 2023-06-09
 */
@Setter
@Getter
public class QueryHostAppRequest extends ZekunPagingRequest {
    /**
     * 宿主应用名称
     */
    private String hostAppName;
}
