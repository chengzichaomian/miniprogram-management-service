/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */
package com.zekun.server.bean.hostapp;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.time.Instant;

import lombok.Data;

/**
 * 租户和宿主应用关联信息
 *
 * @since 2023-06-16
 */
@Data
public class HostAppAssociationInfo {
    /**
     * UUID 主键
     */
    private String id;

    /**
     * tenant Id
     */
    private String tenantId;

    /**
     * 宿主应用ID
     */
    private String hostAppId;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;
}
