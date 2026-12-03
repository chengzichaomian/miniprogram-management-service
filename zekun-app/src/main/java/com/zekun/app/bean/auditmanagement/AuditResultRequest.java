/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.auditmanagement;

import com.zekun.app.enums.PassFlag;

import lombok.Data;

/**
 * 审核结果
 *
 * @since Created in 2022/3/15 18:45
 * @Version V1.0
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
