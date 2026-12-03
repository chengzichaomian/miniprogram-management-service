/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.device;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 小程序设备信息
 *
 * @since 2024-01-10
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class MappDeviceInfo extends TenantDeviceInfo {
    /**
     * 自动ID
     */
    private String id;

    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 最后一次使用时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant lastTime;

    /**
     * 有参构造器
     *
     * @param id 自动id
     * @param mappId 小程序id
     * @param tenantId 宿主应用的租户Id
     * @param deviceId 设备Id
     * @param platform 平台
     */
    public MappDeviceInfo(String id, String mappId, String tenantId, String deviceId, String platform) {
        super(tenantId, deviceId, platform);
        this.id = id;
        this.mappId = mappId;
    }
}
