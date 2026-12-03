/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.StringUtil;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.bean.account.Account;
import com.zekun.server.bean.versionmanagement.AuditVersion;
import com.zekun.server.bean.versionmanagement.DevelopVersion;
import com.zekun.server.bean.versionmanagement.OfflineVersion;
import com.zekun.server.bean.versionmanagement.OnlineVersion;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.bean.versionmanagement.VersionRequest;
import com.zekun.server.bean.versionmanagement.VersionResponse;
import com.zekun.server.mapper.AccountDao;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.versionmanagement.VersionManagementService;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 版本管理相关实现
 *
 * @since 2022-3-10
 */
@Service
@Slf4j
@ProcessLog
public class VersionManagementServiceImpl implements VersionManagementService {
    private static final List<String> VERSION_STATUS_LIST = Arrays.asList("DEVELOP", "TRIAL", "TEST");

    @Value("${zekun.package.maxQuantity:20}")
    private int maxPackageQuantity;

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private AccountDao accountDao;

    @Autowired
    private AppCenterService appCenterService;

    @Override
    public VersionInfo createVersion(VersionInfo appVersion) {
        appVersion.setTenantId(ZekunContext.getTenantId());
        if (StringUtils.isEmpty(appVersion.getMappVersionId())) {
            appVersion.setMappVersionId(MiniAppUtils.getUUID());
        }
        appVersion.setVersionStatus(VersionStatus.DEVELOP.toString());
        appVersion.setUploadAccountId(ZekunContext.getAccountId());
        appVersion.setCreateTime(Instant.now());
        versionManagementMapper.insertVersion(appVersion);
        return appVersion;
    }

    /**
     * 开发者查询小程序版本信息
     *
     * @param versionRequest 版本请求体
     * @param members List
     * @return 版本信息
     * @since 2022-3-10
     */
    @Override
    public VersionResponse queryVersions(VersionRequest versionRequest, List<String> members) {
        String tenantId = ZekunContext.getTenantId();
        List<VersionInfo> versionInfos = versionManagementMapper.queryVersions(tenantId, versionRequest.getMappId());
        if (versionInfos.size() == 0) {
            return new VersionResponse();
        }
        // 获取审核版本Ids
        List<String> auditVersionIds = versionInfos.stream()
                .filter(item -> VersionStatus.AUDIT.toString().equals(item.getVersionStatus()))
                .map(VersionInfo::getMappVersionId)
                .collect(Collectors.toList());
        List<AuditVersion> auditInfo = versionManagementMapper.queryAuditInfo(auditVersionIds);
        Map<String, AuditVersion> auditMap = new HashMap<>();
        if (auditInfo.size() > 0) {
            auditMap = auditInfo.stream()
                    .collect(Collectors.toMap(AuditVersion::getMappVersionId, a -> a, (v1, v2) -> v2));
        }
        // 获取用户Id和用户名的映射map
        List<Account> accounts = accountDao.queryAccountByIds(members);
        Map<String, String> accountMap = new HashMap<>();
        if (accounts.size() > 0) {
            accountMap = accounts.stream()
                    .collect(Collectors.toMap(Account::getAccountId, a -> a.getUserName(), (v1, v2) -> v2));
        }
        return this.getVersions(versionInfos, accountMap, auditMap);
    }

    /**
     * 设置下架版本信息
     *
     * @param offlineInfo 下架版本信息
     * @param accountMap 账户Map
     * @return 下架版本信息
     * @since 2022-3-10
     */
    private List<OfflineVersion> setOfflineVersions(List<VersionInfo> offlineInfo, Map<String, String> accountMap) {
        if (offlineInfo == null || offlineInfo.size() == 0) {
            return Collections.emptyList();
        }
        List<OfflineVersion> offlineVersions = new ArrayList<>(offlineInfo.size());
        for (VersionInfo offline : offlineInfo) {
            String accountName = accountMap.get(offline.getModifyAccountId());
            OfflineVersion offlineVersion = new OfflineVersion(offline, accountName);
            offlineVersions.add(offlineVersion);
        }
        return offlineVersions;
    }

