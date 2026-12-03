/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.rsa;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.crypto.CryptoConfig;
import com.zekun.common.utils.crypto.CryptoException;
import com.zekun.common.utils.crypto.tool.Crypto;
import com.zekun.common.compat.crypto.SecureRandomException;
import com.zekun.common.compat.crypto.SecureRandomHolder;

import lombok.extern.slf4j.Slf4j;

import org.apache.tomcat.util.codec.binary.Base64;

import java.io.IOException;
import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

/**
 * RsaSignCrypt
 *
 * @since 2023-01-18
 */
@Slf4j
public class RsaSignCrypt {
    /**
     * 生成3072bit长度的密钥
     *
     * @param bitValue int
     * @return keys
     * @throws NoSuchAlgorithmException 异常
     */
    public static Map<String, String> generateRSAKeyPair(int bitValue) throws NoSuchAlgorithmException {
        /** RSA算法要求有一个可信任的随机数源 */
        SecureRandom sr;
        try {
            sr = SecureRandomHolder.getInstance();
        } catch (NoSuchAlgorithmException e) {
            log.error("SecureRandomHolder create SecureRandom Error.");
            PrintStackTrace.printCallList(e);
            throw new SecureRandomException("SecureRandomHolder create SecureRandom Error");
        }
        /** 为RSA算法创建一个KeyPairGenerator对象 */
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(ZekunConst.RSA_ALGORITHM);
        /** 利用上面的随机数据源初始化这个KeyPairGenerator对象 */
        kpg.initialize(bitValue, sr); // 2048 or 3072
        /** 生成密匙对 */
        KeyPair kp = kpg.generateKeyPair();
        /** 得到公钥 */
        Key publicKey = kp.getPublic();
        byte[] publicKeyBytes = publicKey.getEncoded();
        String pub = encodeBase64(publicKeyBytes);
        /** 得到私钥 */
        Key privateKey = kp.getPrivate();
        byte[] privateKeyBytes = privateKey.getEncoded();
        String pri = encodeBase64(privateKeyBytes);

        Map<String, String> map = new HashMap<>(16);
        map.put(ZekunConst.PUBLIC_KEY, pub);
        map.put(ZekunConst.PRIVATE_KEY, pri);
        RSAPublicKey rsp = (RSAPublicKey) kp.getPublic();
        BigInteger bint = rsp.getModulus();
        String retValue = encodeBase64(bint.toByteArray());
        map.put(ZekunConst.MODULUS, retValue); // rsa的n值
        return map;
    }

    /**
     * 采用符合规范的pss填充算法
     *
     * @param content 签名内容
     * @param privateKey 签名的私钥(明文私钥的base64编码)，业务自己考虑加密存储
     * @return 签名后内容
     * @throws GeneralSecurityException 异常
     * @throws IOException 异常
     * @throws CryptoException 异常
     */
    public static String signRSAWithPlainKey(String content, String privateKey)
            throws GeneralSecurityException, IOException, CryptoException {
        byte[] plainContent = content.getBytes(ZekunConst.DEFAULT_CHARSET);
        byte[] signContent = signRSAWithPlainKey(plainContent, privateKey);
        return encodeBase64(signContent);
    }

    private static byte[] signRSAWithPlainKey(byte[] content, String privateKey)
            throws GeneralSecurityException, IOException, CryptoException {
        Security.addProvider(RsaProvider.getInstance());
        PrivateKey priKey = getPrivateKey(privateKey);
        Crypto crypto = new Crypto();
        CryptoConfig.Algorithm algorithm = crypto.getAlgorithm();
        String rsaPssSignatrue = algorithm.getRsaPssSignatrue();
        Signature signature = Signature.getInstance(rsaPssSignatrue);
        signature.initSign(priKey);
        signature.update(content);
        return signature.sign();
    }

    /**
     * RSA验签名检查
     *
     * @param content 签名前的数据
     * @param publicKey 公钥
     * @param signVal 签名后的数据
     * @return 验签结果
     * @throws GeneralSecurityException 异常
     * @throws IOException 异常
     * @throws CryptoException 异常
     */
    public static boolean checkSignRSAWithPlainKey(String content, String publicKey, String signVal)
            throws GeneralSecurityException, IOException, CryptoException {
        byte[] plainContent = content.getBytes(ZekunConst.DEFAULT_CHARSET);
        byte[] signContent = decodeBase64(signVal);
        return checkSignRSAWithPlainKey(plainContent, publicKey, signContent);
    }

    private static boolean checkSignRSAWithPlainKey(byte[] content, String publicKey, byte[] signVal)
            throws GeneralSecurityException, IOException, CryptoException {
        Security.addProvider(RsaProvider.getInstance());
        PublicKey pubKey = getPublicKey(publicKey);
        Crypto crypto = new Crypto();
        CryptoConfig.Algorithm algorithm = crypto.getAlgorithm();
        String rsaPssSignatrue = algorithm.getRsaPssSignatrue();
        Signature signature = Signature.getInstance(rsaPssSignatrue);
        signature.initVerify(pubKey);
        signature.update(content);
        return signature.verify(signVal);
    }

    /**
     * 得到私钥
     *
     * @param key 密钥字符串（经过base64编码）
     * @return PrivateKey
     * @throws NoSuchAlgorithmException 异常
     * @throws InvalidKeySpecException 异常
     * @throws IOException 异常
     */
    private static PrivateKey getPrivateKey(String key)
            throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        RsaCryptUtil.checkArgsIsValid(key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decodeBase64(key));
        KeyFactory keyFactory = KeyFactory.getInstance(ZekunConst.RSA_ALGORITHM);
        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * 得到公钥
     *
     * @param key 密钥字符串（经过base64编码）
     * @return PublicKey
     * @throws NoSuchAlgorithmException 异常
     * @throws InvalidKeySpecException 异常
     * @throws IOException 异常
     */
    private static PublicKey getPublicKey(String key)
            throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        RsaCryptUtil.checkArgsIsValid(key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decodeBase64(key));
        KeyFactory keyFactory = KeyFactory.getInstance(ZekunConst.RSA_ALGORITHM);
        return keyFactory.generatePublic(keySpec);
    }

    /**
     * 二进制数据编码为BASE64字符串
     *
     * @param bytes 二进制
     * @return String
     * @throws Exception 异常
     */
    private static String encodeBase64(final byte[] bytes) {
        return new String(Base64.encodeBase64(bytes), ZekunConst.DEFAULT_CHARSET);
    }

    /**
     * base64字符串转二进制
     *
     * @param base64Str String
     * @return 二进制
     */
    private static byte[] decodeBase64(final String base64Str) {
        return Base64.decodeBase64(base64Str.getBytes(ZekunConst.DEFAULT_CHARSET));
    }
}
