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
 * Lettuce主从模式字符串存储实现
 *
 * @since 2023-08-09
 */
@Component(ZekunConst.REDIS_REPLICA)
@ConditionalOnExpression(ZekunConst.REPLICA_CONDITION)
public class LettuceReplicaStringTemplate implements LettuceStringTemplateInterface {

    @Autowired
    @Qualifier("replicaRedisConnection")
    private StatefulRedisMasterReplicaConnection<String, String> replicaConnection;

    private RedisCommands<String, String> replicaCommands;

    private RedisCommands<String, String> getReplicaCommands() {
        if (this.replicaCommands != null) {
            return this.replicaCommands;
        }
        this.replicaCommands = replicaConnection.sync();
        return this.replicaCommands;
    }

    @Override
    public String get(String key) {
        return this.getReplicaCommands().get(key);
    }

    @Override
    public Boolean expire(String key, long ttl) {
        return this.getReplicaCommands().expire(key, ttl);
    }

    @Override
    public void set(String key, String value, long ttl) {
        this.getReplicaCommands().setex(key, ttl, value);
    }

    @Override
    public Boolean delete(String key) {
        Long result = this.getReplicaCommands().unlink(key);
        return result != null && result.intValue() == 1;
    }
}
