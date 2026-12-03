/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿主应用的Bundle信息请求体
 *
 * @since 2023-06-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateBundleInfoRequest extends BundleInfoRequest {
    /**
     * id 主键-UUID
     */
    private String id;
}
