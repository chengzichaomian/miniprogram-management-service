/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import com.zekun.server.enums.HostAppStatus;

import lombok.Data;

/**
 * 宿主应用，不包含Bundle信息，通过mappId作为标识
 *
 * @since 2023-06-13
 */
@Data
public class HostAppWithMappId {
    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 宿主应用名字
     */
    private String hostAppName;

    /**
     * 宿主应用状态
     */
    private HostAppStatus status;
}
