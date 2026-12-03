/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage.minio;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.server.bean.hostapp.miniappmanagement.PreSignedUploadInfo;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageStrategy;

import io.minio.ObjectWriteResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * 对象存储策略：基于 S3 兼容的 MinIO SDK。
 *
 * @since 2022-06-16
 */
@Component(ZekunConst.STORAGE_MINIO)
@Slf4j
@ProcessLog
public class MinioStorageStrategy implements StorageStrategy {
    @Autowired
    private MinioConfigProperties minioConfig;

    @Autowired
    private MinioService minioService;

    @Value("${zekun.upload.storage.uploadUrlExpires:60}")
    private long uploadUrlExpires;

    @Value("${zekun.upload.storage.domain:}")
    private String storageDomain;

    @Value("${zekun.upload.storage.urlExpireTime:86400}")
    private long urlExpireTime;

    @Value("${zekun.upload.storage.needDownloadRestrict:false}")
    private boolean needDownloadRestrict;

    /**
     * 上传文件到对象存储
     *
     * @param file 上传的文件
     * @param directory 存储的目录
     * @return StorageInfo 存储信息
     * @throws IOException IO异常
     */
    @Override
    public StorageInfo upload(File file, String directory) throws IOException {
        log.info("Begin upload file to object storage.");
        String objectKey = minioService.createObjectKey(directory, file.getName());
        ObjectWriteResponse result = minioService.uploadObject(objectKey, file);
        if (result == null) {
            FileUtils.deleteQuietly(file);
            log.error("Failed to upload file to object storage.");
            return null;
        }
        StorageInfo storageInfo = new StorageInfo();
        storageInfo.setMappStorageId(MiniAppUtils.getUUID());
        storageInfo.setBucketName(result.bucket());
        storageInfo.setMappObjectKey(result.object());
        storageInfo.setObjectUrl(getObjectUrl(result.object()));
        // 对象存储模式下删除本地临时文件
        FileUtils.deleteQuietly(file);
        return storageInfo;
    }

    /**
     * 删除对象，expirationPeriod 大于 0 时改为设置生命周期过期
     *
     * @param objectKeys 删除对象的keys
     * @param expirationPeriod 过期天数
     */
    @Override
    public void delete(List<String> objectKeys, int expirationPeriod) {
        if (objectKeys == null || objectKeys.isEmpty()) {
            return;
        }
        if (expirationPeriod <= 0) {
            minioService.deleteObjects(objectKeys);
            return;
        }
        minioService.setObjectExpirationTime(objectKeys, expirationPeriod);
    }

    /**
     * 获取对象访问地址
     *
     * @param objectKey 文件key
     * @return Object Url
     */
    @Override
    public String getObjectUrl(String objectKey) {
        if (needDownloadRestrict) {
            return minioService.getObjectUrlWithSign(objectKey, resolveDomain(), urlExpireTime);
        }
        return resolveDomain() + ZekunConst.PATH_SEPARATOR + encode(objectKey);
    }

    /**
     * 获取临时上传所需的信息
     *
     * @param fileName 文件名
     * @return PreSignedUploadInfo 用于临时上传的数据
     */
    @Override
    public PreSignedUploadInfo getTempUploadUrl(String fileName) {
        return minioService.getTempUploadUrl(fileName, uploadUrlExpires);
    }

    private String resolveDomain() {
        if (StringUtils.isNotBlank(storageDomain)) {
            return storageDomain;
        }
        return minioConfig.getEndpoint() + ZekunConst.PATH_SEPARATOR + minioConfig.getBucketName();
    }

    private String encode(String objectKey) {
        try {
            return URLEncoder.encode(objectKey, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            log.error("Unsupported objectKey encoding.");
            PrintStackTrace.printCallList(e);
            return objectKey;
        }
    }
}
