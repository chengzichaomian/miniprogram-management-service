/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import lombok.Data;

/**
 * 企业配置
 *
 * @since 2022-11-22
 */
@Data
public class EnterpriseInfo {
    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * 企业登录URL
     */
    private String enterpriseLoginUrl;

    /**
     * 集成方
     */
    private String integrator;
}
