/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import lombok.Data;

/**
 * 查询子包请求体
 *
 * @since 2022-4-13
 */
@Data
public class SubPackageRequest {
    private String mappVersionId;

    private String root;
}
