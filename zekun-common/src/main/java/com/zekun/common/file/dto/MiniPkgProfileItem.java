/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file.dto;

import lombok.Data;

/**
 * pkg.json属性配置
 *
 * @since 2022-4-12
 */
@Data
public class MiniPkgProfileItem {
    private String packageName;

    private String root;

    private int size;

    private int pkgType;
}
