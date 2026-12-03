/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Getter;
import lombok.Setter;

/**
 * 删除宿主的请求体
 *
 * @since 2024-01-08
 */
@Setter
@Getter
public class DeleteHostAppRequest {
    /**
     * 宿主应用ID
     */
    private String hostAppId;
}
