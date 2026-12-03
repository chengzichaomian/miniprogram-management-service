/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.MappHostRelationStatus;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.time.Instant;

import lombok.Data;

/**
 * 小程序与宿主APP关联信息
 *
 * @since 2023-6-7
 */

@Data
public class MappHostRelationInfo {
    /**
     * 关联关系ID（主键）
     */
    private String appHostId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 宿主APP标识
     */
    private String hostAppId;

    /**
     * 关联状态，ACTIVE:有效, INACTIVE:无效
     */
    private MappHostRelationStatus status;

    /**
     * 最后一次状态变更时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant statusTime;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * 修改时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyTime;
}
