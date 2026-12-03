/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.qrcode;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 二维码关键信息
 *
 * @since 2024-01-11
 */
@Setter
@Getter
public class QrCodeBean {
    private String id;

    private String label;

    private String mappId;

    private int qrCodeType;

    private String version;

    private String mappVersionId;

    private String launchPage;

    private String launchParams;

    private long expireTime;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyTime;
}
