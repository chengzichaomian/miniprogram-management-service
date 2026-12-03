/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.hostapp;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

/**
 * 宿主应用关键信息
 *
 * @since 2023-06-08
 */
@Setter
@Getter
public class HostAppInfo {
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
     * 宿主状态：ACTIVE; INACTIVE
     */
    private String status;

    /**
     * 宿主应用所属企业信息
     */
    private String enterpriseName;

    /**
     * 宿主应用所属企业信息
     */
    private String hostAppType;

    /**
     * 宿主应用描述
     */
    private String hostAppDesc;

    /**
     * 宿主应用存储logo的Id
     */
    private String hostAppStorageId;

    /**
     * 宿主应用logo
     */
    private String hostAppLogo;

    /**
     * 最后一次状态变更时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant statusTime;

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

    /**
     * 宿主应用下的bundle信息
     */
    private List<HostAppBundleInfo> bundles;
}
