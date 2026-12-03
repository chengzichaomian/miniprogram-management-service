/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement.config;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 保存版本启动参数请求体
 *
 * @since 2023-10-28
 */
@Setter
@Getter
public class SaveVersionConfigRequest extends QueryVersionConfigRequest {
    private List<VersionConfigInfo> configInfos;
}
