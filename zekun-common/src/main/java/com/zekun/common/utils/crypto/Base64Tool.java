/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Base64工具类
 *
 * @since 2022-03-03
 */
public class Base64Tool {
    /**
     * Base64编码
     *
     * @param content 内容
     * @return String string
     */
    public static String encode(String content) {
        if (content == null) {
            return null;
        }
        return new String(Base64.getEncoder().encode(content.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
    }

    /**
     * Base64解码
     *
     * @param content 内容
     * @return String string
     */
    public static String decode(String content) {
        if (content == null) {
            return null;
        }
        return new String(Base64.getDecoder().decode(content.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
    }

    /**
     * Base64编码
     *
     * @param content 内容
     * @return String string
     */
    public static String encode(byte[] content) {
        if (content == null) {
            return null;
        }
        return new String(Base64.getEncoder().encode(content), StandardCharsets.UTF_8);
    }

    /**
     * Base64解码
     *
     * @param content 内容
     * @return byte[] byte [ ]
     */
    public static byte[] decode2Bytes(String content) {
        if (content == null) {
            return new byte[0];
        }
        return Base64.getDecoder().decode(content.getBytes(StandardCharsets.UTF_8));
    }
}
