/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.pagedata;

/**
 * 字符串处理
 *
 * @since 2023-8-1
 */
public class StringUtil {
    /**
     * 无参处理
     *
     * @since 2023-8-1
     */
    public StringUtil() {
    }

    /**
     * 字符串非空判断公共类
     *
     * @param str 字符串
     * @return boolean true字符串为空
     * @since 2023-8-1
     */
    public static boolean isEmpty(String str) {
        return str == null || str.length() == 0;
    }
}