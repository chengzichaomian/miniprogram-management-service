/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.versionmanagement;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.versionmanagement.BackToPreVersionRequest;
import com.zekun.server.bean.versionmanagement.OfflineVersionRequest;

/**
 * 发布版本操作
 *
 * @since 2022-3-31
 */
public interface ReleaseVersionService {
    /**
     * 开发者下架版本
     *
     * @param offlineVersionRequest OfflineVersionRequest
     * @return ZekunResult
     * @since 2022-3-23
     */
    ZekunResult offlineAppVersion(OfflineVersionRequest offlineVersionRequest);

    /**
     * 开发者回退上一发布版本
     *
     * @param backToPreVersionRequest BackToPreVersionRequest
     * @return ZekunResult
     * @since 2022-3-25
     */
    ZekunResult backToPreAppVersion(BackToPreVersionRequest backToPreVersionRequest);
}
