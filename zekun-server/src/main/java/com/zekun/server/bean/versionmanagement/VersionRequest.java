/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 版本管理请求体
 *
 * @since 2022-3-10
 */

@Data
@NoArgsConstructor
public class VersionRequest {
    private String mappId;

    /**
     * 支持多版本类型过滤
     */
    private String type;

    public VersionRequest(String mappId) {
        this.mappId = mappId;
    }
}
