/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.account;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 更新用户信息
 *
 * @since 2022-03-22
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UpdateMiniAccountRequest {
    private String tenantId;
    private String tenantName;
    @ToString.Exclude
    private String userId;
    @ToString.Exclude
    private String userName;
    private String status;
    @ToString.Exclude
    private String email;
    @ToString.Exclude
    private String phoneNumber;
}
