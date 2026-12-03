/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.versionmanagement.BackToPreVersionRequest;
import com.zekun.server.bean.versionmanagement.InsertHisVersionParam;
import com.zekun.server.bean.versionmanagement.OfflineVersionRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.bean.versionmanagement.VersionOperateParam;
import com.zekun.server.enums.UniqueFlag;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.versionmanagement.ReleaseVersionService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * 线上版本操作实现
 *
 * @since 2022-3-31
 */
@Slf4j
@Service
@ProcessLog
public class ReleaseVersionServiceImpl implements ReleaseVersionService {
    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private AppDao appDao;

    private static final String OFFLINE_REASON_BY_ROLLBACK = "Return to previous version";

    /**
     * 开发者下架版本
     *
     * @param offlineVersionRequest OfflineVersionRequest
     * @return ZekunResult
     * @since 2022-3-23
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult offlineAppVersion(OfflineVersionRequest offlineVersionRequest) {
        String mappVersionId = offlineVersionRequest.getMappVersionId();
        String accountId = ZekunContext.getAccountId();
        String hisId = MiniAppUtils.getUUID();
        String tenantId = ZekunContext.getTenantId();
        // 判断是否为线上版本
        VersionInfo versionInfo = versionManagementMapper.queryVersionByVersionId(mappVersionId);
        if (versionInfo == null) {
            log.error("The version of mappVersionId {} does not exist!", mappVersionId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        String versionStatus = versionInfo.getVersionStatus();
        if (versionStatus != null && !versionStatus.equals(VersionStatus.RELEASE.toString())) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 更改版本表版本类型（下架）
        versionManagementMapper.offReleasedVersion(VersionOperateParam.builder()
                .versionId(mappVersionId)
                .accountId(accountId)
                .versionStatus(VersionStatus.OFFLINE)
                .flag(UniqueFlag.FALSE)
                .offlineReason(offlineVersionRequest.getOfflineReason())
                .modifyDate(Instant.now())
                .build());
        // 插version his表信息
        versionManagementMapper.insertHisVersion(InsertHisVersionParam.builder()
                .hisId(hisId)
                .tenantId(tenantId)
                .mappVersionId(mappVersionId)
                .srcVersionStatus(VersionStatus.RELEASE)
                .dstVersionStatus(VersionStatus.OFFLINE)
                .createTime(Instant.now())
                .build());
        // 更新小程序表发布状态
        appDao.updateMiniappReleaseStatus(offlineVersionRequest.getMappId(), Instant.now(), tenantId, 0);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者回退上一发布版本
     *
     * @param backToPreVersionRequest BackToPreVersionRequest
     * @return ZekunResult
     * @since 2022-3-25
     */
    @Transactional(timeout = 10)
    @Override
    public ZekunResult backToPreAppVersion(BackToPreVersionRequest backToPreVersionRequest) {
        String mappVersionId = backToPreVersionRequest.getMappVersionId();
        String lastVersionId = backToPreVersionRequest.getLastVersionId();
        String accountId = ZekunContext.getAccountId();
        // 当前线上版本下架处理
        versionManagementMapper.offReleasedVersion(VersionOperateParam.builder()
                .versionId(mappVersionId)
                .accountId(accountId)
                .versionStatus(VersionStatus.OFFLINE)
                .flag(UniqueFlag.FALSE)
                .offlineReason(OFFLINE_REASON_BY_ROLLBACK)
                .modifyDate(Instant.now())
                .build());
        // 将lastVersionId的版本回滚上线
        versionManagementMapper.backToPreVersionById(VersionOperateParam.builder()
                .versionId(lastVersionId)
                .accountId(accountId)
                .flag(UniqueFlag.TRUE)
                .offlineReason(null)
                .modifyDate(Instant.now())
                .versionStatus(VersionStatus.RELEASE)
                .build());
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }
}
