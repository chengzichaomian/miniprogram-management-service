/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.device;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 租户设备信息
 *
 * @since 2024-01-10
 */
@Getter
@Setter
@NoArgsConstructor
public class TenantDeviceInfo {
    /**
     * 宿主应用的租户ID
     */
    private String tenantId;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 平台
     */
    private String platform;

    public TenantDeviceInfo(String tenantId, String deviceId, String platform) {
        this.tenantId = tenantId;
        this.deviceId = deviceId;
        this.platform = platform;
    }
}
