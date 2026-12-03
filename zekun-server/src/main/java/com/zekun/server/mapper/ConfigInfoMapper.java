/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.zekun.server.bean.ConfigInfoBean;

/**
 * 配置信息mapper
 *
 * @since 2022-11-22
 */
@Mapper
public interface ConfigInfoMapper {
    /**
     * 获取配置信息
     *
     * @param configName String
     * @return ConfigInfoBean
     */
    ConfigInfoBean getConfigInfoByName(@Param("configName") String configName);

    /**
     * 新增配置信息配置信息
     *
     * @param configInfo 要更新的配置项参数
     */
    void insertConfigInfo(@Param("configInfo") ConfigInfoBean configInfo);

    /**
     * 更新配置信息
     *
     * @param configInfo 要更新的配置项参数
     */
    void updateConfigInfo(@Param("configInfo") ConfigInfoBean configInfo);
}