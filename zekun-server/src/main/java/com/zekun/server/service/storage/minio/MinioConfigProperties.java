/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage.minio;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;
import lombok.ToString;

/**
 * minio 存储配置
 *
 * @since 2022-10-10
 */
@Component
@ConfigurationProperties(prefix = "zekun.upload.storage.minio")
@Data
public class MinioConfigProperties {
    /**
     * endpoint
     */
    private String endpoint;

    /**
     * ak
     */
    @ToString.Exclude
    private String ak;

    /**
     * sk
     */
    @ToString.Exclude
    private String sk;

    /**
     * bucketName
     */
    private String bucketName;

    /**
     * Get endpoint
     *
     * @return the endpoint
     */
    public String getEndpoint() {
        return endpoint;
    }

    /**
     * Get ak
     *
     * @return the ak
     */
    public String getAk() {
        return ak;
    }

    /**
     * Get sk
     *
     * @return the sk
     */
    public String getSk() {
        return sk;
    }

    /**
     * Get bucketName
     *
     * @return the bucketName
     */
    public String getBucketName() {
        return bucketName;
    }
}
