/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file.dto;

import java.util.List;

import lombok.Data;

/**
 * 包配置属性
 *
 * @since 2022-4-12
 */
@Data
public class MiniPkgProfile {
    MiniPkgProfileItem mainPackage;

    List<MiniPkgProfileItem> subPackages;
}
