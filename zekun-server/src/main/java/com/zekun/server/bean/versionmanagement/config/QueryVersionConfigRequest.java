/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement.config;

import lombok.Getter;
import lombok.Setter;

/**
 * 查询版本启动参数请求体
 *
 * @since 2023-10-28
 */
@Setter
@Getter
public class QueryVersionConfigRequest {
    private String mappId;

    private String mappVersionId;
}
