/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import com.zekun.server.service.storage.StorageInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 创建小程序请求
 *
 * @ClassName : CreateMiniAppReq
 * @Description :
 * @author Zekun
 * @since 2022/3/4 14:13
 * @Version : V1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CreateMiniAppReq {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序名称
     */
    private String mappName;

    /**
     * 小程序描述
     */
    private String mappDesc;

    /**
     * 小程序存储信息
     */
    private StorageInfo storageInfo;

    /**
     * 终端类型
     */
    private String endPoint;

    /**
     * 宿主APP标识（一个小程序只与一个宿主APP绑定）
     */
    private String hostAppId;
}
