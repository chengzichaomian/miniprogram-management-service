/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.encryptableproperty;

import com.zekun.common.consts.ZekunConst;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyDetector;

/**
 * 找到自定义前缀的加密字段
 *
 * @since 2022-02-09
 */
public class EncryptablePropertyDetectorImp implements EncryptablePropertyDetector {
    /**
     * 加密字段判断
     *
     * @param input 输入属性
     * @return boolean boolean
     */
    @Override
    public boolean isEncrypted(String input) {
        if (input != null) {
            return input.startsWith(ZekunConst.ENCODED_PASSWORD_PRE);
        }

        return false;
    }

    /**
     * 使用时将自定义前缀去除
     *
     * @param input 输入属性
     * @return String string
     */
    @Override
    public String unwrapEncryptedValue(String input) {
        return input.substring(ZekunConst.ENCODED_PASSWORD_PRE.length());
    }
}
