/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import com.zekun.server.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用中心-获取开发者账号下所有小程序请求体
 *
 * @since 2022-3-1
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppListRequest extends ZekunPagingRequest {
    private String mappName;
    private Integer endPoint;
}
