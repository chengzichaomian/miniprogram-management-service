/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import java.util.List;

import com.zekun.common.pagedata.Pagination;

import lombok.Data;

/**
 * 含分页信息的小程序响应体
 *
 * @param <T>
 * @since 2022-3-1
 */

@Data
public class MiniAppResponse<T> {
    private List<T> entries;

    private Pagination pagination;

    /**
     * 无参构造器
     */
    public MiniAppResponse() {
    }

    public MiniAppResponse(List<T> entries, Pagination pagination) {
        this.entries = entries;
        this.pagination = pagination;
    }
}
