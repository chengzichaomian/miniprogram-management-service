/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.auditmanagement;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.PassFlag;

import lombok.Data;

/**
 * 记录列表响应
 *
 * @ClassName : RecordListResponse
 * @Description :
 * @author Zekun
 * @since 2022/3/21 15:28
 * @Version : V1.0
 */

@Data
public class RecordListResponse {
    private String mappName;

    private String mappId;

    private String tenantId;

    private String version;

    private PassFlag passFlag;

    private String approveOpinion;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    private List<String> hostAppNameList;
}
