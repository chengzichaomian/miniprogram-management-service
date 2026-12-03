/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appmanage;

import com.zekun.server.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 帐户管理请求
 *
 * @ClassName : AccountManageRequest
 * @Description : 超管查询所有账号请求体
 * @author Zekun
 * @since 2022/3/9 18:07
 * @Version : V1.0
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class AccountManageRequest extends ZekunPagingRequest {
    @ToString.Exclude
    private String userName;

    private String accountId;

    @ToString.Exclude
    private String email;

    private String searchValue;
}
