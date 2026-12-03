/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.hmac;

import com.zekun.common.utils.crypto.ThreadLocalCipherFactory;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/**
 * 基于 HMAC-SHA256 的轻量签名工具。
 *
 * <p>用于在本地生成、校验第三方接入凭证（thirdPartyId），替代原先依赖外部授权中心
 * 下发 cube-secret 的实现。签名结果对相同 (secret, data) 稳定可复现，便于服务端
 * 二次校验，同时因为 secret 不下发到端侧，外部无法伪造。
 *
 * @since 2024-01-20
 */
public final class HmacSignUtil {
    private static final String ALGORITHM = "HmacSHA256";

    private static final int HEX_RADIX = 16;

    private static final int BYTE_MASK = 0xFF;

    private static final int HEX_PAD = 2;

    private HmacSignUtil() {
    }

    /**
     * 计算 HMAC-SHA256 签名，返回小写十六进制字符串。
     *
     * @param secret 签名密钥，不可为空
     * @param data   待签名数据
     * @return 64 字符的小写十六进制签名
     */
    public static String sign(String secret, String data) {
        if (secret == null || secret.isEmpty()) {
            throw new IllegalArgumentException("secret must not be empty.");
        }
        // 先做一次 SHA-256 让任意长度的 secret 收敛为固定 256 位密钥，避免短密钥被暴力枚举
        byte[] keyBytes;
        try {
            keyBytes = ThreadLocalCipherFactory.getInstance()
                    .getMessageDigest("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available.", e);
        }
        SecretKey key = new SecretKeySpec(keyBytes, ALGORITHM);
        try {
            // Mac 实例带密钥状态，不能跨密钥复用，因此这里每次新建
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            byte[] raw = mac.doFinal(data == null ? new byte[0] : data.getBytes(StandardCharsets.UTF_8));
            return toHex(raw);
        } catch (InvalidKeyException e) {
            throw new IllegalArgumentException("Invalid HMAC key.", e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("HMAC algorithm not available.", e);
        }
    }

    /**
     * 校验签名，使用常数时间比较避免时序攻击。
     *
     * @param secret 签名密钥
     * @param data   原始数据
     * @param expect 期望的签名
     * @return 是否匹配
     */
    public static boolean verify(String secret, String data, String expect) {
        if (expect == null || expect.isEmpty()) {
            return false;
        }
        String actual = sign(secret, data);
        int diff = actual.length() ^ expect.length();
        for (int i = 0; i < actual.length() && i < expect.length(); i++) {
            diff |= actual.charAt(i) ^ expect.charAt(i);
        }
        return diff == 0;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * HEX_PAD);
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & BYTE_MASK);
            if (hex.length() < HEX_PAD) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }

    /**
     * 将十六进制字符还原为字节数组，非法输入返回空数组。
     *
     * @param hex 十六进制字符串
     * @return 字节数组
     */
    public static byte[] fromHex(String hex) {
        if (hex == null || hex.length() % HEX_PAD != 0) {
            return new byte[0];
        }
        byte[] out = new byte[hex.length() / HEX_PAD];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(i * HEX_PAD), HEX_RADIX);
            int lo = Character.digit(hex.charAt(i * HEX_PAD + 1), HEX_RADIX);
            if (hi < 0 || lo < 0) {
                return new byte[0];
            }
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }
}
