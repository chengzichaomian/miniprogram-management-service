/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.auditmanagement;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.service.storage.StorageInfo;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.time.Instant;
import java.util.List;

import lombok.Data;
import lombok.ToString;

/**
 * 查询待审核小程序的响应体数据对象
 *
 * @since 2022-3-15
 */

@Data
public class AuditAppListResponseEntry {
    private String mappApplicationId;

    private String mappVersionId;

    @ToString.Exclude
    private String userName;

    private String mappName;

    private String mappId;

    private String tenantId;

    private String onlineVersion;

    private String auditVersion;

    private String approveStatus;

    private String versionDesc;

    private String modifyAccountId;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    private List<String> resourceUrl;

    private String approveVersionDesc;

    private String changeLog;

    private String autoReleaseFlag;

    private List<String> hostAppNameList;

    private String mappLogo;

    private StorageInfo storageInfo;
}
