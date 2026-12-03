/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.pagedata;

import lombok.Data;

/**
 * 分页信息
 *
 * @since 2022-3-1
 */
@Data
public class Pagination {
    // 第几页
    private Integer page;

    // 每页大小
    private Integer pageSize;

    // 总数
    private Integer entryCount;

    /**
     * 无参分页构造器
     */
    public Pagination() {
    }

    public Pagination(Integer page, Integer pageSize, Integer entryCount) {
        this.page = page;
        this.pageSize = pageSize;
        this.entryCount = entryCount;
    }
}
