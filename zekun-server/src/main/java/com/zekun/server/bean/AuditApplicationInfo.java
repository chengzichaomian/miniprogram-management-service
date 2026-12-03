/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.server.enums.PassFlag;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.Data;
import lombok.ToString;

/**
 * 应用审核申请信息
 *
 * @since 2022-3-14
 */

@Data
public class AuditApplicationInfo {
    /**
     * 审核申请ID
     */
    private String mappApplicationId;

    /**
     * 小程序版本ID
     */
    private String mappVersionId;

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
     * 测试账号
     */
    private String testAccount;

    /**
     * 测试密码
     */
    @ToString.Exclude
    private String testPwd;

    /**
     * 测试备注描述
     */
    private String testDesc;

    /**
     * 是否加急标志 —— 0：否 | 1：是
     */
    private Instant urgentFlag;

    /**
     * 创建时间（提交审核时间）
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * 审核人ID
     */
    private String approverId;

    /**
     * 审核时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant approveTime;

    /**
     * 审核结果 —— Y：审核通过 | N：审核失败
     */
    private PassFlag passFlag;

    /**
     * 审核意见
     */
    private String approveOpinion;

    /**
     * 审核状态 —— NEW：新建 | FINISH：审核完成 | CANCEL：审核取消
     */
    private String approveStatus;

    /**
     * 申请人ID
     */
    private String applicantId;

    /**
     * 审核完自动发布 ‘Y’/ 'N'
     */
    private String autoReleaseFlag;
}
