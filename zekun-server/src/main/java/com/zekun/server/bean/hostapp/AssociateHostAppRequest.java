/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * 租户关联宿主应用的请求体
 *
 * @since 2023-06-16
 */
@Setter
@Getter
public class AssociateHostAppRequest {
    /**
     * 宿主应用ID列表
     */
    private List<String> hostAppIds;
}
