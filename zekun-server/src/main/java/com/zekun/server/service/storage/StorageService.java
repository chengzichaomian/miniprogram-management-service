/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage;

import com.zekun.server.bean.hostapp.miniappmanagement.PreSignedUploadInfo;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 存储服务
 *
 * @since 2022-06-06
 */
public interface StorageService {
    /**
     * 插入小程序包的存储信息
     *
     * @param storageInfos 存储信息bean
     */
    void insert(List<StorageInfo> storageInfos);

    /**
     * 更新小程序包的存储信息
     *
     * @param storageInfo 存储信息bean
     */
    void update(StorageInfo storageInfo);

    /**
     * 根据id查询
     *
     * @param mappStorageId 存储Id
     * @return 文件存储信息
     * @since 2022-6-5
     */
    StorageInfo queryById(String mappStorageId);

    /**
     * 批量查询存储信息
     *
     * @param mappStorageIds 存储id列表
     * @return 存储信息
     */
    List<StorageInfo> queryByIds(List<String> mappStorageIds);

    /**
     * 根据id删除数据
     *
     * @param mappStorageIds 存储Id
     * @since 2022-6-5
     */
    void deleteById(List<String> mappStorageIds);

    /**
     * 根据storageId删除文件
     *
     * @param mappStorageIds 存储id列表
     * @param expirationPeriod 过期天数
     * @return objectKeys
     * @since 2022-6-8
     */
    List<String> deleteFiles(List<String> mappStorageIds, int expirationPeriod);

    /**
     * 上传文件
     *
     * @param file 上传的文件
     * @param directory 上传存储的目录
     * @return StorageInfo 上传结果信息
     * @throws IOException IO异常
     */
    StorageInfo upload(File file, String directory) throws IOException;

    /**
     * 根据key删除文件
     *
     * @param objectKeys keys
     * @param expirationPeriod 过期天数
     * @since 2022-6-8
     */
    void deleteFilesByKeys(List<String> objectKeys, int expirationPeriod);

    /**
     * 组装地址
     *
     * @param objectKey 文件的key
     * @return 组装后的地址
     */
    String assemblyAddress(String objectKey);

    /**
     * 获取临时上传所需的信息
     *
     * @param fileName 文件名
     * @return PreSignedUploadInfo 用于临时上传的数据
     */
    PreSignedUploadInfo getTempUploadUrl(String fileName);
}
