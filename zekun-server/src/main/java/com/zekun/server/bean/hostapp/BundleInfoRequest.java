/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Data;

/**
 * 创建宿主应用的Bundle信息请求体
 *
 * @since 2023-06-08
 */
@Data
public class BundleInfoRequest {
    /**
     * bundle Id
     */
    private String bundleId;

    /**
     * 对应平台
     */
    private String platform;

    /**
     * 宿主应用ID
     */
    private String hostAppId;

    /**
     * BUNDLE状态:  ENABLED:已启用  DISABLED:未启用
     */
    private String status;
}
