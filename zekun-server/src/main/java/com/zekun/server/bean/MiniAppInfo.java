/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import java.util.List;

import com.zekun.server.bean.hostapp.HostAppInfoWithoutBundle;
import com.zekun.server.service.storage.StorageInfo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 小程序关键信息
 *
 * @since 2022-3-2
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MiniAppInfo extends MiniApp {
    /**
     * 小程序LOGO
     */
    private String mappLogo;

    /**
     * logo存储信息
     */
    private StorageInfo storageInfo;

    /**
     * 小程序绑定的宿主APP
     */
    private List<HostAppInfoWithoutBundle> hostAppInfo;

    /**
     * 线上版本号
     */
    private String version;

    /**
     * 设置小程序信息
     *
     * @param miniAppInfo miniAppInfo
     */
    public void fillMiniAppInfo(MiniAppInfo miniAppInfo) {
        this.setCreateTime(miniAppInfo.getCreateTime());
        this.setMappDesc(miniAppInfo.getMappDesc());
        this.setReleaseStatus(miniAppInfo.getReleaseStatus());
        this.setMappId(miniAppInfo.getMappId());
        this.setMappLogo(miniAppInfo.getMappLogo());
        this.setMappName(miniAppInfo.getMappName());
        this.setOwnerAccountId(miniAppInfo.getOwnerAccountId());
        this.setStatus(miniAppInfo.getStatus());
        this.setTenantId(miniAppInfo.getTenantId());
        this.setMappSlogan(miniAppInfo.getMappSlogan());
        this.setModifyTime(miniAppInfo.getModifyTime());
        this.setServiceRegionType(miniAppInfo.getServiceRegionType());
        this.setStatusTime(miniAppInfo.getStatusTime());
        this.setSuspendService(miniAppInfo.getSuspendService());
        this.setEndPoint(miniAppInfo.getEndPoint());
        this.setSuspendServiceDate(miniAppInfo.getSuspendServiceDate());
        this.setStorageInfo(miniAppInfo.getStorageInfo());
        this.setMappAverageRatings(miniAppInfo.getMappAverageRatings());
        this.setHostAppInfo(miniAppInfo.getHostAppInfo());
        this.setVersion(miniAppInfo.getVersion());
    }
}
