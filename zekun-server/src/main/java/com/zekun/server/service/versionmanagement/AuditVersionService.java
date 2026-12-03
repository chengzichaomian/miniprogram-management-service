/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.versionmanagement;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.versionmanagement.AuditActionRequest;
import com.zekun.server.bean.versionmanagement.ReturnVersionRequest;
import com.zekun.server.service.storage.StorageInfo;

import java.util.List;

/**
 * 审核版本的操作
 *
 * @since 2022-3-31
 */
public interface AuditVersionService {
    /**
     * 开发者发布小程序
     *
     * @param auditActionRequest AuditActionRequest
     * @param publisherId String
     * @return 发布结果
     * @since 2022-3-16
     */
    ZekunResult publishAppVersion(AuditActionRequest auditActionRequest, String publisherId);

    /**
     * 开发者回退审核未通过的版本
     *
     * @param returnVersionRequest ReturnVersionRequest
     * @return ZekunResult
     * @since 2022-3-22
     */
    ZekunResult rollbackAppVersion(ReturnVersionRequest returnVersionRequest);

    /**
     * 开发者撤回审核版本
     *
     * @param auditActionRequest auditActionRequest
     * @return ZekunResult
     * @since 2022-3-30
     */
    ZekunResult cancelAuditVersion(AuditActionRequest auditActionRequest);

    /**
     * 删除提交到存储的审核文件
     *
     * @param storageInfos 存储信息
     * @param expirationTime 过期时间
     */
    void deleteAuditFiles(List<StorageInfo> storageInfos, int expirationTime);
}
