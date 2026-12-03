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

import lombok.Builder;
import lombok.Data;

/**
 * 插入历史版本参数
 *
 * @ClassName : InsertHisVersionParam
 * @Description :
 * @author Zekun
 * @since 2022/3/24 9:33
 * @Version : V1.0
 */

@Data
public class InsertHisVersionParam {
    private String hisId;

    private String tenantId;

    private String mappVersionId;

    private VersionStatus srcVersionStatus;

    private VersionStatus dstVersionStatus;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * his版本表入参
     *
     * @param hisId String
     * @param tenantId String
     * @param mappVersionId String
     * @param srcVersionStatus String
     * @param dstVersionStatus VersionStatus
     * @param createTime Instant
     * @since 2022-3-17
     */
    @Builder
    public InsertHisVersionParam(String hisId, String tenantId, String mappVersionId, VersionStatus srcVersionStatus,
            VersionStatus dstVersionStatus, Instant createTime) {
        this.hisId = hisId;
        this.tenantId = tenantId;
        this.mappVersionId = mappVersionId;
        this.srcVersionStatus = srcVersionStatus;
        this.dstVersionStatus = dstVersionStatus;
        this.createTime = createTime;
    }
}
