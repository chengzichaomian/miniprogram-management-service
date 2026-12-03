/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.audit;

/**
 * 结构化审计记录的落地出口。
 *
 * <p>默认由日志系统承接；如需把审计写入独立存储（例如审计库、消息队列），
 * 实现本接口并注册为 Spring Bean 即可自动生效。
 *
 * @since 2024-01-20
 */
public interface StructuredAuditWriter {
    /**
     * 持久化一条审计记录。
     *
     * @param entry 审计记录
     */
    void write(StructuredAuditEntry entry);
}
