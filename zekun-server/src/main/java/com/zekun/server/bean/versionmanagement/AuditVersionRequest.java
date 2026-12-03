/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import java.util.List;

import lombok.Data;

/**
 * 提交审核请求体
 *
 * @since 2022-3-15
 */

@Data
public class AuditVersionRequest {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序版本Id
     */
    private String mappVersionId;

    /**
     * 审核版本描述
     */
    private String approveVersionDesc;

    /**
     * 版本更新说明
     */
    private String changeLog;

    /**
     * 审核完自动发布 ‘Y’/ 'N'
     */
    private String autoRelease;

    /**
     * storageIds
     */
    private List<String> storageIds;
}
