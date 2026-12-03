/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.log.collector;

/**
 * 收集器
 *
 * @since 2023-01-12
 */
public interface Collector<T> {
    /**
     * 采集方法
     *
     * @param data 采集数据
     */
    void collect(T data);
}
