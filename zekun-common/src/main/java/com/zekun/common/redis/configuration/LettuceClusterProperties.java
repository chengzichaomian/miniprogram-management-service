/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis.configuration;

import java.util.List;

import lombok.Data;

/**
 * Lettuce集群配置类
 *
 * @since 2023-08-09
 */
@Data
public class LettuceClusterProperties {
    private List<String> nodes;
}
