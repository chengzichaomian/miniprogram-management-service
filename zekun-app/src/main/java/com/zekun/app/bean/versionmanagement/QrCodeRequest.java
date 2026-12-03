/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询二维码请求体
 *
 * @since 2022-4-7
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrCodeRequest {
    private String mappId;

    private String version;
}
