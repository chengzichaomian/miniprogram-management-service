/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.site;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.SiteStatus;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.time.Instant;

import lombok.Data;

/**
 * SiteJoinInfo
 *
 * @since 2023-08-15
 */
@Data
public class SiteJoinInfo {
    /**
     * ID
     */
    private String siteJoinInfoId;

    /**
     * 请求加密的租户ID
     */
    private String tenantId;

    /**
     * 被加盟的站点ID
     */
    private String siteId;

    /**
     * 站点状态
     *  ACTIVE: 有效  INACTIVE: 无效  DEPRECATED: 废弃
     */
    private SiteStatus status;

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
}
