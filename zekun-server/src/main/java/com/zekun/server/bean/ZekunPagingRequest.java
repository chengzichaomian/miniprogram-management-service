/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import lombok.Data;

/**
 * 请求分页信息基类
 *
 * @since 2022-3-7
 */

@Data
public class ZekunPagingRequest {
    private int page;

    private int pageSize;
}
