/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.appmanage;

import com.zekun.app.bean.ZekunPagingRequest;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @ClassName : AccountListRequest
 * @Description :
 * @author Zekun
 * @since : Created in 2022/3/9 10:31
 * @Version : V1.0
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class AccountListRequest extends ZekunPagingRequest {
    @ToString.Exclude
    private String userName;

    private String accountId;

    @ToString.Exclude
    private String email;

    private String searchValue;
}
