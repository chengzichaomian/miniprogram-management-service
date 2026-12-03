/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.versionmanagement;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.versionmanagement.AuditActionRequest;
import com.zekun.server.bean.versionmanagement.DeleteDevelopVersionRequest;
import com.zekun.server.bean.versionmanagement.SpecialVersionRequest;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;

import java.util.List;

/**
 * 开发版本操作
 *
 * @since 2022-3-31
 */
public interface DevelopVersionService {
    /**
     * 上传审核文件
     *
     * @param files UploadedFile
     * @param appId String
     * @return 返回文件存储信息
     */
    ZekunResult uploadAuditFiles(UploadedFile[] files, String appId);

    /**
     * 记录审核信息
     *
     * @param srcReq UploadRequestAdapter
     * @param storageInfos 存储信息
     * @return 审核结果
     * @since 2022-3-15
     */
    ZekunResult recordAuditInfo(UploadRequestAdapter srcReq, List<StorageInfo> storageInfos);

    /**
     * 开发者删除小程序发布版本
     *
     * @param request 请求体
     * @return 删除结果
     * @since 2022-3-22
     */
    ZekunResult deleteDevelopVersion(DeleteDevelopVersionRequest request);

    /**
     * 开发者设置体验版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2022-4-6
     */
    ZekunResult setTrialVersion(SpecialVersionRequest request);

    /**
     * 开发者取消体验版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2022-4-6
     */
    ZekunResult cancelTrialVersion(AuditActionRequest request);

    /**
     * 开发者设置测试版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2023-10-16
     */
    ZekunResult setTestVersion(SpecialVersionRequest request);

    /**
     * 开发者取消测试版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2023-10-16
     */
    ZekunResult cancelTestVersion(AuditActionRequest request);
}
