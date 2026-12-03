/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.zekun.server.bean.device.MappDeviceInfo;
import com.zekun.server.bean.device.TenantDeviceInfo;

/**
 * 应用管理 Mapper
 *
 * @since 2022-3-3
 */
@Mapper
public interface DeviceManagementMapper {
    /**
     * 根据设备信息和租户查询记录
     *
     * @param tenantId 宿主应用的租户Id
     * @param deviceId 设备Id
     * @param platform 平台
     * @return 租户设备信息
     * @since 2024-01-05
     */
    List<TenantDeviceInfo> queryDeviceList(@Param("tenantId") String tenantId, @Param("deviceId") String deviceId, @Param("platform") String platform);

    /**
     * 根据小程序Id和设备信息查询记录
     *
     * @param mappId 小程序Id
     * @param deviceId 设备Id
     * @param platform 平台
     * @return 小程序设备信息
     * @since 2024-01-05
     */
    List<MappDeviceInfo> queryDeviceInfoByMappId(@Param("mappId") String mappId, @Param("deviceId") String deviceId, @Param("platform") String platform);

    /**
     * 更新设备最后一次使用时间
     *
     * @param id 唯一id
     * @since 2024-01-05
     */
    void updateDeviceLastTime(@Param("id") String id);

    /**
     * 更新设备最后一次使用时间
     *
     * @param mappDeviceInfo 设备信息
     * @since 2024-01-05
     */
    void insertDeviceInfo(MappDeviceInfo mappDeviceInfo);

    /**
     * 删除过期的设备信息
     *
     * @param deviceExpires 过期时间
     * @since 2024-01-05
     */
    void deleteExpiredDeviceInfo(@Param("deviceExpires") long deviceExpires);
}
