/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.algorithm;

import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.spec.GCMParameterSpec;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
public class AESCryptoWithGcmPKCS5Padding extends AESCrypto {
    /**
     * GCM_TAG_LENGTH
     */
    private static final int GCM_TAG_LENGTH = 16;

    /**
     * GCM_IV_LENGTH
     */
    private static final int GCM_IV_LENGTH = 12;

    /**
     * Aes crypto with gcm pkcs 5 padding
     */
    public AESCryptoWithGcmPKCS5Padding() {
        super("AES/GCM/PKCS5Padding");
    }

    /**
     * Gets parameter spec *
     *
     * @param iv iv
     * @return the parameter spec
     */
    @Override
    protected AlgorithmParameterSpec getParameterSpec(byte[] iv) {
        return new GCMParameterSpec(GCM_TAG_LENGTH * Byte.SIZE, iv);
    }

    /**
     * Gets iv length *
     *
     * @return the iv length
     */
    @Override
    protected int getIvLength() {
        return GCM_IV_LENGTH;
    }
}
