/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.presenter;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.service.MiniAppPackageService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.service.versionmanagement.VersionManagementService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 处理小程序信息入库
 *
 * @since 2022-12-19
 */
@Slf4j
@Component
public class RecordPkgInfoPresenter {
    @Autowired
    private StorageService storageService;

    @Autowired
    private MiniAppPackageService miniAppPackageService;


    @Autowired
    private VersionManagementService versionManagementService;

    static HashMap<String, String> errorCode = new HashMap<>();

    static {
        errorCode.put("22001", "String too long");
    }

    /**
     * 记录包信息
     *
     * @param packageInfos 包信息
     * @param mappId 小程序id
     * @param version 版本
     * @param versionDesc 版本描述
     * @return ZekunResult
     */
    @Transactional(timeout = 10)
    @ProcessLog(content = "'mappId ' + #mappId + '; version ' + #version + '; versionDesc ' + #versionDesc")
    public ZekunResult recordPkgInfo(List<MiniAppPackage> packageInfos, String mappId, String version, String versionDesc) {
        ZekunResult checkResult = versionManagementService.checkUploadMiniAppPkgReq(mappId, version);
        if (checkResult.getType() != ZekunResultType.SUCCESS) {
            return checkResult;
        }
        // 更新版本表和包表
        String versionId = createVersion(mappId, version, versionDesc);
        createPkg(versionId, mappId, packageInfos);
        // 更新storage表
        List<StorageInfo> storageInfos = new ArrayList<>(packageInfos.size());
        for (MiniAppPackage packageInfo : packageInfos) {
            storageInfos.add(packageInfo.getStorageInfo());
        }

        try {
            storageService.insert(storageInfos);
        } catch (BadSqlGrammarException e) {
            String errorTip = errorCode.get(e.getSQLException().getSQLState());
            log.error(errorTip);
            throw e;
        }
        return ZekunResultBuilder.successWithData(versionId, ZekunResultType.SUCCESS);
    }


    /**
     * 插入包表
     *
     * @param versionId 版本ID
     * @param mappId 小程序id
     * @param packages 包版本
     */
    @ProcessLog
    private void createPkg(String versionId, String mappId, List<MiniAppPackage> packages) {
        String accountId = ZekunContext.getAccountId();
        String tenantId = ZekunContext.getTenantId();
        Instant createTime = Instant.now();
        List<MiniAppPackage> miniAppPackages = new ArrayList<>(packages.size());
        for (MiniAppPackage miniAppPackage : packages) {
            miniAppPackage.setCreateAccountId(accountId)
                .setTenantId(tenantId)
                .setCreateTime(createTime)
                .setMappFileId(MiniAppUtils.getUUID())
                .setMappId(mappId)
                .setMappVersionId(versionId);
            miniAppPackages.add(miniAppPackage);
        }
        miniAppPackageService.create(miniAppPackages);
    }

    /**
     * 插入版本表
     *
     * @param mappId 小程序ID
     * @param version 小程序版本
     * @param versionDesc 小程序版本描述
     * @return 版本ID
     */
    @ProcessLog
    private String createVersion(String mappId, String version, String versionDesc) {
        VersionInfo versionInfo = new VersionInfo();
        versionInfo.setMappId(mappId);
        versionInfo.setVersion(version);
        versionInfo.setVersionDesc(versionDesc);
        versionManagementService.createVersion(versionInfo);
        return versionInfo.getMappVersionId();
    }
}
