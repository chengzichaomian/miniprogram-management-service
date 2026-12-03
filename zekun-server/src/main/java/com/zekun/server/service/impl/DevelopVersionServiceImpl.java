/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.file.FileUploader;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.AuditApplicationInfo;
import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.bean.versionmanagement.AuditActionRequest;
import com.zekun.server.bean.versionmanagement.AuditResource;
import com.zekun.server.bean.versionmanagement.AuditVersionRequest;
import com.zekun.server.bean.versionmanagement.DeleteDevelopVersionRequest;
import com.zekun.server.bean.versionmanagement.SpecialVersionRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.ApproveStatus;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.mapper.HostAppMapper;
import com.zekun.server.mapper.PackageDao;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.service.versionmanagement.DevelopVersionService;
import com.zekun.server.service.versionmanagement.VersionManagementService;
import com.zekun.server.utils.FileUtil;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 开发版本操作相关实现
 *
 * @since 2022-3-31
 */
@Service
@Slf4j
@ProcessLog
public class DevelopVersionServiceImpl implements DevelopVersionService {
    private static final String AUDIT_DIR = "audit";

    @Value("${zekun.upload.storage.rootPath:/tmp}")
    private String rootPath;

    @Autowired
    private PackageDao packageDao;

    @Autowired
    private AppDao appDao;

    @Autowired
    private HostAppMapper hostAppMapper;

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private StorageService storageService;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private VersionManagementService versionManagementService;

