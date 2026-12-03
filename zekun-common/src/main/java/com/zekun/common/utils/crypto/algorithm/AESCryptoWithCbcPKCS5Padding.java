/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.algorithm;

import com.zekun.common.utils.crypto.CryptoException;

import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.spec.IvParameterSpec;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
public class AESCryptoWithCbcPKCS5Padding extends AESCrypto {
    /**
     * CBC_IV_LENGTH
     */
    private static final int CBC_IV_LENGTH = 16;

    /**
     * Aes crypto with cbc pkcs 5 padding
     */
    public AESCryptoWithCbcPKCS5Padding() {
        super("AES/CBC/PKCS5Padding");
    }

    /**
     * Gets parameter spec *
     *
     * @param iv iv
     * @return the parameter spec
     */
    @Override
    protected AlgorithmParameterSpec getParameterSpec(byte[] iv) {
        return new IvParameterSpec(iv);
    }

    /**
     * Gets iv length *
     *
     * @return the iv length
     */
    @Override
    protected int getIvLength() {
        return CBC_IV_LENGTH;
    }

    /**
     * Encrypt data byte [ ]
     *
     * @param plainText plain text
     * @param key       key
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    @Override
    public byte[] encryptData(String plainText, byte[] key) throws CryptoException {
        throw new CryptoException("not support");
    }

    /**
     * Encrypt data byte [ ]
     *
     * @param plainTextBytes plain text bytes
     * @param key            key
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    @Override
    public byte[] encryptData(byte[] plainTextBytes, byte[] key) throws CryptoException {
        throw new CryptoException("not support");
    }
}
