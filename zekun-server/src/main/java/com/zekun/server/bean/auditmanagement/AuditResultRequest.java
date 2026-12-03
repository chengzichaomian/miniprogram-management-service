/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.auditmanagement;

import com.zekun.server.enums.PassFlag;

import lombok.Data;

/**
 * 审核结果请求
 *
 * @ClassName : AuditResultRequest
 * @Description :
 * @author Zekun
 * @Version : V1.0
 * @since 2022/3/15 19:15
 */

@Data
public class AuditResultRequest {
    private String mappId;

    private String mappApplicationId;

    private String mappVersionId;

    private String modifyAccountId;

    private String approveOpinion;

    private PassFlag passFlag;
}
