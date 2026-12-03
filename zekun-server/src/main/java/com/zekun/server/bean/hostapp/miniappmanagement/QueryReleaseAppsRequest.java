/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import com.zekun.server.bean.appcenter.AppListRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 条件获取已上线小程序的请求体
 *
 * @since 2022-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class QueryReleaseAppsRequest extends AppListRequest {
}
