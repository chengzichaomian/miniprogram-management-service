/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.server.bean.AuditApplicationInfo;
import com.zekun.server.bean.versionmanagement.AuditActionRequest;
import com.zekun.server.bean.versionmanagement.ReturnVersionRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.bean.versionmanagement.VersionOperateParam;
import com.zekun.server.enums.ApproveStatus;
import com.zekun.server.enums.PassFlag;
import com.zekun.server.enums.UniqueFlag;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.mapper.AuditDao;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.service.versionmanagement.AuditVersionService;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审核版本操作相关实现
 *
 * @since 2022-3-31
 */
@Service
@Slf4j
@ProcessLog
public class AuditVersionServiceImpl implements AuditVersionService {
    private static final String OFFLINE_REASON_BY_RELEASE = "Release the new version and remove the old version";

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private AuditDao auditDao;

    @Autowired
    private AppDao appDao;

    @Autowired
    StorageService storageService;

    /**
     * 开发者发布小程序版本
     *
     * @param publishRequest 请求体
     * @param publisherId 发布人Id
     * @return 发布结果
     * @since 2022-3-16
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult publishAppVersion(AuditActionRequest publishRequest, String publisherId) {
        String mappVersionId = publishRequest.getMappVersionId();
        String mappId = publishRequest.getMappId();
        AuditApplicationInfo auditInfo = auditDao.queryAuditAppInfoByVersionId(mappVersionId);
        if (auditInfo == null) {
            log.error("audit application is not exist in db");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.APPLICATION.NOT.EXIST");
        }
        if (!ApproveStatus.FINISH.toString().equals(auditInfo.getApproveStatus()) || !PassFlag.Y.equals(
                auditInfo.getPassFlag())) {
            log.error("The administrator has not approved the application or the application fails to be approved.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.APPLICATION.NOT.PASS");
        }
        // 获取已有的上线版本Id
        String lastVersionId = versionManagementMapper.getLastVersionId(mappId, auditInfo.getTenantId(),
                VersionStatus.RELEASE);
        if (StringUtils.isNotBlank(lastVersionId)) {
            // 如果已经有上线版本，先下架
            versionManagementMapper.offReleasedVersion(VersionOperateParam.builder()
                    .versionId(lastVersionId)
                    .accountId(publisherId)
                    .versionStatus(VersionStatus.OFFLINE)
                    .flag(UniqueFlag.FALSE)
                    .offlineReason(OFFLINE_REASON_BY_RELEASE)
                    .modifyDate(Instant.now())
                    .build());
        }
        // 更新版本表审核=>发布信息
        versionManagementMapper.releaseVersionById(VersionOperateParam.builder()
                .versionId(mappVersionId)
                .accountId(publisherId)
                .flag(UniqueFlag.TRUE)
                .offlineReason(null)
                .modifyDate(Instant.now())
                .versionStatus(VersionStatus.RELEASE)
                .build(), lastVersionId);
        // 更新小程序表发布状态
        appDao.updateMiniappReleaseStatus(mappId, Instant.now(), auditInfo.getTenantId(), 1);
        // 删除存储表信息
        List<StorageInfo> storageInfos = auditDao.queryResource(auditInfo.getMappApplicationId());
        deleteStorageInfo(storageInfos);
        // 删除申请表信息
        auditDao.deleteAuditAppInfoByVersionId(mappVersionId);
        // 删除资源表信息
        versionManagementMapper.deleteAuditResource(auditInfo.getMappApplicationId());

        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者回退审核未通过的版本
     *
     * @param returnVersionRequest ReturnVersionRequest
     * @return ZekunResult
     * @since 2022-3-22
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult rollbackAppVersion(ReturnVersionRequest returnVersionRequest) {
        String mappVersionId = returnVersionRequest.getMappVersionId();
        String accountId = ZekunContext.getAccountId();
        // 插his表信息
        AuditApplicationInfo auditInfo = auditDao.queryAuditAppInfoByVersionId(mappVersionId);
        if (auditInfo == null) {
            log.error("audit application is not exist in db");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.APPLICATION.NOT.EXIST");
        }
        if (!ApproveStatus.FINISH.toString().equals(auditInfo.getApproveStatus()) || !PassFlag.N.equals(
                auditInfo.getPassFlag())) {
            log.error("The administrator has not approved the application or the application has passed.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.APPLICATION.PASS");
        }
        // 更改版本表版本类型
        versionManagementMapper.rollbackVesionById(mappVersionId, Instant.now(), accountId, VersionStatus.DEVELOP);
        // 删除存储表信息
        List<StorageInfo> storageInfos = auditDao.queryResource(auditInfo.getMappApplicationId());
        deleteStorageInfo(storageInfos);
        // 删除申请表信息
        auditDao.deleteAuditAppInfoByVersionId(mappVersionId);
        // 删除资源表信息
        versionManagementMapper.deleteAuditResource(auditInfo.getMappApplicationId());

        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private ZekunResult deleteStorageInfo(List<StorageInfo> storageInfos) {
        List<String> storageIds = storageInfos.stream().map(StorageInfo::getMappStorageId).collect(Collectors.toList());
        // 删记录
        storageService.deleteById(storageIds);
        return ZekunResultBuilder.successWithData(storageInfos, ZekunResultType.SUCCESS);
    }

    /**
     * 开发者撤回审核版本
     *
     * @param auditActionRequest auditActionRequest
     * @return ZekunResult
     * @since 2022-3-30
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult cancelAuditVersion(AuditActionRequest auditActionRequest) {
        String mappVersionId = auditActionRequest.getMappVersionId();
        String tenantId = ZekunContext.getTenantId();
        AuditApplicationInfo auditApplicationInfo = versionManagementMapper.queryAuditApplication(mappVersionId,
                tenantId);
        if (auditApplicationInfo == null) {
            log.error("audit application is not exist in db");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.APPLICATION.NOT.EXIST");
        }
        if (!ApproveStatus.NEW.toString().equals(auditApplicationInfo.getApproveStatus())) {
            log.error("the approve status of this audit application is not new");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.STATUS.NOT.NEW");
        }

        // 删除存储在对象存储中的审核资源
        String mappApplicationId = auditApplicationInfo.getMappApplicationId();
        // 删除前记录删除的资源信息
        List<StorageInfo> storageInfos = auditDao.queryResource(mappApplicationId);
        versionManagementMapper.deleteAuditApplicationByAppId(mappApplicationId);
        versionManagementMapper.deleteAuditResource(mappApplicationId);

        VersionInfo versionInfo = new VersionInfo();
        versionInfo.setMappVersionId(auditActionRequest.getMappVersionId());
        versionInfo.setAuditSDate(null);
        versionInfo.setVersionStatus(VersionStatus.DEVELOP.toString());
        versionInfo.setModifyDate(Instant.now());
        versionInfo.setModifyAccountId(ZekunContext.getAccountId());
        versionManagementMapper.updateVersion(versionInfo);
        if (storageInfos != null && storageInfos.size() != 0) {
            return deleteStorageInfo(storageInfos);
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 删除提交到存储的审核文件
     *
     * @param storageInfos 存储信息
     * @param expirationTime 过期时间
     */
    @Override
    public void deleteAuditFiles(List<StorageInfo> storageInfos, int expirationTime) {
        if (storageInfos == null) {
            return;
        }
        List<String> objectKeys = new ArrayList<>(storageInfos.size());
        for (StorageInfo storageInfo : storageInfos) {
            objectKeys.add(storageInfo.getMappObjectKey());
        }
        storageService.deleteFilesByKeys(objectKeys, 0);
        log.info("Success to delete audit files.");
    }
}
