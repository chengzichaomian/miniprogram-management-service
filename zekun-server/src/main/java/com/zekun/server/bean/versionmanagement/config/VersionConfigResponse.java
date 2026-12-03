/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement.config;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 版本启动参数响应体
 *
 * @since 2023-10-30
 */
@Setter
@Getter
public class VersionConfigResponse {
    private String mappId;

    private String mappVersionId;

    private List<VersionConfigInfo> configInfos;
}
