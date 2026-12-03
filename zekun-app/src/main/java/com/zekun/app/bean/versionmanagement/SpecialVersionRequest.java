/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设置测试版本
 *
 * @since 2023/10/16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SpecialVersionRequest extends AuditActionRequest {
    /**
     * 关联的宿主应用Id列表
     */
    private List<String> hostAppIds;
}
