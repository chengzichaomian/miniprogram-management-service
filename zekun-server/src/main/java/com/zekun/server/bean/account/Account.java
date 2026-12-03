/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.account;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;

/**
 * 帐号 Bean
 *
 * @author Zekun
 * @since 2022-02-08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Account {
    @ToString.Exclude
    private String accountId;
    private String tenantId;
    private String tenantName;
    @ToString.Exclude
    private String userId;
    @ToString.Exclude
    private String userName;
    private String accountType;
    private String accountClass;
    private String status;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant statusTime;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant modifyTime;

    @ToString.Exclude
    private String email;

    @ToString.Exclude
    private String phoneNumber;
}
