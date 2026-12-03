/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.tool;

import com.zekun.common.utils.ConvertUtils;
import com.zekun.common.utils.crypto.CryptoException;
import com.zekun.common.compat.crypto.SecureRandomException;
import com.zekun.common.compat.crypto.SecureRandomHolder;
import lombok.extern.slf4j.Slf4j;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * PBKDF2工具类
 *
 * @since 2022-03-03
 */
@Slf4j
public class PBKDF2Tool {
    /**
     * CIPHER_SPLIT
     */
    private static final String CIPHER_SPLIT = ":";

    /**
     * MINIMUM_SALT_LENGTH
     */
    private static final int MINIMUM_SALT_LENGTH = 16;

    /**
     * MAXMUM_SALT_LENGTH
     */
    private static final int MAX_MUM_SALT_LENGTH = 1024;

    /**
     * PBKDF2
     */
    private static final PBKDF2Crypto PBKDF2 = new PBKDF2Crypto();

    /**
     * 生成盐值API。
     * 长度为为16字节，转换成16进制。
     *
     * @return 随机数生成的盐值 salt
     */
    public static String getSalt() {
        return getSalt(MINIMUM_SALT_LENGTH);
    }

    /**
     * 生成盐值API。
     * <p>
     * 提供使用安全的随机数生成盐值的API，盐值长度可指定（至少16字节）
     *
     * @param length 盐值长度
     * @return 随机数生成的盐值 ，已转换成16进制
     */
    public static String getSalt(int length) {
        if (length < MINIMUM_SALT_LENGTH) {
            length = MINIMUM_SALT_LENGTH;
        }

        if (length > MAX_MUM_SALT_LENGTH) {
            length = MAX_MUM_SALT_LENGTH;
        }

        byte[] salt = new byte[length];
        SecureRandom secureRand;
        try {
            secureRand = SecureRandomHolder.getInstance();
        } catch (NoSuchAlgorithmException e) {
            log.error("SecureRandomHolder create SecureRandom Error", e);
            throw new SecureRandomException("SecureRandomHolder create SecureRandom Error", e);
        }
        secureRand.nextBytes(salt);

        return ConvertUtils.toHex(salt);
    }

    /**
     * 随机盐值PBKDF2。<br/>
     *
     * @param password 将要加密的内容
     * @return 加密之后的密文 ， 格式为： alg:salt:iterCount:hexHashed
     * @throws CryptoException crypto exception
     */
    public static String genPBKDF2(String password) throws CryptoException {
        return PBKDF2.genPBKDF2(password, getSalt());
    }

    /**
     * 带盐值PBKDF2。<br/>
     *
     * @param password 将要加密的内容
     * @param salt 加密的hash salt
     * @return 加密之后的密文 ， 格式为： alg:salt:iterCount:hexHashed
     * @throws CryptoException crypto exception
     */
    public static String genPBKDF2(String password, String salt) throws CryptoException {
        return PBKDF2.genPBKDF2(password, salt);
    }

    /**
     * 检查数据是否正确
     *
     * @param plainText 原文
     * @param pbkdf2Text PBKDF2密文.格式为： alg:salt:iterCount:hexHashed
     * @return 校验结果 ，一致true, 不一致false
     * @throws CryptoException 处理出错时抛出异常
     */
    public static boolean check(String plainText, String pbkdf2Text) throws CryptoException {
        String[] split = pbkdf2Text.split(CIPHER_SPLIT);
        if (split.length != 4) {
            return false;
        }

        String alg = split[0];
        String salt = split[1];
        int iterCount = getIterCount(split[2]);
        String hexHashed = split[3];

        int keyLength = hexHashed.length() * 4; // 转成16进制时，每4个bit位转成一个字符
        byte[] hashed = PBKDF2Crypto.genPBKDF2(plainText, ConvertUtils.toBytes(salt), iterCount, keyLength, alg);

        return hexHashed.equals(ConvertUtils.toHex(hashed));
    }

    /**
     * Gets iter count *
     *
     * @param str str
     * @return the iter count
     * @throws CryptoException crypto exception
     */
    private static int getIterCount(String str) throws CryptoException {
        int iterCount = Integer.parseInt(str);
        if (iterCount < 0) {
            throw new CryptoException("Invalid iter count");
        }
        return iterCount;
    }
}
