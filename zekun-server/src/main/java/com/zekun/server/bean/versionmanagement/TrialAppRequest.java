/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import com.zekun.server.bean.appcenter.AppListRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询体验版本请求体
 *
 * @since 2022-4-18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrialAppRequest extends AppListRequest {
    private String mappId;

    private String version;

    private String sign;
}
