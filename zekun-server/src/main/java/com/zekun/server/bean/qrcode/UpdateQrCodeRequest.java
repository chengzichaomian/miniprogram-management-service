/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.qrcode;

import com.zekun.server.enums.QrCodeType;

import lombok.Getter;
import lombok.Setter;

/**
 * 更新二维码请求体
 *
 * @since 2024-01-11
 */
@Setter
@Getter
public class UpdateQrCodeRequest extends QrCodeQuery {
    private String id;

    private String label;

    private QrCodeType qrCodeType;

    private long expireTime;
}