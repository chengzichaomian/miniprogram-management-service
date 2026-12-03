/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import com.zekun.server.bean.appcenter.AppListRequest;
import lombok.Data;

/**
 * 获取小程序最新版本的请求体
 *
 * @since 2022-03-17
 */
@Data
public class QueryLatestVersionRequest extends AppListRequest {
    /**
     * 小程序Id
     */
    String mappId;

}
