/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.versionmanagement;

import com.zekun.server.bean.versionmanagement.config.SaveVersionConfigRequest;
import com.zekun.server.bean.versionmanagement.config.VersionConfigResponse;

/**
 * 版本启动参数管理Service
 *
 * @since 2023-10-28
 */
public interface VersionConfigService {
    /**
     * Create version config.
     *
     * @param request the config request
     */
    void saveVersionConfig(SaveVersionConfigRequest request);

    /**
     * Query version config.
     *
     * @param mappId the mapp id
     * @param versionId the version id
     * @return the version config response
     */
    VersionConfigResponse queryVersionConfig(String mappId, String versionId);
}
