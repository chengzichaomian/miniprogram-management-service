/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.encryptableproperty;

import org.springframework.core.env.PropertySource;

import com.zekun.common.consts.ZekunConst;
import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyFilter;

/**
 * 解密
 *
 * @since 2022-02-09
 */
public class EncryptablePropertyFilterImp implements EncryptablePropertyFilter {
    /**
     * 加密字段判断
     *
     * @param propertySource propertySource
     * @param str 配置字段
     * @return result
     */
    @Override
    public boolean shouldInclude(PropertySource<?> propertySource, String str) {
        return ZekunConst.ENCODED_PASSWORD.contains(str);
    }
}
