/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.tool;

import com.zekun.common.utils.ConvertUtils;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.crypto.Consts;
import com.zekun.common.utils.crypto.CryptoConfig;
import com.zekun.common.utils.crypto.CryptoException;
import com.zekun.common.compat.file.SafeFileUtils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
@Slf4j
public class PBKDF2Crypto {
    /**
     * CIPHER_SPLIT
     */
    private static final String CIPHER_SPLIT = ":";

    /**
     * MAX_ITER_COUNT
     */
    private static final int MAX_ITER_COUNT = 200000; // 防止攻击，这里限制最大迭代次数

    /**
     * MIN_SALT_LENGTH
     */
    private static final int MIN_SALT_LENGTH = 16;

    /**
     * LOCKER
     */
    private static final Object LOCKER = new Object();

    /**
     * Hash config file
     */
    private final String hashConfigFile;

    /**
     * Hash config
     */
    private CryptoConfig.HashConfig hashConfig;

    /**
     * Has init hash config
     */
    private boolean hasInitHashConfig = false;

    /**
     * Pbkdf 2 crypto
     */
    public PBKDF2Crypto() {
        hashConfigFile = Consts.CIPHER_CONFIG_FILE_PATH;
    }

    /**
     * Pbkdf 2 crypto
     *
     * @param cipherFilePath cipher file path
     */
    public PBKDF2Crypto(String cipherFilePath) {
        hashConfigFile = cipherFilePath;
    }

    /**
     * 导出密钥
     *
     * @param password 密码
     * @param salt 盐, 16进制
     * @return String string
     * @throws CryptoException 异常
     */
    public String genPBKDF2(String password, String salt) throws CryptoException {
        if (password == null) {
            return null;
        }

        if (salt.length() < MIN_SALT_LENGTH) {
            throw new CryptoException("the salt length must large than " + MIN_SALT_LENGTH);
        }

        CryptoConfig.HashConfig config = getHashConfig();

        byte[] hashed =
                genPBKDF2(
                        password,
                        ConvertUtils.toBytes(salt),
                        config.getPreferredIterCount(),
                        config.getPreferredLength(),
                        config.getPreferredAlg());

        return buildCipherText(config.getPreferredAlg(), salt, config.getPreferredIterCount(), hashed);
    }

    /**
     * 导出密钥
     *
     * @param password 密码
     * @param salt 盐
     * @param iterations 迭代次数
     * @param keyLength 导出密钥长度
     * @param alg 算法
     * @return byte[] byte [ ]
     * @throws CryptoException 异常
     */
    public static byte[] genPBKDF2(String password, byte[] salt, int iterations, int keyLength, String alg)
            throws CryptoException {
        if (password == null) {
            return new byte[0];
        }

        if (salt.length < MIN_SALT_LENGTH) {
            throw new CryptoException("the salt length must large than " + MIN_SALT_LENGTH);
        }

        if (iterations > MAX_ITER_COUNT) {
            throw new CryptoException("the iter count is too large");
        }

        if (iterations < Consts.PBKDF2_ITER_COUNT) {
            throw new CryptoException("the iter count is too small");
        }

        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyLength);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(alg);
            synchronized (LOCKER) {
                // 非线程安全方法，需要加锁
                return skf.generateSecret(spec).getEncoded();
            }
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            PrintStackTrace.printCallList(e);
            throw new CryptoException("Generate PBKDF2 secret key failed!");
        }
    }

    /**
     * Build cipher text string
     *
     * @param algId alg id
     * @param salt salt
     * @param iterCount iter count
     * @param hashed hashed
     * @return the string
     */
    private String buildCipherText(String algId, String salt, int iterCount, byte[] hashed) {
        return algId + CIPHER_SPLIT + salt + CIPHER_SPLIT + iterCount + CIPHER_SPLIT + ConvertUtils.toHex(hashed);
    }

    /**
     * Gets hash config *
     *
     * @return the hash config
     * @throws CryptoException crypto exception
     */
    private synchronized CryptoConfig.HashConfig getHashConfig() throws CryptoException {
        if (hashConfig == null) {
            if (hasInitHashConfig) {
                throw new CryptoException("hash config is not exist");
            }
            loadCipherConfig(hashConfigFile);
        }
        return hashConfig;
    }

    /**
     * Load cipher config *
     *
     * @param hashConfigFilePath hash config file path
     * @throws CryptoException crypto exception
     */
    private void loadCipherConfig(String hashConfigFilePath) throws CryptoException {
        hasInitHashConfig = true;
        validateHashConfigFile(hashConfigFilePath);

        try (FileInputStream fileInputStream = SafeFileUtils.getFileInputStream(hashConfigFilePath)) {
            CryptoConfig cryptoConfig = YamlTool.parse(fileInputStream, CryptoConfig.class);
            if (cryptoConfig != null && cryptoConfig.getHashConfig() != null) {
                hashConfig = cryptoConfig.getHashConfig();
                if (hashConfig.getPreferredIterCount() < Consts.PBKDF2_ITER_COUNT) {
                    log.warn(
                            "the iteration count is less than {}, set it to {}",
                            Consts.PBKDF2_ITER_COUNT,
                            Consts.PBKDF2_ITER_COUNT);
                    hashConfig.setPreferredIterCount(Consts.PBKDF2_ITER_COUNT);
                }
            } else {
                hashConfig =
                        new CryptoConfig.HashConfig(Consts.PBKDF2_ALG, Consts.PBKDF2_ITER_COUNT, Consts.PBKDF2_KEY_LEN);
            }
        } catch (IOException | YamlTool.CustomerYamlException e) {
            PrintStackTrace.printCallList(e);
            throw new CryptoException("Load hash config file failed. ");
        }
    }

    /**
     * Validate hash config file *
     *
     * @param hashConfigFilePath hash config file path
     * @throws CryptoException crypto exception
     */
    private void validateHashConfigFile(String hashConfigFilePath) throws CryptoException {
        File configFile = SafeFileUtils.getFile(hashConfigFilePath);

        if (!configFile.exists()) {
            throw new CryptoException("hash config file is not exist. file: " + configFile.getName());
        }
    }
}
