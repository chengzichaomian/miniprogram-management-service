/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import lombok.Data;

/**
 * 下线版本请求
 *
 * @ClassName : OfflineVersionRequest
 * @Description :
 * @author Zekun
 * @since 2022/3/24 9:32
 * @Version : V1.0
 */
@Data
public class OfflineVersionRequest {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序版本Id
     */
    private String mappVersionId;

    /**
     * 下架原因
     */
    private String offlineReason;
}
