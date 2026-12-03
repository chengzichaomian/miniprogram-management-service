/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.qrcode;

import lombok.Getter;
import lombok.Setter;

/**
 * 查询二维码请求体
 *
 * @since 2024-01-12
 */
@Setter
@Getter
public class QrCodeQuery {
    private String mappId;

    private String version;

    private String launchPage;

    private String launchParams;
}
