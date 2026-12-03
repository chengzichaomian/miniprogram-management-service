/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 小程序成员扩展信息
 *
 * @since 2023/06/14
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class AppMemberExtendInfo extends AppMemberInfo {
    /**
     * 账号名称
     */
    private String memberAccountName;

    /**
     * 租户名称
     */
    private String tenantName;
}
