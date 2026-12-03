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

import io.lettuce.core.api.sync.RedisCommands;
import io.lettuce.core.masterreplica.StatefulRedisMasterReplicaConnection;

/**
 * Lettuce哨兵模式字符串存储实现
 *
 * @since 2023-08-09
 */
@Component(ZekunConst.REDIS_SENTINEL)
@ConditionalOnExpression(ZekunConst.SENTINEL_CONDITION)
public class LettuceSentinelStringTemplate implements LettuceStringTemplateInterface {

    @Autowired
    @Qualifier("sentinelRedisConnection")
    private StatefulRedisMasterReplicaConnection<String, String> sentinelConnection;

    private RedisCommands<String, String> sentinelCommands;

    private RedisCommands<String, String> getSentinelCommands() {
        if (this.sentinelCommands != null) {
            return this.sentinelCommands;
        }
        this.sentinelCommands = sentinelConnection.sync();
        return this.sentinelCommands;
    }

    @Override
    public String get(String key) {
        return this.getSentinelCommands().get(key);
    }

    @Override
    public Boolean expire(String key, long ttl) {
        return this.getSentinelCommands().expire(key, ttl);
    }

    @Override
    public void set(String key, String value, long ttl) {
        this.getSentinelCommands().setex(key, ttl, value);
    }

    @Override
    public Boolean delete(String key) {
        Long result = this.getSentinelCommands().unlink(key);
        return result != null && result.intValue() == 1;
    }
}
