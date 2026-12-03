/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

/**
 * Lettuce配置类
 *
 * @since 2023-08-09
 */
@Data
@ConfigurationProperties(prefix = "zekun.redis")
public class LettuceProperties  {

    private String host;

    private Integer port;

    private String password;

    private LettuceReplicaProperties replica;

    private LettuceSentinelProperties sentinel;

    private LettuceClusterProperties cluster;
}
