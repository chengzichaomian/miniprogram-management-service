/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * 工厂类
 *
 * @since 2023-1-22
 */
public class BcProviderFactory {
    // 防止过多的bc实例导致内存泄漏 volatile关键字用于防止指令重排
    private static volatile BouncyCastleProvider bouncyCastleProvider = null;

    /**
     * 获取实例
     *
     * @return BouncyCastleProvider
     */
    public static BouncyCastleProvider getInstance() {
        if (bouncyCastleProvider == null) {
            synchronized (BcProviderFactory.class) {
                if (bouncyCastleProvider == null) {
                    bouncyCastleProvider = new BouncyCastleProvider();
                }
            }
        }
        return bouncyCastleProvider;
    }
}
