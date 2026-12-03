/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.rsa;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

import com.zekun.common.utils.crypto.CryptoException;

/**
 * RsaCryptUtil
 *
 * @since 2023-01-18
 */
public class RsaCryptUtil {
    /**
     * 生成密钥对, 3072bit
     *
     * @return keys
     * @throws NoSuchAlgorithmException 异常
     */
    public static Map<String, String> generateRsaKeyPair() throws NoSuchAlgorithmException {
        return RsaSignCrypt.generateRSAKeyPair(3072);
    }

    /**
     * SHA256WithRSA/PSS 签名算法
     *
     * @param content 待签名内容
     * @param privateKey base64编码后的私钥
     * @return 签名后内容
     * @throws GeneralSecurityException 异常
     * @throws IOException 异常
     * @throws CryptoException 异常
     */
    public static String signRSAWithPSS(String content, String privateKey)
            throws GeneralSecurityException, IOException, CryptoException {
        checkArgsIsValid(content, privateKey);
        return RsaSignCrypt.signRSAWithPlainKey(content, privateKey);
    }

    /**
     * 采用符合规范的PSS填充算法
     *
     * @param content 签名明文内容
     * @param publicKey 签名公钥(明文公钥经base64编码)
     * @param signVal 签名关键字
     * @return 是否签名通过
     * @throws GeneralSecurityException 异常
     * @throws IOException 异常
     * @throws CryptoException 异常
     */
    public static boolean checkSignRSAWithPSS(String content, String publicKey, String signVal)
            throws GeneralSecurityException, IOException, CryptoException {
        checkArgsIsValid(content, publicKey, signVal);
        return RsaSignCrypt.checkSignRSAWithPlainKey(content, publicKey, signVal);
    }

    /**
     * 判空函数
     *
     * @param args String
     * @throws IOException 异常
     */
    public static void checkArgsIsValid(String... args) throws IOException {
        if (args == null) {
            throw new IOException("input arguments is invalid !");
        }
        for (String arg : args) {
            if ((arg == null) || (arg.length() == 0)) {
                throw new IOException("input arguments is invalid !");
            }
        }
    }
}
