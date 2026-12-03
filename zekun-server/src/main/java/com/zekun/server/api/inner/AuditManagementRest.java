/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.utils.ConvertUtils;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.auditmanagement.AuditAppListRequest;
import com.zekun.server.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.server.bean.auditmanagement.AuditResultRequest;
import com.zekun.server.bean.auditmanagement.RecordListRequest;
import com.zekun.server.bean.auditmanagement.RecordListResponse;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.AuditManagementService;
import com.zekun.server.service.impl.HostAppManagementServiceImpl;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 版本管理接口
 *
 * @since 2022-3-10
 */
@RestController
@RequestMapping(RestConstants.INNER_APP_AUDIT_PATH)
@Slf4j
public class AuditManagementRest {
    @Autowired
    private AuditManagementService auditManagementService;

    @Autowired
    HostAppManagementServiceImpl hostAppManagementServiceImpl;

    @Autowired
    private AppCenterService appCenterService;

    /**
     * 管理员查询所有待审核小程序
     *
     * @param auditAppListRequest 请求体
     * @return 所有待审核列表
     */
    @AuditLog(moduleName = RestConstants.AUDIT_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_AUDIT_PATH + RestConstants.TO_BE_AUDIT_APP_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.TO_BE_AUDIT_APP_LIST)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<AuditAppListResponseEntry>> queryAuditAppList(
            @RequestBody AuditAppListRequest auditAppListRequest) {
        appCenterService.checkMappUnderSite(auditAppListRequest.getMappId());
        MiniAppResponse<AuditAppListResponseEntry> data = auditManagementService.queryAuditAppList(auditAppListRequest);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }

    /**
     * 管理员查审核小程序并返回结果
     *
     * @param auditResultRequest 请求体
     * @return 审核结果
     */
    @AuditLog(moduleName = RestConstants.AUDIT_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_AUDIT_PATH + RestConstants.QUERY_AUDIT_RESULT,
            operationName = LogData.OperateType.MODIFY,
            paramSpel = "#auditResultRequest.mappId + '  |passFlag|' +  #auditResultRequest.passFlag",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_AUDIT_RESULT)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult auditAppResult(@RequestBody AuditResultRequest auditResultRequest) {
        // 权限检查
        hostAppManagementServiceImpl.checkSiteWithTenantId();
        ZekunResult result = auditManagementService.auditAppResult(auditResultRequest);
        if (result.getType() == ZekunResultType.SUCCESS) {
            List<StorageInfo> storageInfos = ConvertUtils.objectToList(result.getData(), StorageInfo.class);
            log.info("Set the validity period of the audit files.");
            List<String> objectKeys = storageInfos.stream()
                    .map(StorageInfo::getMappObjectKey)
                    .collect(Collectors.toList());
            auditManagementService.setValidityPeriod(objectKeys);
        }
        return result;
    }

    /**
     * 管理员查询所有审核记录
     *
     * @param recordListRequest 请求体
     * @return 所有审核记录列表
     */
    @AuditLog(moduleName = RestConstants.AUDIT_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_AUDIT_PATH + RestConstants.QUERY_AUDIT_RECORD_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_AUDIT_RECORD_LIST)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<RecordListResponse>> queryAuditRecordList(
            @RequestBody RecordListRequest recordListRequest) {
        appCenterService.checkMappUnderSite(recordListRequest.getMappId());
        MiniAppResponse<RecordListResponse> data = auditManagementService.queryAuditRecordList(recordListRequest);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }
}
