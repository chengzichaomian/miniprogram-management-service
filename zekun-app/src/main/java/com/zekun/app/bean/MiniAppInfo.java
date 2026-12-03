/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import com.zekun.app.bean.hostapp.HostAppInfo;
import com.zekun.app.enums.AppStatus;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.Data;

/**
 * 小程序关键信息
 *
 * @since 2022-3-1
 */

@Data
public class MiniAppInfo {
    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 小程序名称
     */
    private String mappName;

    /**
     * 小程序描述
     */
    private String mappDesc;

    /**
     * 小程序LOGO
     */
    private String mappLogo;

    /**
     * 应用状态，ACTIVE :正常 INACTIVE:无效
     */
    private AppStatus status;

    /**
     * 图片资源路径
     */
    private String objectUrl;

    /**
     * logo存储Id
     */
    private String mappStorageId;

    /**
     * 使用场景'1：C端 2：B端'
     */
    private Integer endPoint;

    /**
     * 小程序平均分
     */
    private Double mappAverageRatings;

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
     * 应用发布状态 0：未发布 1：已发布
     */
    private Integer releaseStatus;

    /**
     * 小程序ownerId
     */
    private String ownerAccountId;

    /**
     * 服务暂停状态 -- 0：未暂停服务 | 1：系统更新维护 | 2：系统故障 | 3：其他原因
     */
    private Integer suspendService;

    /**
     * 服务暂停时间（服务未被暂停时时间为空）
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant suspendServiceDate;

    /**
     * 小程序绑定的宿主APP
     */
    private List<HostAppInfo> hostAppInfo;
}
