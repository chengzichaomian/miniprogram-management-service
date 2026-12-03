/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage;

import com.zekun.server.bean.hostapp.miniappmanagement.PreSignedUploadInfo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 应用上下文类
 *
 * @since 2022-06-17
 */
@Service
@Slf4j
public class StorageContext {
    @Value("${zekun.upload.storage.mode:minio}")
    private String storageMode;

    @Autowired
    private Map<String, StorageStrategy> storageStrategyMap;

    /**
     * 上传文件
     *
     * @param file 上传的文件
     * @param directory 上传存储的目录
     * @return StorageInfo 存储信息
     * @throws IOException 异常
     */
    public StorageInfo upload(File file, String directory) throws IOException {
        return this.storageStrategyMap.get(storageMode).upload(file, directory);
    }

    /**
     * 删除文件列表
     *
     * @param objectKeys 删除对象的key列表
     * @param expirationPeriod 过期天数
     */
    public void delete(List<String> objectKeys, int expirationPeriod) {
        this.storageStrategyMap.get(storageMode).delete(objectKeys, expirationPeriod);
    }

    /**
     * 获取对象URL接口
     *
     * @param objectKey 对象的key
     * @return String 对象URL
     */
    public String getObjectUrl(String objectKey) {
        return this.storageStrategyMap.get(storageMode).getObjectUrl(objectKey);
    }

    /**
     * 获取临时上传所需的信息
     *
     * @param fileName 文件名
     * @return PreSignedUploadInfo 用于临时上传的数据
     */
    public PreSignedUploadInfo getTempUploadUrl(String fileName) {
        return this.storageStrategyMap.get(storageMode).getTempUploadUrl(fileName);
    }
}
