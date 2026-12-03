/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * sdk接口header中的信息
 *
 * @since 2022-03-17
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SdkHeaderRequest {
    /**
     * 三方Id
     */
    String thirdPartyId;

    /**
     * 设备Id
     */
    String deviceId;

    /**
     * 平台Id
     */
    String platformId;
}
