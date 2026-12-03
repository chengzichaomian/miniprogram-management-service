/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement.config;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 版本启动参数关键信息
 *
 * @since 2023-10-28
 */
@Setter
@Getter
public class VersionConfigBean {
    /**
     * UUID 主键
     */
    private String id;

    /**
     * 参数名
     */
    private String configName;

    /**
     * 参数值
     */
    private String configValue;

    /**
     * 小程序版本ID
     */
    private String mappVersionId;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;
}
