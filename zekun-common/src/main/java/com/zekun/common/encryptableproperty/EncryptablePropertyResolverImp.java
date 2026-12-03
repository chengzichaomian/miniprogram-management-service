/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.encryptableproperty;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.utils.crypto.tool.CryptoTool;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyResolver;

/**
 * 解密
 *
 * @since 2022-02-09
 */
public class EncryptablePropertyResolverImp implements EncryptablePropertyResolver {
    /**
     * Resolve property value string
     *
     * @param input input
     * @return the string
     */
    @Override
    public String resolvePropertyValue(String input) {
        if (input != null && input.startsWith(ZekunConst.ENCODED_PASSWORD_PRE)) {
            String encodeValue = input.substring(ZekunConst.ENCODED_PASSWORD_PRE.length());
            return CryptoTool.decrypt(encodeValue);
        }
        return "";
    }
}
