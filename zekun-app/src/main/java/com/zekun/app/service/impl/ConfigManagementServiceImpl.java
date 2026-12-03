/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.zekun.app.bean.ConfigInfo;
import com.zekun.app.service.ConfigManagementService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.rest.service.ZekunRestService;

import static com.zekun.app.constants.RestConstants.GET_CONFIG_INFO_PATH;
import static com.zekun.app.constants.RestConstants.UPDATE_SIGNATURE_KEYS;

/**
 * 配置管理服务
 *
 * @since 2022-11-22
 */
@Service
public class ConfigManagementServiceImpl implements ConfigManagementService {

    @Value("${zekun.service.zekunServiceName}")
    private String zekunServiceName;

    @Autowired
    private ZekunRestService zekunRestService;

    private static class ZekunResultConfigInfoReference extends ParameterizedTypeReference<ZekunResult<ConfigInfo>> {
    }

    private static class ZekunResultReference extends ParameterizedTypeReference<ZekunResult> {
    }

    /**
     * 获取配置信息
     *
     * @return 配置信息
     * @throws ZekunException 异常
     * @since 2022-11-22
     */
    @Override
    public ZekunResult<ConfigInfo> getConfigInfo() throws ZekunException {
        return zekunRestService.doGet(zekunServiceName, GET_CONFIG_INFO_PATH, new ZekunResultConfigInfoReference());
    }

    /**
     * 更新秘钥配置信息
     *
     * @return 更新成功或失败
     * @throws ZekunException 异常
     * @since 2023-1-13
     */
    @Override
    public ZekunResult updateKeysInfo() throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, UPDATE_SIGNATURE_KEYS, null, new ZekunResultReference());
    }
}
