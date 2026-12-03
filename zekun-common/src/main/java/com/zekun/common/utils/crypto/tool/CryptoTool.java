/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.tool;

import com.zekun.common.utils.ConvertUtils;
import com.zekun.common.utils.crypto.CryptoException;

import java.util.Arrays;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
public class CryptoTool {
    /**
     * CRYPTO
     */
    private static final Crypto CRYPTO = new Crypto();

    /**
     * 加密
     *
     * @param content 内容
     * @return String string
     */
    public static String encrypt(String content) {
        try {
            return CRYPTO.encryptData(content);
        } catch (CryptoException e) {
            return null;
        }
    }

    /**
     * 加密，不携带前缀
     *
     * @param content 内容
     * @return String 密文
     */
    public static String encryptWithoutPrefix(String content) {
        try {
            String encryptData = CRYPTO.encryptData(content);
            String[] split = encryptData.split(Crypto.CIPHER_SPLIT);
            if (split.length == 3) {
                return split[2];
            }
            return encryptData;
        } catch (CryptoException e) {
            return null;
        }
    }

    /**
     * 加密
     *
     * @param contentChars 内容
     * @return the string
     */
    public static String encrypt(char[] contentChars) {
        try {
            return CRYPTO.encryptData(ConvertUtils.charArray2ByteArray(contentChars));
        } catch (CryptoException e) {
            return null;
        }
    }

    /**
     * 解密
     *
     * @param content 内容
     * @return String string
     */
    public static String decrypt(String content) {
        try {
            return CRYPTO.decryptData(content);
        } catch (CryptoException e) {
            return null;
        } catch (IllegalArgumentException e) {
            // 说明该文本非密文，返回null
            return null;
        }
    }

    /**
     * 解密
     *
     * @param content 内容
     * @return char[] char [ ]
     */
    public static char[] secureDecrypt(String content) {
        try {
            return CRYPTO.secureDecryptData(content);
        } catch (CryptoException e) {
            return new char[0];
        } catch (IllegalArgumentException e) {
            // 说明该文本非密文，原文返回
            return content.toCharArray();
        }
    }

    /**
     * 释放密码数组
     *
     * @param charArray 数组
     */
    public static void releaseCharArray(char[] charArray) {
        if (charArray == null || charArray.length == 0) {
            return;
        }
        Arrays.fill(charArray, (char) 0);
    }
}
