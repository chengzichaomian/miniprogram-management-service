/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement.config;

import lombok.Getter;
import lombok.Setter;

/**
 * 版本启动参数信息
 *
 * @since 2023-10-28
 */
@Setter
@Getter
public class VersionConfigInfo {
    private String configName;

    private String configValue;
}
