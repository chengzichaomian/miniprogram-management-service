/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * 审核资源
 *
 * @since 2022-03-03
 */
@Data
@Builder
@AllArgsConstructor
public class AuditResource {
    private String mappResourceId;

    private String mappApplicationId;

    private String mappVersionId;

    private String tenantId;

    private int resourceType;

    private String storageId;

    @JsonDeserialize(using = InstantDeserializer.class)
    @JsonSerialize(using = InstantSerializer.class)
    private Instant createTime;
}
