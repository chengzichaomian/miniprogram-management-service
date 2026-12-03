/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import lombok.Data;

/**
 * 数据表映射对象
 *
 * @since 2022-06-08
 */
@Data
public class UpdateAppBean {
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
     * 小程序logo存储的storageId
     */
    private String storageId;
}
