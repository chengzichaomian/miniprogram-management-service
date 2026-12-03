/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.site;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.SiteStatus;

import lombok.Data;

/**
 * 站点基本信息
 *
 * @since 2023-8-14
 */
@Data
public class SiteInfo {
    /**
     * ID
     */
    private String siteInfoId;

    /**
     * 站点ID
     */
    private String siteId;

    /**
     * 站点的租户ID
     */
    private String tenantId;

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
