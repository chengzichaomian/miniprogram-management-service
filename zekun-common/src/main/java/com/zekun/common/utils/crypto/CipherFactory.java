/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 工厂类
 *
 * @since 2023-1-22
 */
public interface CipherFactory {
    /**
     * getCipher
     *
     * @param cipherType String
     * @return Cipher
     * @throws NoSuchAlgorithmException 异常
     * @throws NoSuchPaddingException 异常
     */
    Cipher getCipher(String cipherType) throws NoSuchAlgorithmException, NoSuchPaddingException;

    /**
     * genCipher
     *
     * @param cipherType String
     * @return Cipher
     * @throws NoSuchPaddingException 异常
     * @throws NoSuchAlgorithmException 异常
     */
    Cipher genCipher(String cipherType) throws NoSuchPaddingException, NoSuchAlgorithmException;

    /**
     * getMessageDigest
     *
     * @param mdType String
     * @return MessageDigest
     * @throws NoSuchAlgorithmException 异常
     */
    MessageDigest getMessageDigest(String mdType) throws NoSuchAlgorithmException;

    /**
     * genMessageDigest
     *
     * @param mdType String
     * @return MessageDigest
     * @throws NoSuchAlgorithmException 异常
     */
    MessageDigest genMessageDigest(String mdType) throws NoSuchAlgorithmException;

    /**
     * getMac
     *
     * @param macType String
     * @return Mac
     * @throws NoSuchAlgorithmException 异常
     */
    Mac getMac(String macType) throws NoSuchAlgorithmException;

    /**
     * genMac
     *
     * @param macType String
     * @return Mac
     * @throws NoSuchAlgorithmException 异常
     */
    Mac genMac(String macType) throws NoSuchAlgorithmException;
}
