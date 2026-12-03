/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import java.util.List;

import lombok.Data;

/**
 * 版本管理响应体
 *
 * @since 2022-3-10
 */
@Data
public class VersionResponse {
    private List<DevelopVersion> developVersions;

    private List<OnlineVersion> releaseVersions;

    private List<OfflineVersion> offlineVersions;

    private List<AuditVersion> auditVersions;
}
