/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.ApproveStatus;
import com.zekun.server.enums.PassFlag;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 审核版本信息
 *
 * @since 2022-3-10
 */

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class AuditVersion extends Version {
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createDate;

    @JsonDeserialize(using = InstantDeserializer.class)
    @JsonSerialize(using = InstantSerializer.class)
    private Instant auditDate;

    private String lastVersionId;

    private String approveOpinion;

    private ApproveStatus approveStatus;

    private PassFlag passFlag;

    private String approveVersionDesc;

    /**
     * 获取审核版本信息
     *
     * @param versionInfo 版本信息
     * @param accountName 用户名
     * @param auditInfo 审核信息
     * @since 2022-3-12
     */
    public AuditVersion(VersionInfo versionInfo, String accountName, AuditVersion auditInfo) {
        super(versionInfo, accountName);
        this.createDate = versionInfo.getCreateTime();
        this.auditDate = versionInfo.getAuditSDate();
        this.lastVersionId = versionInfo.getLastVersionId();
        this.approveOpinion = auditInfo.getApproveOpinion();
        this.passFlag = auditInfo.getPassFlag();
        this.approveStatus = auditInfo.getApproveStatus();
    }
}
