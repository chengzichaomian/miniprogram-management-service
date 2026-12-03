/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.appcenter;

import lombok.Data;

/**
 * 管理小程序白名单信息的实体
 *
 * @since 2022-03-12
 */

@Data
public class WhiteListInfo {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序对应的白名单列表
     */
    private String whiteList;
}
