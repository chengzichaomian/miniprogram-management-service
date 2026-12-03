/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import java.util.List;

import com.zekun.server.bean.MiniAppPackage;

/**
 * 包管理服务
 *
 * @author Zekun
 * @since 2022-03-16
 */
public interface MiniAppPackageService {
    /**
     * 创建小程序包
     *
     * @param miniappPackages miniappPackages
     */
    void create(List<MiniAppPackage> miniappPackages);
}
