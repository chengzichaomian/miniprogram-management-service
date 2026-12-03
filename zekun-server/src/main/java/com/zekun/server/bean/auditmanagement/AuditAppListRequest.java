/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.auditmanagement;

import com.zekun.server.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理员查询所有待审核小程序的请求体
 *
 * @since 2022-3-14
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class AuditAppListRequest extends ZekunPagingRequest {
    @ToString.Exclude
    private String userName;

    private String mappName;

    private String mappId;

    private String auditVersion;

    private String searchValue;

    private String timeSort;
}
