/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 查询上线或曾上线小程序的请求体
 *
 * @since 2023-10-12
 */
@Setter
@Getter
public class OnlinedAppListRequest {
    /**
     * 宿主应用ID列表
     */
    private List<String> hostAppIds;
}