    /**
     * 开发者提交审核版本
     *
     * @param srcReq UploadRequestAdapter
     * @param storageInfos 存储信息
     * @return 审核状态
     * @since 2022-3-15
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult recordAuditInfo(UploadRequestAdapter srcReq, List<StorageInfo> storageInfos) {
        String mappId = srcReq.getParameter("mappId");
        String mappVersionId = srcReq.getParameter("mappVersionId");
        String approveVersionDesc = srcReq.getParameter("approveVersionDesc");
        String changeLog = srcReq.getParameter("changeLog");
        String autoReleaseFlag = srcReq.getParameter("autoRelease");

        ZekunResult result = versionVerify(mappVersionId, mappId);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        AuditVersionRequest auditVersionRequest = new AuditVersionRequest();
        if (storageInfos != null && storageInfos.size() > 0) {
            // 插入存储表
            storageService.insert(storageInfos);

            List<String> storageIds = new ArrayList<>(storageInfos.size());
            for (StorageInfo storageInfo : storageInfos) {
                storageIds.add(storageInfo.getMappStorageId());
            }
            auditVersionRequest.setStorageIds(storageIds);
        }

        // 记录审核信息
        auditVersionRequest.setMappVersionId(mappVersionId);
        auditVersionRequest.setMappId(mappId);
        auditVersionRequest.setApproveVersionDesc(approveVersionDesc);
        auditVersionRequest.setChangeLog(changeLog);
        auditVersionRequest.setAutoRelease(autoReleaseFlag);
        String mappApplicationId = MiniAppUtils.getUUID();
        insertAuditApplication(auditVersionRequest, mappApplicationId);
        if (CollectionUtils.isNotEmpty(auditVersionRequest.getStorageIds())) {
            insertResource(auditVersionRequest, mappApplicationId);
        }
        updateVersion(mappVersionId);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 上传审核文件
     *
     * @param files UploadedFile
     * @param mappId 小程序id
     * @return 存储信息
     */
    @Override
    public ZekunResult uploadAuditFiles(UploadedFile[] files, String mappId) {
        if (files == null || files.length == 0) {
            return ZekunResultBuilder.successWithData(Collections.emptyList(), ZekunResultType.SUCCESS);
        }
        String subDir = mappId + ZekunConst.PATH_SEPARATOR + AUDIT_DIR;

        List<StorageInfo> storageInfos = new ArrayList<>(files.length);
        try {
            for (UploadedFile file : files) {
                FileUploader.of(file, file.getFilename()).checkImg(Arrays.asList("jpg", "png", "jpeg"));
                // 上传审核材料
                StorageInfo result = storageService.upload(FileUtil.multiFileToTmpFile(file, rootPath), subDir);
                storageInfos.add(result);
            }
        } catch (IOException ex) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
        } catch (ZekunRuntimeException ma) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, ma.getResult().getMessage());
        }
        return ZekunResultBuilder.successWithData(storageInfos, ZekunResultType.SUCCESS);
    }

    private ZekunResult versionVerify(String mappVersionId, String mappId) {
        versionManagementService.checkVersionStatus(mappId, mappVersionId);
        VersionInfo auditVersion = versionManagementMapper.queryAuditVersionByMappId(mappId);
        if (auditVersion != null) {
            log.error("audit version already exist,unable to submit for audit");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXISTAUDIT.VERSION");
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 插入审核版本
     *
     * @param auditVersionRequest 审核版本信
     * @param mappApplicationId String
     * @since 2022-3-15
     */
    @Transactional(timeout = 10)
    public void insertAuditApplication(AuditVersionRequest auditVersionRequest, String mappApplicationId) {
        AuditApplicationInfo auditApplicationInfo = new AuditApplicationInfo();
        auditApplicationInfo.setMappApplicationId(mappApplicationId);
        auditApplicationInfo.setMappVersionId(auditVersionRequest.getMappVersionId());
        auditApplicationInfo.setTenantId(ZekunContext.getTenantId());
        auditApplicationInfo.setApproveVersionDesc(auditVersionRequest.getApproveVersionDesc());
        auditApplicationInfo.setChangeLog(auditVersionRequest.getChangeLog());
        auditApplicationInfo.setApplicantId(ZekunContext.getAccountId());
        auditApplicationInfo.setApproveStatus(ApproveStatus.NEW.toString());
        auditApplicationInfo.setCreateTime(Instant.now());
        auditApplicationInfo.setAutoReleaseFlag(auditVersionRequest.getAutoRelease().toUpperCase(Locale.ROOT));
        versionManagementMapper.insertAuditApplication(auditApplicationInfo);
    }

    /**
     * 插入审核资料
     *
     * @param auditVersionRequest 审核信息
     * @param mappApplicationId 申请Id
     * @since 2022-3-29
     */
    @Transactional(timeout = 10)
    public void insertResource(AuditVersionRequest auditVersionRequest, String mappApplicationId) {
        List<String> storageIds = auditVersionRequest.getStorageIds();
        List<AuditResource> auditResourceList = new ArrayList<>(storageIds.size());
        for (String storageId : storageIds) {
            AuditResource auditResource = AuditResource.builder()
                    .mappResourceId(MiniAppUtils.getUUID())
                    .mappApplicationId(mappApplicationId)
                    .mappVersionId(auditVersionRequest.getMappVersionId())
                    .tenantId(ZekunContext.getTenantId())
                    .storageId(storageId)
                    .resourceType(1)
                    .createTime(Instant.now())
                    .build();
            auditResourceList.add(auditResource);
        }
        versionManagementMapper.insertAuditResource(auditResourceList);
    }

    /**
     * 更新小程序版本表信息
     *
     * @param mappVersionId 小程序版本Id
     * @since 2022-3-15
     */
    @Transactional(timeout = 10)
    public void updateVersion(String mappVersionId) {
        VersionInfo existVersion = versionManagementMapper.queryVersionByVersionId(mappVersionId);
        if (VersionStatus.TEST.toString().equals(existVersion.getVersionStatus())) {
            appDao.deleteTestVersionOnAppHost(mappVersionId);
        }
        Instant instant = Instant.now();
        VersionInfo versionInfo = new VersionInfo();
        versionInfo.setMappVersionId(mappVersionId);
        versionInfo.setAuditSDate(instant);
        versionInfo.setVersionStatus(VersionStatus.AUDIT.toString());
        versionInfo.setModifyAccountId(ZekunContext.getAccountId());
        versionInfo.setModifyDate(instant);
        versionManagementMapper.updateVersion(versionInfo);
    }

    /**
     * 开发者删除小程序发布版本
     *
     * @param request 请求体
     * @return 删除结果
     * @since 2022-3-22
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult deleteDevelopVersion(DeleteDevelopVersionRequest request) {
        // 横向鉴权，既校验当前用户是否有权限，又校验要删除的版本是否是开发版本
        String accountId = ZekunContext.getAccountId();
        String tenantId = ZekunContext.getTenantId();
        String versionId = request.getMappVersionId();
        VersionInfo versionInfo = versionManagementMapper.queryDevelopVersionCount(accountId, tenantId, versionId);
        if (versionInfo == null) {
            return ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED");
        }
        appCenterService.checkMappUnderSite(versionInfo.getMappId());
        appCenterService.checkMiniAppStatus(versionInfo.getMappId());
        if (VersionStatus.TRIAL.toString().equals(versionInfo.getVersionStatus())) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.TRIAL.VERSION");
        }
        // 删除存储在对象存储中的包
        List<MiniAppPackage> miniAppPackageList = packageDao.queryPkgByVersionId(versionId);
        if (miniAppPackageList == null) {
            log.error("The package record not found.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        List<String> storageIds = new ArrayList<>(miniAppPackageList.size());
        // 记录删除的objectKeys
        List<String> objectKeys = new ArrayList<>(miniAppPackageList.size());
        for (MiniAppPackage pkgInfo : miniAppPackageList) {
            storageIds.add(pkgInfo.getStorageInfo().getMappStorageId());
            // 记录logo资源信息
            objectKeys.add(pkgInfo.getStorageInfo().getMappObjectKey());
        }
        storageService.deleteById(storageIds);
        // 删除开发版本信息（此方法sql中再次添加开发版本的限制，以防不慎调用删除了其他类型的版本）
        versionManagementMapper.deleteDevelopVersionInfo(versionId);
        // 删除版本包信息
        versionManagementMapper.deletePackageInfo(request.getMappVersionId());
        return ZekunResultBuilder.successWithData(objectKeys, ZekunResultType.SUCCESS);
    }

    /**
     * 开发者设置体验版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2022-4-6
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult setTrialVersion(SpecialVersionRequest request) {
        String mappId = request.getMappId();
        List<String> hostAppIdList = request.getHostAppIds();
        String mappVersionId = request.getMappVersionId();
        String accountId = ZekunContext.getAccountId();
        Instant time = Instant.now();

        // 校验版本id
        VersionInfo versionBean = versionManagementService.checkMappVersionId(mappId, mappVersionId);
        // 该版本不是开发版本
        if (!versionBean.getVersionStatus().equals(VersionStatus.DEVELOP.toString())) {
            log.error("Version is not develop version.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOT.DEVELOP.VERSION");
        }

        // 校验宿主应用与小程序是否有绑定关系
        checkHostAppIdBind(mappId, hostAppIdList);
        // 如果体验版本已存在，取消旧的体验版本
        checkTrialVersion(mappId);

        VersionInfo versionInfo = VersionInfo.builder()
                .versionStatus(VersionStatus.TRIAL.toString())
                .modifyAccountId(accountId)
                .modifyDate(time)
                .trialEDate(null)
                .trialSDate(time)
                .mappVersionId(mappVersionId)
                .build();
        versionManagementMapper.updateTrialVersion(versionInfo);
        appDao.updateAppHostWithTrialVersion(mappId, mappVersionId, hostAppIdList);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者取消体验版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2022-4-6
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult cancelTrialVersion(AuditActionRequest request) {
        String mappId = request.getMappId();
        String mappVersionId = request.getMappVersionId();
        String accountId = ZekunContext.getAccountId();
        Instant time = Instant.now();
        // 校验版本Id
        VersionInfo versionBean = versionManagementService.checkMappVersionId(mappId, mappVersionId);
        // 该版本不是体验版本
        if (!versionBean.getVersionStatus().equals(VersionStatus.TRIAL.toString())) {
            log.error("Version is not TRIAL version");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOT.TRIAL.VERSION");
        }

        VersionInfo versionInfo = VersionInfo.builder()
                .versionStatus(VersionStatus.DEVELOP.toString())
                .modifyAccountId(accountId)
                .modifyDate(time)
                .trialEDate(time)
                .mappVersionId(request.getMappVersionId())
                .build();
        versionManagementMapper.updateTrialVersion(versionInfo);

        // 删除体验版本与宿主id的关联关系
        appDao.deleteTrialVersionOnAppHost(mappVersionId);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private void checkTrialVersion(String mappId) {
        VersionInfo trialVersion = versionManagementMapper.queryTrialVersion(mappId, ZekunContext.getTenantId());
        if (trialVersion != null) {
            log.info("trial version exists!");
            AuditActionRequest cancelTrailRequest = new AuditActionRequest();
            cancelTrailRequest.setMappId(mappId);
            cancelTrailRequest.setMappVersionId(trialVersion.getMappVersionId());
            this.cancelTrialVersion(cancelTrailRequest);
        }
    }

    /**
     * 开发者设置测试版本
     *
     * @param request 请求体
     * @return 成功或失败
     * @since 2023-10-16
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult setTestVersion(SpecialVersionRequest request) {
        String mappVersionId = request.getMappVersionId();
        List<String> hostAppIdList = request.getHostAppIds();
        String mappId = request.getMappId();
        // 校验版本id
        VersionInfo versionInfo = versionManagementService.checkMappVersionId(mappId, mappVersionId);
        // 该版本不是开发版本
        if (!versionInfo.getVersionStatus().equals(VersionStatus.DEVELOP.toString())) {
            log.error("Version is not develop version.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOT.DEVELOP.VERSION");
        }

        // 验证待绑定的宿主应用是否都是测试类型
        int testHostAppCount = hostAppMapper.countTestHostApp(hostAppIdList);
        if (testHostAppCount != hostAppIdList.size()) {
            log.error("Unable to bind to hostApps of non-test types.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.NO.TEST.HOST");
        }
        // 校验宿主应用与小程序是否有绑定关系
        checkHostAppIdBind(mappId, hostAppIdList);
        // 如果测试版本已存在，取消旧的测试版本
        checkTestVersion(mappId);

        Instant time = Instant.now();
        versionInfo.setVersionStatus(VersionStatus.TEST.toString());
        versionInfo.setModifyAccountId(ZekunContext.getAccountId());
        versionInfo.setModifyDate(time);
        versionInfo.setTestEDate(null);
        versionInfo.setTestSDate(time);
        versionManagementMapper.updateTestVersion(versionInfo);
        appDao.updateAppHostWithTestVersion(mappId, mappVersionId, hostAppIdList);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 校验宿主应用与小程序是否有绑定关系
     *
     * @param mappId 小程序Id
     * @param hostAppIdList 宿主Id列表
     * @since 2024-2-2
     */
    private void checkHostAppIdBind(String mappId, List<String> hostAppIdList) {
        List<String> hostAppIds = appDao.queryHostAppIdsByMappId(mappId);
        if (!hostAppIds.containsAll(hostAppIdList)) {
            log.error("The miniprogram does not have any corresponding association with these hostApps");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VERSION.BIND.FAIL"));
        }
    }

    private void checkTestVersion(String mappId) {
        VersionInfo testVersion = versionManagementMapper.queryTestVersion(mappId, ZekunContext.getTenantId());
        if (testVersion != null) {
            log.info("Test version exists!");
            AuditActionRequest cancelTestRequest = new AuditActionRequest();
            cancelTestRequest.setMappId(mappId);
            cancelTestRequest.setMappVersionId(testVersion.getMappVersionId());
            this.cancelTestVersion(cancelTestRequest);
        }
    }

    @Override
    @Transactional(timeout = 10)
    public ZekunResult cancelTestVersion(AuditActionRequest request) {
        String mappVersionId = request.getMappVersionId();
        String mappId = request.getMappId();
        Instant time = Instant.now();
        // 校验版本id
        VersionInfo versionInfo = versionManagementService.checkMappVersionId(mappId, mappVersionId);
        // 该版本不是测试版本
        if (!versionInfo.getVersionStatus().equals(VersionStatus.TEST.toString())) {
            log.error("Version is not TEST version.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOT.TEST.VERSION");
        }

        versionInfo.setVersionStatus(VersionStatus.DEVELOP.toString());
        versionInfo.setModifyAccountId(ZekunContext.getAccountId());
        versionInfo.setModifyDate(time);
        versionInfo.setTestEDate(time);
        versionManagementMapper.updateTestVersion(versionInfo);
        // 删除测试版本与宿主id的关联关系
        appDao.deleteTestVersionOnAppHost(mappVersionId);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }
}
