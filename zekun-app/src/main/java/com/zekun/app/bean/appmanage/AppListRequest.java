/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.appmanage;

import com.zekun.app.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 超管查询所有账号下的应用请求体
 *
 * @since 2022-3-1
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class AppListRequest extends ZekunPagingRequest {
    private String mappName;

    private String status;

    private String searchValue;

    private String accountId;
}
