/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.auditmanagement;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.PassFlag;
import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * 历史审核信息扩展三个字段供页面查询
 *
 * @since 2022-11-23
 */
@Data
public class HisAuditInfo {
    /**
     * 历史记录ID
     */
    private String hisId;

    /**
     * 审核申请ID
     */
    private String mappApplicationId;

    /**
     * 审核申请人ID
     */
    private String applicantId;

    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 小程序NAME
     */
    private String mappName;

    /**
     * 版本号
     */
    private String version;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 审核版本描述
     */
    private String approveVersionDesc;

    /**
     * 版本更新说明
     */
    private String changeLog;

    /**
     * 宿主APP名列表
     */
    private List<String> hostAppNameList;

    /**
     * 是否加急标志 —— 0：否 | 1：是
     */
    private Instant urgentFlag;

    /**
     * 审核人ID
     */
    private String approverId;

    /**
     * 审核结果 —— Y：审核通过 | N：审核失败
     */
    private PassFlag passFlag;

    /**
     * 审核意见
     */
    private String approveOpinion;

    /**
     * 创建时间（审核时间）
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * 提交审核时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant applicationTime;
}
