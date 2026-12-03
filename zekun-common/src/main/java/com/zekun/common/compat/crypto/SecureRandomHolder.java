/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.compat.crypto;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 加密安全的随机数生成器封装。
 *
 * <p>基于 JDK 的 {@link SecureRandom}，优先使用 {@code SHA1PRNG}（Linux 上由内核熵池
 * 支撑），不可用时回退到平台默认强随机实现。用于生成 IV、盐值、密钥等安全敏感数据，
 * 绝不可使用 {@link java.util.Random} 替代。
 *
 * @since 2024-01-20
 */
public final class SecureRandomHolder {
    private static final String ALGORITHM = "SHA1PRNG";

    private SecureRandomHolder() {
    }

    /**
     * 获得安全随机数实例。
     *
     * @return SecureRandom 实例
     * @throws NoSuchAlgorithmException 算法不可用
     */
    public static SecureRandom getInstance() throws NoSuchAlgorithmException {
        try {
            return SecureRandom.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            // 回退：平台默认实现（通常已足够强）
            return new SecureRandom();
        }
    }

    /**
     * 生成指定长度的随机字节。
     *
     * @param length 字节数
     * @return 随机字节
     */
    public static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        try {
            getInstance().nextBytes(bytes);
        } catch (NoSuchAlgorithmException e) {
            new SecureRandom().nextBytes(bytes);
        }
        return bytes;
    }
}
