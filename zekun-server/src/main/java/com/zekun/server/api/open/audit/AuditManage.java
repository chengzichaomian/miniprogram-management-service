/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */


package com.zekun.server.api.open.audit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.auditmanagement.AuditAppListRequest;
import com.zekun.server.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.server.bean.auditmanagement.RecordListRequest;
import com.zekun.server.bean.auditmanagement.RecordListResponse;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AuditManagementService;
import com.zekun.server.service.impl.HostAppManagementServiceImpl;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

/**
 * 小程序审核管理
 *
 * @since 2023-8-15
 */
@RestController
@RequestMapping(value = RestConstants.OPEN_AUDIT_MANAGER_PATH, produces = "application/json")
@Slf4j
public class AuditManage {

    @Autowired
    AuditManagementService auditManagementService;

    @Autowired
    HostAppManagementServiceImpl hostAppManagementServiceImpl;

    /**
     * 站点租户的管理员查询所有待审核小程序
     *
     * @return 所有待审核列表
     */
    @AuditLog(moduleName = RestConstants.AUDIT_MANAGEMENT_MODULE,
            objectType = RestConstants.OPEN_AUDIT_MANAGER_PATH + RestConstants.TO_BE_AUDIT_APP_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.TO_BE_AUDIT_APP_LIST)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<List<AuditAppListResponseEntry>> queryAuditAppList() {
        // 权限检查
        hostAppManagementServiceImpl.checkSiteWithTenantId();
        AuditAppListRequest auditAppListRequest = new AuditAppListRequest();
        auditAppListRequest.setPage(-1);
        MiniAppResponse<AuditAppListResponseEntry> data = auditManagementService.queryAuditAppList(auditAppListRequest);
        // 不带分页的待审核记录列表
        return ZekunResultBuilder.successWithData(data.getEntries(), ZekunResultType.SUCCESS);
    }

    /**
     * 站点租户管理员查询所有审核记录
     *
     * @return 所有审核记录列表
     */
    @AuditLog(moduleName = RestConstants.AUDIT_MANAGEMENT_MODULE,
            objectType = RestConstants.OPEN_AUDIT_MANAGER_PATH + RestConstants.QUERY_AUDIT_RECORD_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.QUERY_AUDIT_RECORD_LIST)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<List<RecordListResponse>> queryAuditRecordList() {
        // 权限检查
        hostAppManagementServiceImpl.checkSiteWithTenantId();
        RecordListRequest recordListRequest = new RecordListRequest();
        recordListRequest.setPage(-1);
        MiniAppResponse<RecordListResponse> data = auditManagementService.queryAuditRecordList(recordListRequest);
        // 不带分页的审核记录列表信息
        return ZekunResultBuilder.successWithData(data.getEntries(), ZekunResultType.SUCCESS);
    }
}
