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
 * 下架版本信息
 *
 * @since 2022-3-10
 */

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OfflineVersion extends Version {
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createDate;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant offlineDate;

    private String offlineReason;

    /**
     * 获取下架版本信息
     *
     * @param versionInfo 版本信息
     * @param accountName 用户名
     * @since 2022-3-12
     */
    public OfflineVersion(VersionInfo versionInfo, String accountName) {
        super(versionInfo, accountName);
        this.createDate = versionInfo.getCreateTime();
        this.offlineDate = versionInfo.getOfflineDate();
        this.offlineReason = versionInfo.getOfflineReason();
    }
}
