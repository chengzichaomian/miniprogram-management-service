/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis;

/**
 * known cache names
 *
 * @since 2023-07-28
 */
public enum RedisCacheEnum {
    /**
     * cache for catalog client credentials
     */
    TRIAL_VALID_TIMESTAMP("TrialValidTimestamp", 10 * 60, false),

    /**
     * Qr code valid timestamp redis cache enum.
     */
    QR_CODE_VALID_TIMESTAMP("QrCodeValidTimestamp", 10 * 60, false),

    /**
     * cache for big pkg upload
     */
    FILE_UPLOAD_PROGRESS("FileUploadProgress", 10 * 60, false);

    /**
     * cache name
     */
    private final String name;

    /**
     * cache ttl
     */
    private final long ttl;

    /**
     * whether keep alive or not, if true, would refresh cache ttl after read
     */
    private final boolean keepAlive;

    RedisCacheEnum(String name, long ttl, boolean keepAlive) {
        this.name = name;
        this.ttl = ttl;
        this.keepAlive = keepAlive;
    }

    /**
     * return current cache name
     *
     * @return cache name
     */
    public String getName() {
        return name;
    }

    /**
     * return cache ttl
     *
     * @return ttl in seconds
     */
    public long ttl() {
        return ttl;
    }

    /**
     * whether keep alive or not
     *
     * @return true or false
     */
    public boolean keepAlive() {
        return keepAlive;
    }
}
