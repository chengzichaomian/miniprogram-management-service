/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.compat.sensitive;

/**
 * 敏感信息脱敏工具。
 *
 * <p>用于接口返回前对邮箱、手机号等做掩码处理，保留可辨识特征的同时避免明文外泄。
 * 规则遵循常见脱敏约定：
 * <ul>
 *   <li>邮箱：保留首字符与域名，例如 {@code z***@example.com}；</li>
 *   <li>手机号：保留前 3 后 4，例如 {@code 138****5678}；</li>
 *   <li>其他：保留前后各 1/4，中间以星号替代。</li>
 * </ul>
 *
 * @since 2024-01-20
 */
public final class DataMasking {
    private static final char MASK = '*';

    private static final int PHONE_KEEP_PREFIX = 3;

    private static final int PHONE_KEEP_SUFFIX = 4;

    private DataMasking() {
    }

    /**
     * 按数据类型脱敏。
     *
     * @param type  数据类型，支持 email / phone，其余走默认规则
     * @param value 原始值
     * @return 脱敏后的值
     */
    public static String mask(String type, String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if ("email".equalsIgnoreCase(type)) {
            return maskEmail(value);
        }
        if ("phone".equalsIgnoreCase(type)) {
            return maskPhone(value);
        }
        return maskDefault(value);
    }

    private static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) {
            return maskDefault(email);
        }
        String local = email.substring(0, at);
        String domain = email.substring(at);
        if (local.length() == 1) {
            return MASK + domain;
        }
        return local.charAt(0) + repeat(MASK, Math.min(local.length() - 1, 3)) + domain;
    }

    private static String maskPhone(String phone) {
        int len = phone.length();
        if (len <= PHONE_KEEP_PREFIX + PHONE_KEEP_SUFFIX) {
            return maskDefault(phone);
        }
        return phone.substring(0, PHONE_KEEP_PREFIX)
                + repeat(MASK, len - PHONE_KEEP_PREFIX - PHONE_KEEP_SUFFIX)
                + phone.substring(len - PHONE_KEEP_SUFFIX);
    }

    private static String maskDefault(String value) {
        int len = value.length();
        if (len <= 2) {
            return repeat(MASK, len);
        }
        int keep = Math.max(1, len / 4);
        return value.substring(0, keep) + repeat(MASK, len - keep * 2) + value.substring(len - keep);
    }

    private static String repeat(char c, int times) {
        if (times <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
