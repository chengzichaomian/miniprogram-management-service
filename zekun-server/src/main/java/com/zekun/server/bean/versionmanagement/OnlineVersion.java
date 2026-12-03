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
 * 线上版本信息
 *
 * @since 2022-3-10
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OnlineVersion extends Version {
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createDate;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant onlineDate;

    private String lastVersionId;

    /**
     * 获取线上版本信息
     *
     * @param versionInfo 版本信息
     * @param accountName 用户名
     * @since 2022-3-12
     */
    public OnlineVersion(VersionInfo versionInfo, String accountName) {
        super(versionInfo, accountName);
        this.createDate = versionInfo.getCreateTime();
        this.onlineDate = versionInfo.getOnlineDate();
        this.lastVersionId = versionInfo.getLastVersionId();
    }
}
