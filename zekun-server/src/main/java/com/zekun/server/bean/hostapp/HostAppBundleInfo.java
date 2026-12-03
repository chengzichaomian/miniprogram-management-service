/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */
package com.zekun.server.bean.hostapp;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import lombok.Data;

import java.time.Instant;

/**
 * 宿主应用的Bundle信息
 *
 * @since 2023-06-08
 */
@Data
public class HostAppBundleInfo {
    /**
     * UUID 主键
     */
    private String id;


    /**
     * bundle Id
     */
    private String bundleId;

    /**
     * 对应平台
     */
    private String platform;

    /**
     * 宿主应用ID
     */
    private String hostAppId;


    /**
     * 宿主标识
     */
    private String thirdPartyId;

    /**
     * BUNDLE状态:  ENABLED:已启用  DISABLED:未启用
     */
    private String status;

    /**
     * 最后一次状态变更时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant statusTime;

    /**
     * 修改时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyTime;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;
}

