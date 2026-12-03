/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.audit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * 一条结构化审计记录。
 *
 * @since 2024-01-20
 */
@Getter
@ToString
@AllArgsConstructor
public class StructuredAuditEntry {
    private final String module;

    private final String objectType;

    private final String action;

    private final String bizId;

    private final String operator;

    private final String tenantId;

    private final boolean success;

    private final long costMs;

    private final String errorType;
}
