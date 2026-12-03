/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Data;

/**
 * 更新小程序关联的宿主应用
 *
 * @since 2024-1-10
 */

@Data
public class UpdateHostAppRequest {

    private String mappId;

    private String hostAppIds;
}
