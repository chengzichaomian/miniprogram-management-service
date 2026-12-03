/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis;

/**
 * Lettuce字符串存储接口
 *
 * @since 2023-08-09
 */
public interface LettuceStringTemplateInterface {
    /**
     * 获取存储值
     *
     * @param key 存储键
     * @return 存储值
     * @since 2023-08-09
     */
    String get(String key);

    /**
     * 设置存储过期时间
     *
     * @param key 存储键
     * @param ttl 有效时长（秒）
     * @return 是否成功
     * @since 2023-08-09
     */
    Boolean expire(String key, long ttl);

    /**
     * 存储值
     *
     * @param key 存储键
     * @param value 存储值
     * @param ttl 有效时长（秒）
     * @since 2023-08-09
     */
    void set(String key, String value, long ttl);

    /**
     * 删除存储
     *
     * @param key 存储键
     * @return 是否成功
     * @since 2023-08-09
     */
    Boolean delete(String key);
}
