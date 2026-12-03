/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.service.storage.StorageInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 存储信息DAO
 *
 * @since 2022-06-06
 */
@Mapper
public interface StorageInfoDao {
    /**
     * 插入小程序包的存储信息
     *
     * @param storageInfos 存储信息bean
     */
    void insertStorageInfo(@Param("storageInfos") List<StorageInfo> storageInfos);

    /**
     * 更新小程序包的存储信息
     *
     * @param storageInfo 存储信息bean
     */
    void updateStorageInfo(@Param("storageInfo") StorageInfo storageInfo);

    /**
     * 根据id查询
     *
     * @param mappStorageId 存储Id
     * @return 文件存储信息
     * @since 2022-6-5
     */
    StorageInfo queryById(@Param("mappStorageId") String mappStorageId);

    /**
     * 根据id查询
     *
     * @param mappStorageIds 存储Id
     * @return 文件存储信息
     * @since 2022-6-5
     */
    List<StorageInfo> queryByIds(@Param("mappStorageIds") List<String> mappStorageIds);

    /**
     * 根据id删除
     *
     * @param mappStorageIds 存储Id
     * @return 文件存储信息
     * @since 2022-6-5
     */
    void deleteById(@Param("mappStorageIds") List<String> mappStorageIds);
}
