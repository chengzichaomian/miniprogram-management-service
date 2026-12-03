/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.algorithm;

import com.zekun.common.utils.crypto.CryptoException;

import java.util.HashMap;
import java.util.Map;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
public class AESCryptoFactory {
    /**
     * supportedCrypto
     */
    private static Map<String, AESCrypto> supportedCrypto = new HashMap<>();

    static {
        supportedCrypto.put("AES/CBC/PKCS5Padding", new AESCryptoWithCbcPKCS5Padding());
        supportedCrypto.put("AES/GCM/PKCS5Padding", new AESCryptoWithGcmPKCS5Padding());
    }

    /**
     * Aes crypto factory
     */
    private AESCryptoFactory() {}

    /**
     * 获取AESCrypto实例
     *
     * @param alg 算法
     * @return AESCrypto instance
     * @throws CryptoException 异常
     */
    public static AESCrypto getInstance(String alg) throws CryptoException {
        if (supportedCrypto.containsKey(alg)) {
            return supportedCrypto.get(alg);
        }
        throw new CryptoException("unsupported algorithm: " + alg);
    }
}
