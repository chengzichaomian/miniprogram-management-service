/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.appcenter;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunRuntimeException;

import com.alibaba.fastjson.JSON;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 管理小程序白名单信息的请求体
 *
 * @since 2022-03-12
 */
@Data
@Slf4j
public class AppWhiteListInfo {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序对应的白名单列表
     */
    private String whiteList;

    /**
     * Check white list.
     */
    public void checkWhiteList() {
        try {
            JSON.parseObject(whiteList);
        } catch (Exception e) {
            log.error("Failed to cast to JSONObject, caused by {}", e.getMessage());
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                "ZEKUN.PARAMETER.INVALID"));
        }
    }
}
