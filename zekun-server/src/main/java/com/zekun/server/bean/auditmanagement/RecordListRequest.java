/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.auditmanagement;

import com.zekun.server.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 记录请求
 *
 * @ClassName : RecordListRequest
 * @Description :
 * @author Zekun
 * @Version : V1.0
 * @since 2022/3/21 15:25
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RecordListRequest extends ZekunPagingRequest {
    private String mappName;

    private String mappId;

    private String version;

    private String searchValue;
}
