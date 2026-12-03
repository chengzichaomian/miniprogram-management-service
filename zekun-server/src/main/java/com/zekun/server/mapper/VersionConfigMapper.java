/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.versionmanagement.config.VersionConfigBean;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 版本启动参数管理Mapper
 *
 * @since 2023-10-28
 */
@Mapper
public interface VersionConfigMapper {
    /**
     * Batch insert version config.
     *
     * @param versionConfigs the version configs
     */
    void batchInsertVersionConfig(@Param("versionConfigs") List<VersionConfigBean> versionConfigs);

    /**
     * Delete config by version id.
     *
     * @param versionId the version id
     */
    void deleteConfigByVersionId(@Param("versionId") String versionId);

    /**
     * Query version config.
     *
     * @param versionId the version id
     * @return the list
     */
    List<VersionConfigBean> queryVersionConfig(@Param("versionId") String versionId);
}
