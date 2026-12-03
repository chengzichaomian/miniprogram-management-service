/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import lombok.extern.slf4j.Slf4j;

/**
 * 打印堆栈工具类
 *
 * @since 2022-07-15
 */
@Slf4j
public class PrintStackTrace {
    /**
     * 打印堆栈方法
     *
     * @param e Throwable
     */
    public static void printCallList(Throwable e) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement st : e.getStackTrace()) {
            sb.append("\tat " + st.toString());
            sb.append(System.lineSeparator());
        }
        log.error("Write log error{}", sb);
    }
}
