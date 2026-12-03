/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * transId工具类
 *
 * @since 2023-01-12
 */
public class TransIdUtils {
    /**
     * 生成唯一的ID
     *
     * @param length length
     * @return String
     */
    public static String getUUID(int length) {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmssSSS");

        UUID uuid = UUID.randomUUID();

        StringBuilder sb = new StringBuilder();

        sb.append(format.format(new Date()));
        String uid = uuid.toString().replace("-", "").toUpperCase(Locale.getDefault());
        sb.append(uid);
        return sb.substring(0, length);
    }
}
