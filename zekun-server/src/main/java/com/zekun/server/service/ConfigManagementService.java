/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.ConfigInfo;
import com.zekun.server.bean.ConfigInfoBean;

/**
 * 配置管理接口
 *
 * @since 2022-11-22
 */
public interface ConfigManagementService {
    /**
     * 获取配置信息
     *
     * @return 配置信息
     * @since 2022-11-22
     */
    ZekunResult<ConfigInfo> getConfigInfo();

    /**
     * 获取配置信息
     *
     * @param configName String
     * @return 配置信息
     * @since 2023-1-13
     */
    ConfigInfoBean getConfigInfoByName(String configName);

    /**
     * 新增配置信息
     *
     * @param configInfoBean 配置信息
     * @since 2023-1-13
     */
    void insertConfigInfo(ConfigInfoBean configInfoBean);

    /**
     * 更新配置信息
     *
     * @param configInfoBean ConfigInfoBean
     * @since 2023-1-13
     */
    void updateConfigInfo(ConfigInfoBean configInfoBean);
}
