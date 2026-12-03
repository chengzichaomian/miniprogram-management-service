/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Getter;
import lombok.Setter;

/**
 * 宿主和小程序名称
 *
 * @since 2024-01-09
 */
@Setter
@Getter
public class HostAppWithMappName {
    /**
     * 宿主应用ID
     */
    private String hostAppId;

    /**
     * 小程序名称
     */
    private String mappName;
}
