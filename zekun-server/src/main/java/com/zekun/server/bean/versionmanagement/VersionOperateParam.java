/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.enums.UniqueFlag;

import lombok.Builder;
import lombok.Data;

/**
 * 版本操作参数
 *
 * @ClassName : VersionOperateParam
 * @Description :
 * @author Zekun
 * @since 2022/3/17 21:28
 * @Version : V1.0
 */
@Data
public class VersionOperateParam {
    private String versionId;

    private String accountId;

    private VersionStatus versionStatus;

    private UniqueFlag flag;

    private String offlineReason;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyDate;

    /**
     * 上个版本入参
     *
     * @param versionId String
     * @param accountId String
     * @param versionStatus VersionStatus
     * @param flag UniqueFlag
     * @param offlineReason String
     * @param modifyDate Instant
     * @since 2022-3-17
     */
    @Builder
    public VersionOperateParam(String versionId, String accountId, VersionStatus versionStatus, UniqueFlag flag,
            String offlineReason, Instant modifyDate) {
        this.versionId = versionId;
        this.accountId = accountId;
        this.versionStatus = versionStatus;
        this.flag = flag;
        this.offlineReason = offlineReason;
        this.modifyDate = modifyDate;
    }
}
