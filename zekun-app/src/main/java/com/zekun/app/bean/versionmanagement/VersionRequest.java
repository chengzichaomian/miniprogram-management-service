/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import lombok.Data;

/**
 * 版本管理请求体
 *
 * @since 2022-3-10
 */

@Data
public class VersionRequest {
    private String mappId;

    /**
     * 支持多版本类型过滤
     */
    private String type;
}
