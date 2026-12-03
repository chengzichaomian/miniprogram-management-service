/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import com.zekun.server.enums.HostAppStatus;

import lombok.Getter;
import lombok.Setter;

/**
 * 宿主和部分bundle信息
 *
 * @since 2024-01-09
 */
@Setter
@Getter
public class HostAppWithPlatform {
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
     * 宿主应用状态
     */
    private HostAppStatus hostAppStatus;

    /**
     * 宿主应用名字
     */
    private String hostAppName;
}
