/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.qrcode;

import com.zekun.server.enums.QrCodeType;

import lombok.Getter;
import lombok.Setter;

/**
 * 生成二维码请求体
 *
 * @since 2024-01-13
 */
@Setter
@Getter
public class GenerateQrCodeRequest {
    private static final int QR_CODE_SIZE = 186;

    private String mappId;

    private QrCodeType qrCodeType;

    private String id;

    private int size = QR_CODE_SIZE;

    public void setSize(int size) {
        this.size = size == 0 ? QR_CODE_SIZE : size;
    }
}
