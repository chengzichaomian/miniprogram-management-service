/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.server.bean.hostapp.miniappmanagement.PreSignedUploadInfo;
import com.zekun.server.service.storage.StorageContext;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.mapper.StorageInfoDao;
import com.zekun.server.service.storage.StorageService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 存储信息记录实现
 *
 * @since 2022-06-06
 */
@Service
@Slf4j
public class StorageServiceImpl implements StorageService {

    @Autowired
    private StorageContext storageContext;

    @Autowired
    StorageInfoDao storageInfoDao;

    /**
     * 插入小程序包的存储信息
     *
     * @param storageInfos 存储信息bean
     */
    @Override
    public void insert(List<StorageInfo> storageInfos) {
        if (storageInfos == null || storageInfos.size() == 0) {
            return;
        }
        storageInfoDao.insertStorageInfo(storageInfos);
    }

    /**
     * 更新小程序包的存储信息
     *
     * @param storageInfo 存储信息bean
     */
    @Override
    public void update(StorageInfo storageInfo) {
        storageInfoDao.updateStorageInfo(storageInfo);
    }

    /**
     * 根据id查询
     *
     * @param mappStorageId 存储Id
     * @return 文件存储信息
     * @since 2022-6-5
     */
    @Override
    public StorageInfo queryById(String mappStorageId) {
        return storageInfoDao.queryById(mappStorageId);
    }

    /**
     * 批量查询存储信息
     *
     * @param mappStorageIds 存储id列表
     * @return 存储信息
     */
    @Override
    public List<StorageInfo> queryByIds(List<String> mappStorageIds) {
        return storageInfoDao.queryByIds(mappStorageIds);
    }

    /**
     * 根据id删除
     *
     * @param mappStorageIds 存储Id
     * @since 2022-6-5
     */
    @Override
    public void deleteById(List<String> mappStorageIds) {
        if (mappStorageIds == null || mappStorageIds.size() == 0) {
            return;
        }
        storageInfoDao.deleteById(mappStorageIds);
    }

    /**
     * 删除包文件
     *
     * @param mappStorageIds 文件存储id列表
     * @param expirationPeriod 过期天数
     * @return objectKeys
     */
    @Override
    public List<String> deleteFiles(List<String> mappStorageIds, int expirationPeriod) {
        if (mappStorageIds == null || mappStorageIds.size() == 0) {
            return Collections.emptyList();
        }

        List<StorageInfo> storageInfos = queryByIds(mappStorageIds);
        List<String> objectKeys = new ArrayList<>(storageInfos.size());
        for (StorageInfo storageInfo : storageInfos) {
            log.warn("Try to delete " + storageInfo.getMappObjectKey());
            objectKeys.add(storageInfo.getMappObjectKey());
        }
        deleteFilesByKeys(objectKeys, expirationPeriod);
        return objectKeys;
    }

    /**
     * 上传文件
     *
     * @param file 上传的文件
     * @param directory 上传存储的目录
     * @return StorageInfo 存储信息
     * @throws IOException IO异常
     */
    @Override
    public StorageInfo upload(File file, String directory) throws IOException {
        return storageContext.upload(file, directory);
    }

    /**
     * 根据key删除文件
     *
     * @param objectKeys keys
     * @param expirationPeriod 过期天数
     * @since 2022-6-8
     */
    @Override
    public void deleteFilesByKeys(List<String> objectKeys, int expirationPeriod) {
        storageContext.delete(objectKeys, expirationPeriod);
    }

    /**
     * 组装地址
     *
     * @param objectKey 文件的key
     * @return 组装后的地址
     */
    @Override
    public String assemblyAddress(String objectKey) {
        return storageContext.getObjectUrl(objectKey);
    }

    /**
     * 获取临时上传所需的信息
     *
     * @param fileName 文件名
     * @return PreSignedUploadInfo 用于临时上传的数据
     */
    @Override
    public PreSignedUploadInfo getTempUploadUrl(String fileName) {
        return storageContext.getTempUploadUrl(fileName);
    }
}
