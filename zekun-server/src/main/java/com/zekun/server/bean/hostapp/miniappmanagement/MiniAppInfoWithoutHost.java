/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import com.zekun.server.bean.MiniApp;
import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.service.storage.StorageInfo;

import lombok.Getter;
import lombok.Setter;

/**
 * sdk接口查询小程序信息返回的接口
 *
 * @since 2024-01-16
 */

@Setter
@Getter
public class MiniAppInfoWithoutHost extends MiniApp {
    /**
     * 小程序LOGO
     */
    private String mappLogo;

    /**
     * logo存储信息
     */
    private StorageInfo storageInfo;

    /**
     * 当前线上版本
     */
    private String version;

    /**
     * 小程序包信息
     */
    private MiniAppPackage packageInfo;

    /**
     * 小程序ownerName
     */
    private String ownerName;
}