    /**
     * 设置开发版本信息
     *
     * @param developInfo 开发版本信息
     * @param accountMap 账户Map
     * @return 开发版本信息
     * @since 2022-3-10
     */
    private List<DevelopVersion> setDevelopVersions(List<VersionInfo> developInfo, Map<String, String> accountMap) {
        if (developInfo == null || developInfo.size() == 0) {
            return Collections.emptyList();
        }

        List<DevelopVersion> developVersions = new ArrayList<>(developInfo.size());
        for (VersionInfo develop : developInfo) {
            String accountName = accountMap.get(develop.getUploadAccountId());
            DevelopVersion developVersion = new DevelopVersion(develop, accountName);
            developVersions.add(developVersion);
        }
        return developVersions;
    }

    /**
     * 设置线上版本信息
     *
     * @param onlineInfo 线上版本信息
     * @param accountMap 账户Map
     * @return 线上版本信息
     * @since 2022-3-10
     */
    private List<OnlineVersion> setOnlineVersions(List<VersionInfo> onlineInfo, Map<String, String> accountMap) {
        if (onlineInfo == null || onlineInfo.size() == 0) {
            return Collections.emptyList();
        }
        List<OnlineVersion> onlineVersions = new ArrayList<>(onlineInfo.size());
        for (VersionInfo online : onlineInfo) {
            String accountName = accountMap.get(online.getModifyAccountId());
            OnlineVersion onlineVersion = new OnlineVersion(online, accountName);
            onlineVersions.add(onlineVersion);
        }
        return onlineVersions;
    }

    /**
     * 设置审核版本信息
     *
     * @param auditInfo 审核版本信息
     * @param accountMap 账户Map
     * @param auditMap 审核map
     * @return 审核版本信息
     * @since 2022-3-10
     */
    private List<AuditVersion> setAuditVersions(List<VersionInfo> auditInfo, Map<String, String> accountMap,
            Map<String, AuditVersion> auditMap) {
        if (auditInfo == null || auditInfo.size() == 0) {
            return Collections.emptyList();
        }
        List<AuditVersion> auditVersions = new ArrayList<>(auditInfo.size());
        for (VersionInfo audit : auditInfo) {
            AuditVersion auditResult = auditMap.get(audit.getMappVersionId());
            String accountName = accountMap.get(audit.getModifyAccountId());
            AuditVersion auditVersion = new AuditVersion(audit, accountName, auditResult);
            auditVersions.add(auditVersion);
        }
        return auditVersions;
    }

    /**
     * 获取四种状态的版本信息
     *
     * @param versionInfos 版本信息
     * @param accountMap 账号Map
     * @param auditMap 审核结果Map
     * @return 四种状态的版本信息
     * @since 2022-3-10
     */
    public VersionResponse getVersions(List<VersionInfo> versionInfos, Map<String, String> accountMap,
            Map<String, AuditVersion> auditMap) {
        List<DevelopVersion> developVersions = this.setDevelopVersions(getDevelopVersion(versionInfos), accountMap);
        List<OnlineVersion> onlineVersions = this.setOnlineVersions(getVersions(versionInfos, VersionStatus.RELEASE),
                accountMap);
        List<OfflineVersion> offlineVersions = this.setOfflineVersions(getVersions(versionInfos, VersionStatus.OFFLINE),
                accountMap);
        List<AuditVersion> auditVersions = this.setAuditVersions(getVersions(versionInfos, VersionStatus.AUDIT),
                accountMap, auditMap);
        return new VersionResponse(developVersions, onlineVersions, offlineVersions, auditVersions);
    }

    /**
     * 获取开发版本信息（包含体验版本）
     *
     * @param versionInfos 版本信息
     * @return 获取开发版本
     * @since 2022-4-6
     */
    private List<VersionInfo> getDevelopVersion(List<VersionInfo> versionInfos) {
        return versionInfos.stream()
                .filter(item -> VERSION_STATUS_LIST.contains(item.getVersionStatus()))
                .collect(Collectors.toList());
    }

