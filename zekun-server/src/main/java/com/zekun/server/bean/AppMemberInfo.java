/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;
import com.zekun.server.enums.MemberRole;
import com.zekun.server.enums.MemberStatus;

import lombok.Data;

/**
 * 小程序成员信息
 *
 * @ClassName : AppMemberInfo
 * @Description :
 * @author Zekun
 * @since 2022/3/9 11:22
 * @Version : V1.0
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

}


