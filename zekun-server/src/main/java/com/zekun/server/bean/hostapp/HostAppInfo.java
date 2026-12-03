/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 宿主应用关键信息
 *
 * @since 2023-06-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HostAppInfo extends HostAppBean {
    /**
     * 宿主应用下的bundle信息
     */
    private List<HostAppBundleInfo> bundles;
}
