/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appmanage;

import com.zekun.server.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 带分页信息查询小程序详情的请求体（管理员查询某个小程序版本、成员）
 *
 * @since 2022-03-12
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class QueryAppDetailWithPaginationRequest extends ZekunPagingRequest {
    /**
     * 小程序Id
     */
    private String mappId;
}
