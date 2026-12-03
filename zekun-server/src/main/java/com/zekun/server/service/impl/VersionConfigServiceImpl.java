/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.versionmanagement.config.VersionConfigBean;
import com.zekun.server.bean.versionmanagement.config.SaveVersionConfigRequest;
import com.zekun.server.bean.versionmanagement.config.VersionConfigInfo;
import com.zekun.server.bean.versionmanagement.config.VersionConfigResponse;
import com.zekun.server.mapper.VersionConfigMapper;
import com.zekun.server.service.versionmanagement.VersionConfigService;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 版本启动参数管理相关实现
 *
 * @since 2023-10-28
 */
@Slf4j
@Service
@ProcessLog
public class VersionConfigServiceImpl implements VersionConfigService {
    @Autowired
    private VersionConfigMapper versionConfigMapper;

    @Override
    @Transactional(timeout = 10)
    public void saveVersionConfig(SaveVersionConfigRequest request) {
        List<VersionConfigInfo> configInfos = request.getConfigInfos();
        if (CollectionUtils.isEmpty(configInfos)) {
            versionConfigMapper.deleteConfigByVersionId(request.getMappVersionId());
            return;
        }

        checkConfigInfos(configInfos);

        versionConfigMapper.deleteConfigByVersionId(request.getMappVersionId());
        List<VersionConfigBean> versionConfigs = configInfos.stream().map(configInfo -> {
            VersionConfigBean versionConfigBean = new VersionConfigBean();
            BeanUtils.copyProperties(configInfo, versionConfigBean);
            versionConfigBean.setId(MiniAppUtils.getUUID());
            versionConfigBean.setMappVersionId(request.getMappVersionId());
            versionConfigBean.setCreateTime(Instant.now());
            return versionConfigBean;
        }).collect(Collectors.toList());
        versionConfigMapper.batchInsertVersionConfig(versionConfigs);
    }

    private void checkConfigInfos(List<VersionConfigInfo> configInfos) {
        configInfos.forEach(configInfo -> {
            if (StringUtils.isBlank(configInfo.getConfigName())) {
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    "ZEKUN.VERSION_CONFIG.NAME.EMPTY"));
            }
            if (StringUtils.isBlank(configInfo.getConfigValue())) {
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    "ZEKUN.VERSION_CONFIG.VALUE.EMPTY"));
            }
        });

        long keySize = configInfos.stream().map(VersionConfigInfo::getConfigName).distinct().count();
        if (keySize != configInfos.size()) {
            log.error("configInfos.configName must be different");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                "ZEKUN.VERSION_CONFIG.NAME.REPEAT"));
        }
    }

    @Override
    public VersionConfigResponse queryVersionConfig(String mappId, String versionId) {
        List<VersionConfigBean> versionConfigBeans = versionConfigMapper.queryVersionConfig(versionId);
        List<VersionConfigInfo> versionConfigs = versionConfigBeans.stream().map(versionConfigBean -> {
            VersionConfigInfo versionConfig = new VersionConfigInfo();
            BeanUtils.copyProperties(versionConfigBean, versionConfig);
            return versionConfig;
        }).collect(Collectors.toList());
        VersionConfigResponse versionConfigResponse = new VersionConfigResponse();
        versionConfigResponse.setMappId(mappId);
        versionConfigResponse.setMappVersionId(versionId);
        versionConfigResponse.setConfigInfos(versionConfigs);
        return versionConfigResponse;
    }
}
