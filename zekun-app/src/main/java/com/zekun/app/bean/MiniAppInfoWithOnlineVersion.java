/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

/**
 * 小程序信息(带线上版本号)
 *
 * @since 2023-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MiniAppInfoWithOnlineVersion extends MiniAppInfo {
    /**
     * 小程序简称
     */
    private String mappSlogan;

    /**
     * 小程序服务区域类型
     */
    private String serviceRegionType;

    /**
     * 线上版本号
     */
    private String version;

    /**
     * 最后一次状态变更时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant statusTime;
}