    /**
     * 根据type过滤版本信息
     *
     * @param versionInfos 四种状态版本信息
     * @param type 线上、下架、开发和审核版本
     * @return 某一种状态的版本信息
     * @since 2022-3-12
     */
    private List<VersionInfo> getVersions(List<VersionInfo> versionInfos, VersionStatus type) {
        return versionInfos.stream()
                .filter(item -> type.toString().equals(item.getVersionStatus()))
                .collect(Collectors.toList());
    }

    /**
     * 根据小程序Id和租户Id获取成员信息
     *
     * @param mappId 小程序Id
     * @return 小程序相关成员
     * @since 2022-3-10
     */
    @Override
    public List<String> getMembersByMappId(String mappId) {
        String tenantId = ZekunContext.getTenantId();
        return versionManagementMapper.queryMembersByTenantIdAndMappId(mappId, tenantId);
    }

    /**
     * 获取包版本数量
     *
     * @param mappId 小程序Id
     * @return 包版本数目
     */
    @Override
    public int getPkgVersionCount(String mappId) {
        String tenantId = ZekunContext.getTenantId();
        return versionManagementMapper.getPkgVersionCount(mappId, tenantId);
    }

    /**
     * 获取版本信息
     *
     * @param mappId app ID
     * @param version 版本号
     * @return version info
     */
    @Override
    public VersionInfo getMappVersion(String mappId, String version) {
        String tenantId = ZekunContext.getTenantId();
        return versionManagementMapper.queryVersion(tenantId, mappId, version);
    }

    /**
     * 检查请求合法性
     *
     * @param mappId 小程序Id
     * @param version 版本号
     * @return ZekunResult
     */
    @Override
    public ZekunResult checkUploadMiniAppPkgReq(String mappId, String version) {
        checkDevOrOwner(mappId);
        int versionCount = getPkgVersionCount(mappId);
        if (versionCount >= maxPackageQuantity) {
            log.error("The number of versions exceeds the maximum limit.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VERSION.MAX.COUNT");
        }
        if (getMappVersion(mappId, version) != null) {
            log.error("There are repeated versions.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VERSION.REPEAT");
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 判断当前用户是否为小程序成员
     *
     * @param mappId 小程序Id
     * @since 2022-3-15
     */
    @Override
    public void checkDevOrOwner(String mappId) {
        String accountId = ZekunContext.getAccountId();
        List<String> members = getMembersByMappId(mappId);
        if (members.indexOf(accountId) == -1) {
            log.error("The current user is not a member of the mini program.");
            throw new ZekunRuntimeException(
                ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED"));
        }
    }

    @Override
    public void checkMappAndVersion(String mappId, String versionId) {
        appCenterService.checkMappUnderSite(mappId);
        checkDevOrOwner(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        checkVersionStatus(mappId, versionId);
    }

    @Override
    public void checkMappAndVersionExcludeStatus(String mappId, String versionId) {
        appCenterService.checkMappUnderSite(mappId);
        checkDevOrOwner(mappId);
        checkMappVersionId(mappId, versionId);
    }

    @Override
    public VersionInfo checkMappVersionId(String mappId, String mappVersionId) {
        // 版本不存在
        VersionInfo versionInfo = versionManagementMapper.queryVersionByVersionId(mappVersionId);
        if (versionInfo == null) {
            log.error("Version is not exist.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.INVALID.VERSIONID"));
        }

        if (StringUtil.isEmpty(mappId)) {
            return versionInfo;
        }

        // 版本与小程序不对应
        if (!versionInfo.getMappId().equals(mappId)) {
            log.error("Version does not correspond to the miniprogram.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOTMATCH.VERSION"));
        }
        return versionInfo;
    }

    @Override
    public void checkVersionStatus(String mappId, String versionId) {
        VersionInfo versionInfo = checkMappVersionId(mappId, versionId);
        if (!VERSION_STATUS_LIST.contains(versionInfo.getVersionStatus())) {
            log.error("Version status is not develop or trial or test!");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOTTRIAL.VERSION"));
        }
    }
}
