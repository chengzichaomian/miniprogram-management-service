/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.keymanagement;

import com.zekun.common.result.ZekunResult;

/**
 * KeyManagementService
 *
 * @since 2023-01-18
 */
public interface KeyManagementService {
    /**
     * 新增秘钥配置
     *
     * @return 更新成功或失败
     * @since 2023-1-13
     */
    ZekunResult insertKeysInfo();

    /**
     * 更新秘钥配置信息
     *
     * @return 更新成功或失败
     * @since 2023-1-13
     */
    ZekunResult updateKeysInfo();
}
