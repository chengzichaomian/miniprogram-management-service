/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import java.util.List;

import com.zekun.server.service.storage.StorageInfo;

import lombok.Getter;
import lombok.Setter;

/**
 * 创建宿主应用的请求体
 *
 * @since 2023-06-08
 */
@Setter
@Getter
public class CreateHostAppRequest extends HostAppBean {

    /**
     * ios平台的 bundleId
     */
    private String iosBundleId;

    /**
     * Android平台的 bundleId
     */
    private String androidBundleId;

    /**
     * iosBundleInfo
     */
    private List<HostAppBundleInfo> iosBundleInfo;

    /**
     * androidBundleInfo
     */
    private List<HostAppBundleInfo> androidBundleInfo;

    /**
     * 宿主应用存储Id
     */
    private StorageInfo storageInfo;
}
