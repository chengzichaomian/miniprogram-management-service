/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.algorithm;

import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.crypto.Consts;
import com.zekun.common.utils.crypto.CryptoException;
import com.zekun.common.utils.crypto.Base64Tool;
import com.zekun.common.compat.crypto.SecureRandomException;
import com.zekun.common.compat.crypto.SecureRandomHolder;
import lombok.extern.slf4j.Slf4j;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Arrays;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES加密算法
 *
 * @since 2022-03-03
 */
@Slf4j
public abstract class AESCrypto {
    /**
     * Algorithm
     */
    private String algorithm;

    /**
     * Aes crypto
     *
     * @param algorithm algorithm
     */
    public AESCrypto(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * AES128 加密API。<br/>
     *
     * @param plainText 待加密的明文
     * @param key       密钥
     * @return 密文 （失败时为null）
     * @throws CryptoException crypto exception
     */
    public byte[] encryptData(String plainText, byte[] key) throws CryptoException {
        if (plainText == null) {
            return new byte[0];
        }

        byte[] plainTextBytes = plainText.getBytes(Consts.ENCODING);
        byte[] bytes = encryptData(plainTextBytes, key);
        Arrays.fill(plainTextBytes, (byte) 0);
        return bytes;
    }

    /**
     * AES128 加密API。<br/>
     *
     * @param plainTextBytes 待加密的明文
     * @param key            密钥
     * @return 经base64编码后的密文 （失败时为null）
     * @throws CryptoException crypto exception
     */
    public byte[] encryptData(byte[] plainTextBytes, byte[] key) throws CryptoException {
        if (plainTextBytes == null || plainTextBytes.length == 0 || !isKeyValid(key)) {
            return new byte[0];
        }

        byte[] iv = getRandomIv();
        byte[] encrypted = encrypt(iv, key, plainTextBytes);

        int ivLength = getIvLength();
        // add iv as salt into encrypted text
        byte[] encryptedWithIv = new byte[encrypted.length + ivLength];
        System.arraycopy(iv, 0, encryptedWithIv, 0, ivLength);
        System.arraycopy(encrypted, 0, encryptedWithIv, ivLength, encrypted.length);

        return encryptedWithIv;
    }

    /**
     * Is key valid boolean
     *
     * @param key key
     * @return the boolean
     */
    private boolean isKeyValid(byte[] key) {
        // AES加解密的密钥长度必须是8的倍数，这里要求至少16字节（128）、最高支持至64字节（512）
        return key != null && key.length >= 16 && key.length <= 64 && key.length % 8 == 0;
    }

    /**
     * Get random iv byte [ ]
     *
     * @return the byte [ ]
     */
    private byte[] getRandomIv() {
        byte[] iv = new byte[getIvLength()];
        SecureRandom secureRandom;
        try {
            secureRandom = SecureRandomHolder.getInstance();
        } catch (NoSuchAlgorithmException e) {
            log.error("SecureRandomHolder create SecureRandom Error.");
            PrintStackTrace.printCallList(e);
            throw new SecureRandomException("SecureRandomHolder create SecureRandom Error");
        }
        secureRandom.nextBytes(iv);
        return iv;
    }

    /**
     * AES128 解密API。<br/>
     *
     * @param cipherBase64 待解密的密文(已Base64转码)
     * @param key          密钥
     * @return 明文 byte [ ]
     * @throws CryptoException crypto exception
     */
    public byte[] decryptData(String cipherBase64, byte[] key) throws CryptoException {
        if (cipherBase64 == null || !isKeyValid(key)) {
            return new byte[0];
        }

        byte[] cipherTextWithIv = Base64Tool.decode2Bytes(cipherBase64);

        return decryptData(cipherTextWithIv, key);
    }

    /**
     * 解密数据
     *
     * @param cipherTextWithIv 待解密的密文
     * @param key              密钥
     * @return byte[] byte [ ]
     * @throws CryptoException 异常
     */
    public byte[] decryptData(byte[] cipherTextWithIv, byte[] key) throws CryptoException {
        if (!isKeyValid(key) || cipherTextWithIv == null || cipherTextWithIv.length <= getIvLength()) {
            return new byte[0];
        }

        byte[] iv = getIv(cipherTextWithIv);
        byte[] cipherText = getCipherText(cipherTextWithIv);

        return decrypt(iv, key, cipherText);
    }

    /**
     * Encrypt byte [ ]
     *
     * @param iv         iv
     * @param key        key
     * @param cipherText cipher text
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] encrypt(byte[] iv, byte[] key, byte[] cipherText) throws CryptoException {
        Cipher cipher = initCipher(iv, key, Cipher.ENCRYPT_MODE);
        try {
            return cipher.doFinal(cipherText);
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            PrintStackTrace.printCallList(e);
            throw new CryptoException("Encrypt failed, do final failed!");
        }
    }

    /**
     * Decrypt byte [ ]
     *
     * @param iv         iv
     * @param key        key
     * @param cipherText cipher text
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] decrypt(byte[] iv, byte[] key, byte[] cipherText) throws CryptoException {
        Cipher cipher = initCipher(iv, key, Cipher.DECRYPT_MODE);
        try {
            return cipher.doFinal(cipherText);
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            throw new CryptoException("Decrypt failed, do final failed!");
        }
    }

    /**
     * Init cipher cipher
     *
     * @param iv         iv
     * @param key        key
     * @param cipherMode cipher mode
     * @return the cipher
     * @throws CryptoException crypto exception
     */
    private Cipher initCipher(byte[] iv, byte[] key, int cipherMode) throws CryptoException {
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");

        try {
            Cipher cipher = Cipher.getInstance(algorithm);
            cipher.init(cipherMode, keySpec, getParameterSpec(iv));
            return cipher;
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            throw new CryptoException("Get cipher instance failed!");
        } catch (InvalidKeyException | InvalidAlgorithmParameterException e) {
            throw new CryptoException("Init cipher instance failed!");
        }
    }

    /**
     * Get iv byte [ ]
     *
     * @param cipherTextWithIv cipher text with iv
     * @return the byte [ ]
     */
    private byte[] getIv(byte[] cipherTextWithIv) {
        int ivLength = getIvLength();
        byte[] iv = new byte[ivLength];
        System.arraycopy(cipherTextWithIv, 0, iv, 0, ivLength);
        return iv;
    }

    /**
     * Get cipher text byte [ ]
     *
     * @param cipherTextWithIv cipher text with iv
     * @return the byte [ ]
     */
    private byte[] getCipherText(byte[] cipherTextWithIv) {
        int ivLength = getIvLength();
        byte[] cipherText = new byte[cipherTextWithIv.length - ivLength];
        System.arraycopy(cipherTextWithIv, ivLength, cipherText, 0, cipherText.length);
        return cipherText;
    }

    /**
     * Gets parameter spec *
     *
     * @param iv IV向量
     * @return AlgorithmParameterSpec parameter spec
     */
    protected abstract AlgorithmParameterSpec getParameterSpec(byte[] iv);

    /**
     * Gets iv length *
     *
     * @return IV向量长度 iv length
     */
    protected abstract int getIvLength();
}
