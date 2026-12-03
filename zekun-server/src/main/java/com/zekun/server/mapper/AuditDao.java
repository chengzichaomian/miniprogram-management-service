/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.AuditApplicationInfo;
import com.zekun.server.bean.auditmanagement.AuditAppListRequest;
import com.zekun.server.bean.auditmanagement.AuditAppListResponseEntry;
import com.zekun.server.bean.auditmanagement.AuditResultRequest;
import com.zekun.server.bean.auditmanagement.HisAuditInfo;
import com.zekun.server.bean.auditmanagement.RecordListRequest;
import com.zekun.server.bean.auditmanagement.RecordListResponse;
import com.zekun.server.enums.ApproveStatus;

import com.zekun.server.service.storage.StorageInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

/**
 * 应用审核 Dao
 *
 * @since 2022-03-15
 */
@Mapper
public interface AuditDao {
    /**
     * 条件查询待审核的小程序，是当前租户宿主APP下所有的待审核小程序
     *
     * @param request 查询条件
     * @param mappIdList 当前租户宿主APP下所有的小程序ID
     * @return 待审核的小程序
     */
    List<AuditAppListResponseEntry> queryAuditAppList(
            @Param("request") AuditAppListRequest request, @Param("mappIdList") List<String> mappIdList);

    /**
     * 获取审核资源
     *
     * @param mappApplicationId 申请Id
     * @return StorageInfos
     * @since 2022-3-30
     */
    List<StorageInfo> queryResource(@Param("mappApplicationId") String mappApplicationId);

    /**
     * 批量获取审核资源
     *
     * @param mappApplicationIds 申请Id列表
     * @return StorageInfos
     * @since 2022-3-30
     */
    List<StorageInfo> queryResourceByAppIds(@Param("mappApplicationIds") List<String> mappApplicationIds);

    /**
     * 查询表审核记录
     *
     * @param request 查询条件
     * @param mappIdList 当前租户宿主APP下所有的小程序ID
     * @return 审核记录
     */
    List<RecordListResponse> queryAuditRecordList(
            @Param("request") RecordListRequest request, @Param("mappIdList") List<String> mappIdList);

    /**
     * 更新审核的小程序结果
     *
     * @param request 审核信息
     * @param approveTime 时间
     * @param accountId 账号
     * @param approveStatus 状态
     * @return 审核结果
     */
    void auditAppResult(
            @Param("updateParams") AuditResultRequest request,
            @Param("approveTime") Instant approveTime,
            @Param("accountId") String accountId,
            @Param("approveStatus") ApproveStatus approveStatus);

    /**
     * 条件查询审核小程序
     *
     * @param mappVersionId 查询条件
     * @return 审核小程序信息
     */
    AuditApplicationInfo queryAuditAppInfoByVersionId(@Param("mappVersionId") String mappVersionId);

    /**
     * 根据申请ID查询审核信息
     *
     * @param mappApplicationId 查询条件
     * @return 审核小程序信息
     */
    AuditApplicationInfo queryAuditAppInfoByApplicationId(@Param("mappApplicationId") String mappApplicationId);

    /**
     * 新增数据到his表
     *
     * @param hisAuditInfo 历史审核信息
     */
    void insertHisAuditInfo(@Param("hisAuditInfo") HisAuditInfo hisAuditInfo);

    /**
     * 删除审核表信息
     *
     * @param versionId 版本id
     */
    void deleteAuditAppInfoByVersionId(@Param("versionId") String versionId);

    /**
     * 查询审核通过但未上线的小程序数量（目前规则为只允许存在一个审核版本，暂时不考虑同一小程序存在多个审核通过的版本）
     *
     * @param mappIdList 小程序ID列表
     * @return 审核通过但未上线的小程序版本id列表
     */
    List<String> queryAuditPassedVersionIds(@Param("mappIdList") List<String> mappIdList);
}
