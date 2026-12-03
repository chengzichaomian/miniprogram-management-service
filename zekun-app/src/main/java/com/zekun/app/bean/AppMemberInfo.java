/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean;

import com.zekun.app.enums.MemberRole;
import com.zekun.app.enums.MemberStatus;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.time.Instant;

import lombok.Data;

/**
 * 小程序成员信息 bean
 *
 * @since 2022/3/18
 */
@Data
public class AppMemberInfo {
    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 小程序成员ID
     */
    private String mappMemberId;

    /**
     * 帐号ID
     */
    private String memberAccountId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 成员角色，DEV: 开发者；EXP: 体验者；OPER: 运营者；OWNER: 管理者
     */
    private MemberRole memberRole;

    /**
     * 成员状态，FORBIDDEN :正常 NORMAL:禁用
     */
    private MemberStatus status;

    /**
     * 创建时间
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;

    /**
     * 用户名称
     */
    private String memberAccountName;

    /**
     * 租户名称
     */
    private String tenantName;
}
