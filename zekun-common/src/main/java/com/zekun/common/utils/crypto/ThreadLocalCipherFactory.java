/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.util.HashMap;
import java.util.Map;

/**
 * 工厂类
 *
 * @since 2023-1-22
 */
public class ThreadLocalCipherFactory implements CipherFactory {
    private static final ThreadLocalCipherFactory INSTANCE = new ThreadLocalCipherFactory();

    private final ThreadLocal<Map<String, Object>> crypterThreadLocal;

    private ThreadLocalCipherFactory() {
        crypterThreadLocal = ThreadLocal.withInitial(() -> new HashMap<>());
    }

    public static ThreadLocalCipherFactory getInstance() {
        return INSTANCE;
    }

    /**
     * getCipher
     *
     * @param cipherType String
     * @return Cipher
     * @throws NoSuchAlgorithmException 异常
     * @throws NoSuchPaddingException 异常
     */
    @Override
    public Cipher getCipher(String cipherType) throws NoSuchAlgorithmException, NoSuchPaddingException {
        Map<String, Object> ciphers = crypterThreadLocal.get();
        Object cipher = ciphers.get(cipherType);
        if (cipher != null && cipher instanceof Cipher) {
            return (Cipher) cipher;
        }
        cipher = genCipher(cipherType);
        ciphers.put(cipherType, cipher);
        return (Cipher) cipher;
    }

    /**
     * genCipher
     *
     * @param cipherType String
     * @return Cipher
     * @throws NoSuchPaddingException 异常
     * @throws NoSuchAlgorithmException 异常
     */
    @Override
    public Cipher genCipher(String cipherType) throws NoSuchPaddingException, NoSuchAlgorithmException {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(BcProviderFactory.getInstance());
        }
        return Cipher.getInstance(cipherType);
    }

    /**
     * getMessageDigest
     *
     * @param mdType String
     * @return MessageDigest
     * @throws NoSuchAlgorithmException 异常
     */
    @Override
    public MessageDigest getMessageDigest(String mdType) throws NoSuchAlgorithmException {
        Map<String, Object> messageDigests = crypterThreadLocal.get();
        Object messageDigest = messageDigests.get(mdType);
        if (messageDigest != null && messageDigest instanceof MessageDigest) {
            return (MessageDigest) messageDigest;
        }
        messageDigest = genMessageDigest(mdType);
        messageDigests.put(mdType, messageDigest);
        return (MessageDigest) messageDigest;
    }

    /**
     * genMessageDigest
     *
     * @param mdType String
     * @return MessageDigest
     * @throws NoSuchAlgorithmException 异常
     */
    @Override
    public MessageDigest genMessageDigest(String mdType) throws NoSuchAlgorithmException {
        return MessageDigest.getInstance(mdType);
    }

    /**
     * getMac
     *
     * @param macType String
     * @return Mac
     * @throws NoSuchAlgorithmException 异常
     */
    @Override
    public Mac getMac(String macType) throws NoSuchAlgorithmException {
        Map<String, Object> messageDigests = crypterThreadLocal.get();
        Object mac = messageDigests.get(macType);
        if (mac != null && mac instanceof Mac) {
            return (Mac) mac;
        }
        mac = genMac(macType);
        messageDigests.put(macType, mac);
        return (Mac) mac;
    }

    /**
     * genMac
     *
     * @param macType String
     * @return Mac
     * @throws NoSuchAlgorithmException 异常
     */
    @Override
    public Mac genMac(String macType) throws NoSuchAlgorithmException {
        return Mac.getInstance(macType);
    }
}
