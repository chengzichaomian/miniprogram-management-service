/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.MiniAppPackage;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 小程序包 Dao
 *
 * @since 2022-03-16
 */
@Mapper
public interface PackageDao {
    /**
     * 查询小程序包
     *
     * @param mappVersionIds 版本id列表
     * @return 小程序包列表
     */
    List<MiniAppPackage> queryPackages(@Param("mappVersionIds") List<String> mappVersionIds);

    /**
     * 插入小程序包
     *
     * @param mappPkgs 包信息bean
     */
    void insertPkg(@Param("mappPkgs") List<MiniAppPackage> mappPkgs);

    /**
     * 根据版本Id、租户Id和root获取子包
     *
     * @param mappVersionId 版本Id
     * @param root root
     * @return 子包信息
     * @since 2022-4-13
     */
    MiniAppPackage querySubPkgByVersionId(@Param("mappVersionId") String mappVersionId, @Param("root") String root);

    /**
     * 根据版本Id
     *
     * @param mappVersionId 版本Id
     * @return 包信息
     * @since 2022-6-5
     */
    List<MiniAppPackage> queryPkgByVersionId(@Param("mappVersionId") String mappVersionId);

    /**
     * 根据小程序id和租户id查询包信息
     *
     * @param tenantId 租户Id
     * @param mappId 小程序Id
     * @return 包信息
     * @since 2022-6-8
     */
    List<MiniAppPackage> queryPkgByAppIdAndTenantId(@Param("tenantId") String tenantId, @Param("mappId") String mappId);
}
