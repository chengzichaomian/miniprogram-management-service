/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 开发版本信息
 *
 * @since 2022-3-10
 */

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class DevelopVersion extends Version {
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createDate;

    private String mappName;

    private String versionStatus;

    /**
     * 获取开发版本信息
     *
     * @param versionInfo 版本信息
     * @param accountName 用户名
     * @since 2022-3-12
     */
    public DevelopVersion(VersionInfo versionInfo, String accountName) {
        super(versionInfo, accountName);
        this.createDate = versionInfo.getCreateTime();
        this.mappName = versionInfo.getMappName();
        this.versionStatus = versionInfo.getVersionStatus();
    }
}
