/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.auditmanagement;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.app.enums.PassFlag;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.Data;

/**
 * 记录列表
 *
 * @ClassName : RecordListReponse
 * @Description : 审核记录响应体
 * @author Zekun
 * @since 2022/3/21 14:45
 * @Version : V1.0
 */
@Data
public class RecordListReponse {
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
