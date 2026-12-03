/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.compat.crypto;

/**
 * 安全随机数生成失败的异常。
 *
 * @since 2024-01-20
 */
public class SecureRandomException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SecureRandomException(String message) {
        super(message);
    }

    public SecureRandomException(String message, Throwable cause) {
        super(message, cause);
    }
}
