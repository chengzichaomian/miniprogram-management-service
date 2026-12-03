/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import lombok.Data;

/**
 * 更新小程序应用信息的请求体
 *
 * @since 2022-03-28
 */
@Data
public class ChangeSuspendStatusRequest {
    private String mappId;

    private Integer suspendService;
}
