/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * IO工具类
 *
 * @since 2023-1-22
 */
public class IOUtil {
    /**
     * 关闭流
     *
     * @param closeable Closeable
     */
    public static void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                ;
            }
        }
    }

    /**
     * 关闭输入流
     *
     * @param is 输入流
     */
    public static void closeQuietly(InputStream is) {
        closeQuietly((Closeable) is);
    }

    /**
     * 关闭输出流
     *
     * @param os 输出流
     */
    public static void closeQuietly(OutputStream os) {
        closeQuietly((Closeable) os);
    }
}
