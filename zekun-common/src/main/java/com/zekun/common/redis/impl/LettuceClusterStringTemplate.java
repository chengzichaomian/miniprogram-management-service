/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis.impl;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.redis.LettuceStringTemplateInterface;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.lettuce.core.cluster.api.sync.RedisAdvancedClusterCommands;

/**
 * Lettuce集群模式字符串存储实现
 *
 * @since 2023-08-09
 */
@Component(ZekunConst.REDIS_CLUSTER)
@ConditionalOnExpression(ZekunConst.CLUSTER_CONDITION)
public class LettuceClusterStringTemplate implements LettuceStringTemplateInterface {

    @Autowired
    @Qualifier("clusterRedisConnection")
    private StatefulRedisClusterConnection<String, String> clusterConnection;

    private RedisAdvancedClusterCommands<String, String> clusterCommands;

    private RedisAdvancedClusterCommands<String, String> getClusterCommands() {
        if (this.clusterCommands != null) {
            return this.clusterCommands;
        }
        this.clusterCommands = clusterConnection.sync();
        return this.clusterCommands;
    }

    @Override
    public String get(String key) {
        return this.getClusterCommands().get(key);
    }

    @Override
    public Boolean expire(String key, long ttl) {
        return this.getClusterCommands().expire(key, ttl);
    }

    @Override
    public void set(String key, String value, long ttl) {
        this.getClusterCommands().setex(key, ttl, value);
    }

    @Override
    public Boolean delete(String key) {
        Long result = this.getClusterCommands().unlink(key);
        return result != null && result.intValue() == 1;
    }
}
