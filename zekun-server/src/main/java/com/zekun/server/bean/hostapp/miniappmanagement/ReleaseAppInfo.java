/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppPackage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 已上线小程序信息 Bean
 *
 * @since 2022-03-16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(callSuper = true)
public class ReleaseAppInfo extends MiniAppInfo {
    /**
     * 当前线上版本
     */
    private String version;

    /**
     * 小程序包信息
     */
    private MiniAppPackage packageInfo;

    /**
     * 小程序ownerName
     */
    private String ownerName;
}
