/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import com.zekun.server.enums.QrCodeType;

import lombok.Getter;
import lombok.Setter;

/**
 * 查询版本请求体
 *
 * @since 2024-01-15
 */
@Setter
@Getter
public class VersionAppRequest {
    private String mappId;

    private String version;

    private QrCodeType qrCodeType;

    private String sign;
}
