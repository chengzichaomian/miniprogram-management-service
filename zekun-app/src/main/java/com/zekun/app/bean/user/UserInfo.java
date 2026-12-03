/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * OperatorInfo上下文用户信息
 *
 * @since 2023-5-31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserInfo {
    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 租户名
     */
    private String tenantName;

    /**
     * 用户ID
     */
    @ToString.Exclude
    private String userId;

    /**
     * 用户名
     */
    @ToString.Exclude
    private String userName;

    /**
     * 账号ID
     */
    private String accountId;

    /**
     * 账号类型
     */
    private String accountType;
}
