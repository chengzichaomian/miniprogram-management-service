/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;

/**
 * 存储信息
 *
 * @since 2022-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StorageInfo {
    /**
     * 小程序文件ID
     */
    private String mappStorageId;

    /**
     * 文件key
     */
    @ToString.Exclude
    private String mappObjectKey;

    /**
     * 桶名称
     */
    private String bucketName;

    /**
     * 资源地址
     */
    private String objectUrl;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;
}
