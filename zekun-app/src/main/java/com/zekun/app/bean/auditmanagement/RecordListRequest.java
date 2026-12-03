/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.auditmanagement;

import com.zekun.app.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 记录列表
 *
 * @ClassName : RecordListRequest
 * @Description : 审核记录请求体
 * @author Zekun
 * @since 2022/3/21 14:49
 * @Version : V1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RecordListRequest extends ZekunPagingRequest {
    private String mappName;

    private String mappId;

    private String version;

    private String searchValue;
}
