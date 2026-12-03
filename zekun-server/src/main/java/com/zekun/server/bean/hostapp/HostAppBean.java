/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.HostAppStatus;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.server.service.storage.StorageInfo;

import lombok.Data;

import java.time.Instant;

/**
 * 宿主应用关键信息
 *
 * @since 2023-06-08
 */
@Data
public class HostAppBean {
    /**
     * 宿主应用编号
     */
    private String hostAppId;

    /**
     * 租户编号
     */
    private String tenantId;

    /**
     * 站点编号
     */
    private String siteId;

    /**
     * 宿主应用名称
     */
    private String hostAppName;

    /**
     * 宿主应用所属企业信息
     */
    private String enterpriseName;

    /**
     * 宿主应用描述
     */
    private String hostAppDesc;

    /**
     * 宿主应用类型
     */
    private String hostAppType;

    /**
     * 宿主应用存储logo的Id
     */
    private String hostAppStorageId;

    /**
     * 宿主应用存储信息
     */
    private StorageInfo storageInfo;

    /**
     * 宿主应用存储logo
     */
    private String hostAppLogo;

    /**
     * 图片资源路径
     */
    private String objectUrl;

    /**
     * 图片资源路径存储的key
     */
    private String hostAppObjectKey;

    /**
     * 最后一次状态变更时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant statusTime;

    /**
     * 宿主状态：ACTIVE; INACTIVE
     */
    private HostAppStatus status;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * 修改时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyTime;
}
