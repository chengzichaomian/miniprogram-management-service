/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean;

import java.time.Instant;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zekun.app.enums.AppStatus;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import lombok.Data;
import lombok.ToString;

/**
 * 账号信息
 *
 * @ClassName : AccountInfo
 * @Description :
 * @author Zekun
 * @since 2022/3/9 10:35
 * @Version : V1.0
 */

@Data
public class AccountInfo {
    /**
     * 账号名
     */
    @ToString.Exclude
    private String userName;

    /**
     * 账号ID
     */
    private String accountId;

    /**
     * email
     */
    @ToString.Exclude
    private String email;

    /**
     * 账户分类
     */
    private String accountClass;

    /**
     * 账号身份
     */
    private String accountType;

    /**
     * 账户状态，ACTIVE :正常 INACTIVE:无效
     */
    private AppStatus status;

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

    @ToString.Exclude
    private String phoneNumber;
}
