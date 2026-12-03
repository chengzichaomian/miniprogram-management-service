/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import java.util.List;

import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.mapper.PackageDao;
import com.zekun.server.service.MiniAppPackageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * MiniAppPackageServiceImpl
 *
 * @author Zekun
 * @since 2022-03-16
 */
@Service
public class MiniAppPackageServiceImpl implements MiniAppPackageService {
    @Autowired
    private PackageDao miniAppPackageDao;

    @Override
    public void create(List<MiniAppPackage> miniappPackages) {
        miniAppPackageDao.insertPkg(miniappPackages);
    }
}
