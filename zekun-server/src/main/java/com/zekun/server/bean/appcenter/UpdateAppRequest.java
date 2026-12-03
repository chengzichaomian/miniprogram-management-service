/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import com.zekun.server.service.storage.StorageInfo;
import lombok.Data;

/**
 * 更新小程序应用信息的请求体
 *
 * @since 2022-03-08
 */

@Data
public class UpdateAppRequest {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序名称
     */
    private String mappName;

    /**
     * 小程序描述
     */
    private String mappDesc;

    /**
     * 小程序logo存储信息
     */
    private StorageInfo storageInfo;
}
