/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.redis.configuration.LettuceConfiguration;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import lombok.extern.slf4j.Slf4j;

/**
 * Redis Manager
 *
 * @since 2023-07-28
 */
@Component
@Slf4j
public class RedisCacheManager {

    @Autowired
    private Map<String, LettuceStringTemplateInterface> stringTemplateMap;

    @Autowired
    private LettuceConfiguration lettuceConfiguration;

    private LettuceStringTemplateInterface getRedisTemplate() {
        return stringTemplateMap.get(lettuceConfiguration.getCurrentMode());
    }

    /**
     * add or update cache with custom ttl
     *
     * @param cache  which cache to add or update
     * @param rawKey raw cache key
     * @param value  cache value
     * @param ttl    custom time to live in seconds
     */
    public void set(RedisCacheEnum cache, String rawKey, String value, long ttl) {
        if (cache == null) {
            log.error("Set cache item failed, cache is not specified.");
            return;
        }

        String key = keyBuilder(cache, rawKey);
        if (StringUtils.isBlank(value)) {
            log.warn("Ignore cache empty value, key: " + key);
            return;
        }

        try {
            this.getRedisTemplate().set(key, value, ttl);
        } catch (Exception e) {
            log.error("Set operation error, Exception", e);
        }
    }

    /**
     * get cache value
     *
     * @param cache  which cache to add or update
     * @param rawKey raw cache key
     * @param ttl    custom time to live in seconds
     * @return cache item value
     */
    public String get(RedisCacheEnum cache, String rawKey, long ttl) {
        if (cache == null) {
            log.error("Get cache item failed, cache is not specified.");
            return null;
        }

        String key = keyBuilder(cache, rawKey);
        String value;
        try {
            value = this.getRedisTemplate().get(key);
        } catch (Exception e) {
            log.error("Get operation error, Exception", e);
            return null;
        }

        if (value != null) {
            if (cache.keepAlive()) {
                this.getRedisTemplate().expire(key, ttl);
            }
            return value;
        }

        // cache miss
        return null;
    }

    /**
     * evict specified cache by key
     *
     * @param cache    cache to clear, required
     * @param rawKey   raw cache key, required
     */
    public void evict(RedisCacheEnum cache, String rawKey) {
        if (cache == null) {
            log.error("Evict cache failed, cache is not specified.");
            return;
        }

        if (StringUtils.isBlank(rawKey)) {
            log.error("Evict cache failed, cache key is not specified.");
            return;
        }

        log.info("Evict cache, raw key: " + rawKey);

        String key = keyBuilder(cache, rawKey);
        try {
            if (Boolean.TRUE.equals(this.getRedisTemplate().delete(key))) {
                log.info("Evict cache successfully, key: " + key);
            } else {
                log.error("Evict cache failed, key: " + key);
            }
        } catch (Exception e) {
            log.error("Evict operation error, Exception", e);
        }
    }

    private String keyBuilder(RedisCacheEnum cache, String rawKey) {
        String keyPrefix = "ZEKUN";
        return String.join(ZekunConst.COLON, keyPrefix, cache.getName(), rawKey);
    }
}
