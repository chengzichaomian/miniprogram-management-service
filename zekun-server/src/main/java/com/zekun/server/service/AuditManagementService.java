/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.auditmanagement.AuditAppListRequest;
import com.zekun.server.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.server.bean.auditmanagement.AuditResultRequest;
import com.zekun.server.bean.auditmanagement.RecordListRequest;
import com.zekun.server.bean.auditmanagement.RecordListResponse;
import com.zekun.server.service.storage.StorageInfo;

import java.util.List;

/**
 * 小程序审核管理Service
 *
 * @since 2022-3-14
 */
public interface AuditManagementService {
    /**
     * 管理员查询所有待审核小程序
     *
     * @param auditAppListRequest 请求体
     * @return 所有待审核列表
     * @since 2022-3-15
     */
    MiniAppResponse<AuditAppListResponseEntry> queryAuditAppList(AuditAppListRequest auditAppListRequest);

    /**
     * 管理员审核小程序结果
     *
     * @param auditResultRequest 请求体
     * @return 审核结果
     * @since 2022-3-15
     */
    ZekunResult<List<StorageInfo>> auditAppResult(AuditResultRequest auditResultRequest);

    /**
     * 管理员查询所有审核记录
     *
     * @param recordListRequest 请求体
     * @return 所有审核记录列表
     * @since 2022-3-21
     */
    MiniAppResponse<RecordListResponse> queryAuditRecordList(RecordListRequest recordListRequest);

    /**
     * 审核文件设置有效期
     *
     * @param objectKeys 文件key值
     */
    void setValidityPeriod(List<String> objectKeys);

    /**
     * 查询当前租户下所有宿主应用中审核通过的小程序Id列表
     *
     * @return 小程序Id列表
     */
    List<String> queryApprovedMappIds();
}
