/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 版本公共信息
 *
 * @since 2022-3-10
 */

@Data
@NoArgsConstructor
public class Version {
    private String mappVersionId;

    private String tenantId;

    private String mappId;

    private String version;

    private String accountName;

    private String uploadAccountId;

    private String versionDesc;

    /**
     * 设置版本公共信息
     *
     * @param versionInfo 版本信息
     * @param accountName 用户名
     * @since 2022-3-12
     */
    public Version(VersionInfo versionInfo, String accountName) {
        this.tenantId = versionInfo.getTenantId();
        this.mappId = versionInfo.getMappId();
        this.version = versionInfo.getVersion();
        this.versionDesc = versionInfo.getVersionDesc();
        this.accountName = accountName;
        this.uploadAccountId = versionInfo.getUploadAccountId();
        this.mappVersionId = versionInfo.getMappVersionId();
    }
}
