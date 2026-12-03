/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿主应用信息，不包含Bundle信息，通过appId作为标识
 *
 * @since 2023-06-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HostAppInfoWithoutBundle extends HostAppBean {
    /**
     * 小程序ID
     */
    private String mappId;
}
