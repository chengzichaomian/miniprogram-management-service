/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.PageHelp;
import com.zekun.common.pagedata.Pagination;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.AuditApplicationInfo;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.auditmanagement.AuditAppListRequest;
import com.zekun.server.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.server.bean.auditmanagement.AuditResultRequest;
import com.zekun.server.bean.auditmanagement.HisAuditInfo;
import com.zekun.server.bean.auditmanagement.RecordListRequest;
import com.zekun.server.bean.auditmanagement.RecordListResponse;
import com.zekun.server.bean.hostapp.HostAppWithMappId;
import com.zekun.server.bean.versionmanagement.AuditActionRequest;
import com.zekun.server.bean.versionmanagement.OnlineVersion;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.ApproveStatus;
import com.zekun.server.enums.PassFlag;
import com.zekun.server.mapper.AppCenterMapper;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.mapper.AppManagementMapper;
import com.zekun.server.mapper.AuditDao;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.AuditManagementService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.service.versionmanagement.AuditVersionService;

import org.apache.commons.lang3.StringUtils;
import org.owasp.esapi.ESAPI;
import org.owasp.esapi.codecs.MySQLCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

/**
 * 应用审核相关实现
 *
 * @since 2022-3-15
 */
@Slf4j
@Service
@ProcessLog
public class AuditManagementServiceImpl implements AuditManagementService {
    @Value("${zekun.upload.storage.expirationTime:60}")
    private Integer expirationTime;

    /**
     * 管理员模式：central一个管理员跨租户集中管理；dispersal各个租户管理员自己管理
     */
    @Value("${zekun.adminMode:central}")
    private String adminMode;

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private AppManagementMapper appManagementMapper;

    @Autowired
    StorageService storageService;

    @Autowired
    private AuditDao auditDao;

    @Autowired
    private AppDao appDao;

    @Autowired
    private AuditVersionService auditVersionService;

    /**
     * 单个宿主应用下允许审核通过的小程序数量上限，原由外部授权中心下发，精简工程改为本地配置。
     */
    @Value("${zekun.appletMaxCount:1000}")
    private long appletMaxCount;

    @Autowired
    private AppCenterMapper appCenterMapper;

    @Autowired
    private AppCenterService appCenterService;

    /**
     * 管理员查询所有待审核小程序，是当前租户宿主APP下所有的待审核小程序
     *
     * @param auditAppListRequest 请求体
     * @return 所有待审核列表
     */
    @Override
    public MiniAppResponse<AuditAppListResponseEntry> queryAuditAppList(AuditAppListRequest auditAppListRequest) {
        int page = auditAppListRequest.getPage();
        int pageSize = auditAppListRequest.getPageSize();
        MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
        auditAppListRequest.setSearchValue(ESAPI.encoder().encodeForSQL(codec, auditAppListRequest.getSearchValue()));
        auditAppListRequest.setMappName(ESAPI.encoder().encodeForSQL(codec, auditAppListRequest.getMappName()));

        // 获取当前租户当前站点下所有的宿主APP绑定的所有小程序ID
        List<String> mappIdList = appManagementMapper.queryMappIdsOnAllHostApps(ZekunContext.getTenantId(),
                ZekunContext.getSiteId());

        List<AuditAppListResponseEntry> auditInfoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(mappIdList)) {
            auditInfoList = auditDao.queryAuditAppList(auditAppListRequest, mappIdList);
        }

        if (CollectionUtils.isEmpty(auditInfoList)) {
            return new MiniAppResponse<>(new ArrayList<>(), new Pagination(page, pageSize, 0));
        }
        // 获取 onlineVersion 字段
        genOnlineVersion(auditInfoList);

        //获取宿主信息
        genHostAppName(auditInfoList);

        // 获取小程序logo
        genMappLogo(auditInfoList);

        // 获取审核资源
        if (StringUtils.isNotEmpty(auditAppListRequest.getMappId())) {
            List<StorageInfo> storageInfos = auditDao.queryResource(auditInfoList.get(0).getMappApplicationId());
            if (storageInfos != null && storageInfos.size() != 0) {
                List<String> resourceUrl = new ArrayList<>(storageInfos.size());
                for (StorageInfo storageInfo : storageInfos) {
                    resourceUrl.add(storageService.assemblyAddress(storageInfo.getMappObjectKey()));
                }
                auditInfoList.get(0).setResourceUrl(resourceUrl);
            }
        }

