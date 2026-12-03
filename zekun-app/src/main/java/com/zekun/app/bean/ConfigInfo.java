/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean;

import lombok.Data;

/**
 * 配置信息
 *
 * @since 2022-11-22
 */
@Data
public class ConfigInfo {
    /**
     * 企业配置信息
     */
    private EnterpriseInfo enterpriseInfo;

    /**
     * 小程序配置信息
     */
    private MiniAppConfigInfo miniAppConfigInfo;

}
