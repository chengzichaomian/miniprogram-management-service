/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.app.enums.ApproveStatus;
import com.zekun.app.enums.PassFlag;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 审核版本信息
 *
 * @since 2022-3-10
 */

@Data
@EqualsAndHashCode(callSuper = true)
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
}
