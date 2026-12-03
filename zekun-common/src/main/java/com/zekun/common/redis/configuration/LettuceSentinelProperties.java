/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis.configuration;

import lombok.Data;

/**
 * Lettuce哨兵配置类
 *
 * @since 2023-08-09
 */
@Data
public class LettuceSentinelProperties {
    private String masterId;
}
