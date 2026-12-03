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

import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;

/**
 * Lettuce单节点字符串存储实现
 *
 * @since 2023-08-09
 */
@Component(ZekunConst.REDIS_SINGLE)
@ConditionalOnExpression(ZekunConst.SINGLE_CONDITION)
public class LettuceSingleStringTemplate implements LettuceStringTemplateInterface {

    @Autowired
    @Qualifier("singleRedisConnection")
    private StatefulRedisConnection<String, String> singleConnection;

    private RedisCommands<String, String> redisCommands;

    private RedisCommands<String, String> getRedisCommands() {
        if (this.redisCommands != null) {
            return this.redisCommands;
        }
        this.redisCommands = singleConnection.sync();
        return this.redisCommands;
    }

    @Override
    public String get(String key) {
        return this.getRedisCommands().get(key);
    }

    @Override
    public Boolean expire(String key, long ttl) {
        return this.getRedisCommands().expire(key, ttl);
    }

    @Override
    public void set(String key, String value, long ttl) {
        this.getRedisCommands().setex(key, ttl, value);
    }

    @Override
    public Boolean delete(String key) {
        Long result = this.getRedisCommands().unlink(key);
        return result != null && result.intValue() == 1;
    }
}
