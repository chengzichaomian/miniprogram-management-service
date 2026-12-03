/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import lombok.Data;
import lombok.ToString;

/**
 * 配置信息bean
 *
 * @since 2022-11-22
 */
@Data
public class ConfigInfoBean {
    /**
     * 配置项
     */
    private String configName;

    /**
     * 配置值
     */
    @ToString.Exclude
    private String configValue;

    /**
     * 是否加密
     */
    @ToString.Exclude
    private int isEncrypted;

    /**
     * 配置项说明
     */
    private String description;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyTime;
}