        Pagination pagination = new Pagination(page, pageSize, auditInfoList.size());
        // 新增站点后前台分页，这里兼容，设置分页信息为-1,处理
        if (page == -1) {
            return new MiniAppResponse<>(auditInfoList, pagination);
        }
        List<AuditAppListResponseEntry> info = PageHelp.interceptPageListData(auditInfoList, pagination);
        return new MiniAppResponse<>(info, pagination);
    }

    private void genMappLogo(List<AuditAppListResponseEntry> auditInfoList) {
        auditInfoList.forEach(auditInfo -> {
            MiniAppInfo appInfo = appDao.queryAppDetail(auditInfo.getMappId(), auditInfo.getTenantId());
            // 存储对象拼接出永久url
            if (appInfo != null) {
                String objectUrl = storageService.assemblyAddress(appInfo.getStorageInfo().getMappObjectKey());
                auditInfo.setMappLogo(objectUrl);
                auditInfo.setStorageInfo(appInfo.getStorageInfo());
                auditInfo.getStorageInfo().setObjectUrl(objectUrl);
            }
        });
    }

    /**
     * 管理员查询所有审核记录
     *
     * @param recordListRequest 请求体
     * @return 所有审核记录列表
     */
    @Override
    public MiniAppResponse<RecordListResponse> queryAuditRecordList(RecordListRequest recordListRequest) {
        MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
        recordListRequest.setSearchValue(ESAPI.encoder().encodeForSQL(codec, recordListRequest.getSearchValue()));
        recordListRequest.setMappName(ESAPI.encoder().encodeForSQL(codec, recordListRequest.getMappName()));
        int page = recordListRequest.getPage();
        int pageSize = recordListRequest.getPageSize();

        // 获取当前租户站点下所有的宿主APP绑定的所有小程序ID
        List<String> mappIdList = appManagementMapper.queryMappIdsOnAllHostApps(ZekunContext.getTenantId(),
                ZekunContext.getSiteId());

        List<RecordListResponse> auditRecordList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(mappIdList)) {
            auditRecordList = auditDao.queryAuditRecordList(recordListRequest, mappIdList);
        }

        //获取宿主信息
        log.info("Start to get hostApp info.");
        if (auditRecordList.size() != 0) {
            genHostAppNameForAuditRecord(auditRecordList);
        }

        Pagination pagination = new Pagination(page, pageSize, auditRecordList.size());
        // 增加站点信息后，前台分页，此为兼容处理
        if (page == -1) {
            return new MiniAppResponse<>(auditRecordList, pagination);
        }
        PageHelp pageHelp = new PageHelp();
        List<RecordListResponse> info = pageHelp.interceptPageListData(auditRecordList, pagination);
        return new MiniAppResponse<>(info, pagination);
    }

    /**
     * 审核文件设置有效期
     *
     * @param objectKeys 文件key值
     */
    @Override
    public void setValidityPeriod(List<String> objectKeys) {
        storageService.deleteFilesByKeys(objectKeys, expirationTime);
    }

    private void genOnlineVersion(List<AuditAppListResponseEntry> auditInfoList) {
        List<String> mappIdList = auditInfoList.stream()
                .map(AuditAppListResponseEntry::getMappId)
                .collect(Collectors.toList());
        // 先根据 mappIdList 的范围确定所有涉及的线上版本
        List<OnlineVersion> versionInfoList = versionManagementMapper.queryOnlineVersions(mappIdList);
        Map<String, String> onlineVersionMap = new HashMap<>();
        try {
            // 做mappId和version的映射，便于获取小程序对应的线上版本（数据库中出现多个线上版本的脏数据会导致toMap的重复建异常）
            if (versionInfoList.size() > 0) {
                onlineVersionMap = versionInfoList.stream()
                        .collect(Collectors.toMap(OnlineVersion::getMappId, OnlineVersion::getVersion, (v1, v2) -> v2));
            }
            for (AuditAppListResponseEntry audit : auditInfoList) {
                String onlineVersion = onlineVersionMap.get(audit.getMappId());
                audit.setOnlineVersion(onlineVersion);
            }
        } catch (IllegalStateException e) {
            log.error("Exist more than one online versions!");
        }
    }

    private Map<String, List<String>> getHostAppNameMap(List<String> mappIdList) {
        // 根据小程序ID筛选当前租户下的宿主APP名
        List<HostAppWithMappId> hostAppWithMappIdList = appCenterMapper.queryHostAppByMappIdListAndTenantId(
                mappIdList, ZekunContext.getTenantId());
        // 做mappId和宿主名字列表的映射
        Map<String, List<String>> hostAppMap = new HashMap<>();
        if (hostAppWithMappIdList != null && hostAppWithMappIdList.size() > 0) {
            for (HostAppWithMappId hostAppWithMappId : hostAppWithMappIdList) {
                String mappId = hostAppWithMappId.getMappId();
                String hostAppName = hostAppWithMappId.getHostAppName();
                if (hostAppMap.size() > 0 && org.apache.commons.collections4.CollectionUtils.isNotEmpty(
                        hostAppMap.get(mappId))) {
                    hostAppMap.get(mappId).add(hostAppName);
                    continue;
                }
                List<String> hostNameList = new ArrayList<>();
                hostNameList.add(hostAppName);
                hostAppMap.put(mappId, hostNameList);
            }
        }
        return hostAppMap;
    }

    private void genHostAppName(List<AuditAppListResponseEntry> auditInfoList) {
        List<String> mappIdList = auditInfoList.stream()
                .map(AuditAppListResponseEntry::getMappId)
                .collect(Collectors.toList());
        Map<String, List<String>> hostAppMap = getHostAppNameMap(mappIdList);
        for (AuditAppListResponseEntry auditInfo : auditInfoList) {
            if (auditInfo == null) {
                continue;
            }
            auditInfo.setHostAppNameList(hostAppMap.get(auditInfo.getMappId()));
        }
    }

    private void genHostAppNameForAuditRecord(List<RecordListResponse> auditRecordList) {
        List<String> mappIdList = auditRecordList.stream()
                .map(RecordListResponse::getMappId)
                .collect(Collectors.toList());
        Map<String, List<String>> hostAppMap = getHostAppNameMap(mappIdList);
        for (RecordListResponse auditRecord : auditRecordList) {
            if (auditRecord == null) {
                continue;
            }
            auditRecord.setHostAppNameList(hostAppMap.get(auditRecord.getMappId()));
        }
    }

    /**
     * 管理员审核小程序结果
     *
     * @param auditResultRequest 请求体
     * @return 审核结果
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult<List<StorageInfo>> auditAppResult(AuditResultRequest auditResultRequest) {
        String accountId = ZekunContext.getAccountId();
        String appId = auditResultRequest.getMappId();
        String versionId = auditResultRequest.getMappVersionId();
        String applicationId = auditResultRequest.getMappApplicationId();

        appCenterService.checkMappUnderSite(appId);
        // 查询小程序信息
        AuditApplicationInfo auditApplicationInfo = auditDao.queryAuditAppInfoByApplicationId(applicationId);
        MiniAppInfo appInfo = appDao.queryAppDetailByMappId(appId);
        if (appInfo == null) {
            log.error("The mappId {} does not exist!", appId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NOT.EXIST");
        }

        if (!hasOperationRight(appId)) {
            log.error("Has no right to audit the app {} !", appId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HAS_NO_RIGHT_AUDIT");
        }

        // 控制点 -- 所有宿主应用下审核通过的小程序数量校验
        if (PassFlag.Y.equals(auditResultRequest.getPassFlag()) && passedAppletCountInvalidate(appId)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    "ZEKUN.VALIDATOR.RECORD_EXCEEDED_VALIDATE_VALIDATOR");
        }

        // 先获取当前审核表信息，判断autoRelease和passFlag，都为‘Y’时，加发布操作
        if (auditApplicationInfo == null) {
            log.error("Audit information does not exist!");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.AUDIT.APPLICATION.NOT.EXIST");
        }
        auditDao.auditAppResult(auditResultRequest, Instant.now(), accountId, ApproveStatus.FINISH);

        // 查询版本信息
        VersionInfo versionInfo = versionManagementMapper.queryVersionByVersionId(versionId);
        if (versionInfo == null) {
            log.error("The version of mappVersionId {} does not exist!", versionId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOTXIST.VERSION");
        }

        // 校验审核信息是否与版本信息对应
        if (!auditApplicationInfo.getMappVersionId().equals(versionId)) {
            log.error("This applicationId {} does not correspond to the verison {} !", applicationId, versionId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOTMATCH.APPLICATION");
        }

        //校验版本信息是否与小程序对应
        if (!versionInfo.getMappId().equals(appId)) {
            log.error("This mappVersionId {} is not the version of the mapp {} !", versionId, appId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOTMATCH.VERSION");
        }

        recordHisAuditInfo(auditApplicationInfo, auditResultRequest, appInfo.getMappName(), versionInfo.getVersion());
        List<StorageInfo> storageInfos = auditDao.queryResource(auditResultRequest.getMappApplicationId());
        //自动发布
        if (auditResultRequest.getPassFlag().equals(PassFlag.Y)) {
            autoPublish(auditResultRequest, auditApplicationInfo);
        }
        // 记录审核资源信息
        return ZekunResultBuilder.successWithData(storageInfos, ZekunResultType.SUCCESS);
    }

    private void autoPublish(AuditResultRequest auditResultRequest, AuditApplicationInfo auditApplicationInfo) {
        if (auditApplicationInfo.getAutoReleaseFlag() != null && auditApplicationInfo.getAutoReleaseFlag()
                .equals(PassFlag.Y.toString())) {
            log.info("Auto publish is selected, the system will be automatically published after approval.");
            AuditActionRequest publishRequest = new AuditActionRequest();
            publishRequest.setMappId(auditResultRequest.getMappId());
            publishRequest.setMappVersionId(auditResultRequest.getMappVersionId());
            auditVersionService.publishAppVersion(publishRequest, auditResultRequest.getModifyAccountId());
        }
        // 删除发送审核通过消息给开发者
    }

    private void recordHisAuditInfo(AuditApplicationInfo auditApplicationInfo, AuditResultRequest auditResultRequest,
            String appName, String version) {
        // 记录审核历史
        HisAuditInfo hisAuditInfo = new HisAuditInfo();
        hisAuditInfo.setHisId(MiniAppUtils.getUUID());
        hisAuditInfo.setMappApplicationId(auditApplicationInfo.getMappApplicationId());
        hisAuditInfo.setApplicantId(auditApplicationInfo.getApplicantId());
        hisAuditInfo.setMappId(auditResultRequest.getMappId());
        hisAuditInfo.setMappName(appName);
        hisAuditInfo.setVersion(version);
        hisAuditInfo.setTenantId(auditApplicationInfo.getTenantId());
        hisAuditInfo.setApproveVersionDesc(auditApplicationInfo.getApproveVersionDesc());
        hisAuditInfo.setChangeLog(auditApplicationInfo.getChangeLog());
        hisAuditInfo.setUrgentFlag(auditApplicationInfo.getUrgentFlag());
        hisAuditInfo.setApplicationTime(auditApplicationInfo.getCreateTime());
        hisAuditInfo.setApproverId(auditApplicationInfo.getApproverId());
        hisAuditInfo.setPassFlag(auditResultRequest.getPassFlag());
        hisAuditInfo.setApproveOpinion(auditResultRequest.getApproveOpinion());
        hisAuditInfo.setCreateTime(Instant.now());
        auditDao.insertHisAuditInfo(hisAuditInfo);
    }

    /**
     * 是否有操作某个小程序的权限
     *
     * @param mappId 小程序ID
     * @return 是否有操作权限
     */
    private Boolean hasOperationRight(String mappId) {
        // 获取当前租户站点下所有的宿主APP绑定的所有小程序ID
        List<String> mappIdList = appManagementMapper.queryMappIdsOnAllHostApps(ZekunContext.getTenantId(),
                ZekunContext.getSiteId());
        return mappIdList.contains(mappId);
    }

    /**
     * 查询当前租户下所有宿主应用中审核通过的小程序Id列表（去重）
     *
     * @return mappId列表
     */
    @Override
    public List<String> queryApprovedMappIds() {
        // 1. 获取当前租户站点下所有的宿主APP绑定的所有小程序ID
        List<String> mappIdList = appManagementMapper.queryMappIdsOnAllHostApps(ZekunContext.getTenantId(),
                ZekunContext.getSiteId());

        // 2. 根据 mappIdList 的范围确定所有涉及的线上版本（目前规则为仅允许存在一个线上版本）, 再获取这些已上线小程序的mappId列表
        List<OnlineVersion> versionInfoList = versionManagementMapper.queryOnlineVersions(mappIdList);
        List<String> onlineMappIdList = versionInfoList.stream()
                .map(item -> item.getMappId())
                .collect(Collectors.toList());

        // 3. 过滤出其他的 mappIds，筛选出已经审核通过但未发布的小程序（发布小程序会删除对应的审核记录）
        Map<String, Boolean> releaseMappIdMap = versionInfoList.stream()
                .collect(Collectors.toMap(OnlineVersion::getMappId, a -> true, (v1, v2) -> v2));
        List<String> otherMappIdList = mappIdList.stream()
                .filter(a -> !releaseMappIdMap.containsKey(a))
                .collect(Collectors.toList());
        List<String> auditPassedVersionIds = auditDao.queryAuditPassedVersionIds(otherMappIdList);
        List<String> auditPassedMappIds = new ArrayList<>(auditPassedVersionIds.size());
        if (auditPassedVersionIds.size() > 0) {
            auditPassedMappIds = versionManagementMapper.queryVersionByVersionIdList(auditPassedVersionIds)
                    .stream()
                    .map(item -> item.getMappId())
                    .collect(Collectors.toList());
        }
        List<String> usedMappIds = new ArrayList<>();
        usedMappIds.addAll(onlineMappIdList);
        usedMappIds.addAll(auditPassedMappIds);
        return usedMappIds;
    }

    /**
     * 控制点 -- 宿主应用下审核通过数量校验
     *
     * @param mappId 小程序Id
     * @return 数量是否已经达到上限
     */
    private boolean passedAppletCountInvalidate(String mappId) {
        List<String> usedMappIds = queryApprovedMappIds();
        long usedCount = usedMappIds.size();
        long countLimit = appletMaxCount;
        if (usedMappIds.contains(mappId)) {
            return false;
        }
        return usedCount >= countLimit;
    }
}
