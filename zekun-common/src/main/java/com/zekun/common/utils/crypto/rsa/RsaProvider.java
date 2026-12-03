/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.rsa;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * RsaProvider
 *
 * @since 2023-01-18
 */
public class RsaProvider {
    private RsaProvider() {
    }

    private static BouncyCastleProvider bouncyCastleProvider = null;

    /**
     * 获取实例
     *
     * @return BouncyCastleProvider
     */
    public static synchronized BouncyCastleProvider getInstance() {
        if (bouncyCastleProvider == null) {
            bouncyCastleProvider = new BouncyCastleProvider();
        }
        return bouncyCastleProvider;
    }
}
