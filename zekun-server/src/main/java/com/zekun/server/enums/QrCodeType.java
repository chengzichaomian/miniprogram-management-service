/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 二维码类型
 *
 * @since 2024-01-11
 */
public enum QrCodeType {

    /**
     * Mapp code qr code type.
     */
    MAPP_CODE(0),

    /**
     * Trial code qr code type.
     */
    TRIAL_CODE(1),

    /**
     * Test code qr code type.
     */
    TEST_CODE(2),

    /**
     * Promotion code qr code type.
     */
    PROMOTION_CODE(3);

    @Getter
    private final int code;

    QrCodeType(int code) {
        this.code = code;
    }

    /**
     * Gets qr code type.
     *
     * @param code the code
     * @return the qr code type
     */
    public static QrCodeType getQrCodeType(int code) {
        return Arrays.stream(QrCodeType.values())
            .filter(type -> type.code == code)
            .findAny()
            .orElseThrow(() -> new IllegalArgumentException("Failed to get QrCodeType by code " + code));
    }
}
