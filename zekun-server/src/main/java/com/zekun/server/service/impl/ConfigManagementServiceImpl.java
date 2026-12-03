/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.server.bean.ConfigInfo;
import com.zekun.server.bean.ConfigInfoBean;
import com.zekun.server.bean.EnterpriseInfo;
import com.zekun.server.bean.MiniAppConfigInfo;
import com.zekun.server.mapper.ConfigInfoMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.zekun.server.service.ConfigManagementService;

/**
 * 配置管理
 *
 * @since 2023-1-13
 */
@Service
@ProcessLog
public class ConfigManagementServiceImpl implements ConfigManagementService {
    @Autowired
    ConfigInfoMapper configInfoMapper;

    @Override
    public ZekunResult<ConfigInfo> getConfigInfo() {
        // 获取集成方信息
        EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        enterpriseInfo.setEnterpriseLoginUrl(ZekunConfigContext.get().getLoginUrl());
        enterpriseInfo.setIntegrator(ZekunConfigContext.get().getIntegrator());
        // 获取小程序配置
        MiniAppConfigInfo miniAppConfigInfo = new MiniAppConfigInfo();
        miniAppConfigInfo.setMaxResourceQuantity(ZekunConfigContext.get().getMaxResourceQuantity());
        miniAppConfigInfo.setPictureSize(ZekunConfigContext.get().getImageMaxSize());
        miniAppConfigInfo.setSignature(ZekunConfigContext.get().getUploadSignature());
        miniAppConfigInfo.setPeriodReportTime(ZekunConfigContext.get().getPeriodReportTime());
        miniAppConfigInfo.setMaxLogTimeSpan(ZekunConfigContext.get().getMaxLogTimeSpan());
        miniAppConfigInfo.setMaxLogCacheCount(ZekunConfigContext.get().getMaxLogCacheCount());

        // 配置信息
        ConfigInfo configInfo = new ConfigInfo();
        configInfo.setEnterpriseInfo(enterpriseInfo);
        configInfo.setMiniAppConfigInfo(miniAppConfigInfo);
        return ZekunResultBuilder.successWithData(configInfo, ZekunResultType.SUCCESS);
    }

    /**
     * 获取配置信息
     *
     * @param configName String
     * @return 配置信息
     * @since 2023-1-13
     */
    @Override
    public ConfigInfoBean getConfigInfoByName(String configName) {
        return configInfoMapper.getConfigInfoByName(configName);
    }

    /**
     * 新增配置信息
     *
     * @param configInfoBean 配置信息
     * @since 2023-1-13
     */
    @Override
    public void insertConfigInfo(ConfigInfoBean configInfoBean) {
        configInfoMapper.insertConfigInfo(configInfoBean);
    }

    /**
     * 更新配置信息
     *
     * @param configInfoBean 配置信息
     * @since 2023-1-13
     */
    @Override
    public void updateConfigInfo(ConfigInfoBean configInfoBean) {
        configInfoMapper.updateConfigInfo(configInfoBean);
    }
}
