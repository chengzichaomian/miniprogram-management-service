/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.account;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 删除帐户请求
 *
 * @since 2022-08-02
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DeleteAccountRequest {
    /**
     * 强制删除帐户，0：要做是否能删除的校验（默认）;1：不校验直接删除帐户相关信息
     */
    private int forceDelete;
}
