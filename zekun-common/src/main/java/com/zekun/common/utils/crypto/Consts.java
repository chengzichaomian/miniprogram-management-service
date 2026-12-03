/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * 加密参数
 *
 * @since 2022-03-03
 */
public interface Consts {
    /**
     * AES_ITERATION_COUNT
     */
    int AES_ITERATION_COUNT = 10000;

    /**
     * AES_ROOT_KEY_LENGTH
     */
    int AES_ROOT_KEY_LENGTH = 128;

    /**
     * AES_ROOT_HASH_ALG
     */
    String AES_ROOT_HASH_ALG = "PBKDF2WithHmacSHA256";

    /**
     * CIPHER_CONFIG_FILE_PATH
     */
    String CIPHER_CONFIG_FILE_PATH = "config/.zekun.yml";

    /**
     * PBKDF2_ALG
     */
    String PBKDF2_ALG = "PBKDF2WithHmacSHA256";

    /**
     * PBKDF2_KEY_LEN
     */
    int PBKDF2_KEY_LEN = 256; // 256 bit

    /**
     * PBKDF2_ITER_COUNT
     */
    int PBKDF2_ITER_COUNT = 10000;

    /**
     * ENCODING
     */
    Charset ENCODING = StandardCharsets.UTF_8;
}
