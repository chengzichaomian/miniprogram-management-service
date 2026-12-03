/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service;

import com.zekun.app.bean.ConfigInfo;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

/**
 * 配置管理
 *
 * @since 2022-11-22
 */

public interface ConfigManagementService {
    /**
     * 获取配置信息
     *
     * @return 配置信息
     * @throws ZekunException 异常
     * @since 2022-11-22
     */
    ZekunResult<ConfigInfo> getConfigInfo() throws ZekunException;

    /**
     * 更新秘钥配置信息
     *
     * @return 更新成功或失败
     * @throws ZekunException 异常
     * @since 2023-1-13
     */
    ZekunResult updateKeysInfo() throws ZekunException;
}
