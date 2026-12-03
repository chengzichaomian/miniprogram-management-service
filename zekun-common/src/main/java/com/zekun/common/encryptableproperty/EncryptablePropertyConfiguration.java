/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.encryptableproperty;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyDetector;
import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyFilter;
import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyResolver;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * springboot配置文件系统内置属性的解密处理
 *
 * @since 2022-02-09
 */
@Configuration
public class EncryptablePropertyConfiguration {
    /**
     * 对数据源中敏感信息进行加密处理需要复写过滤接口
     *
     * @return EncryptablePropertyFilter encryptable property filter
     */
    @Bean(name = "encryptablePropertyFilter")
    public EncryptablePropertyFilter encryptablePropertyFilter() {
        return new EncryptablePropertyFilterImp();
    }

    /**
     * 对数据源中敏感信息进行加密处理需要复写检测接口
     *
     * @return EncryptablePropertyDetector encryptable property detector
     */
    @Bean(name = "encryptablePropertyDetector")
    public EncryptablePropertyDetector encryptablePropertyDetector() {
        return new EncryptablePropertyDetectorImp();
    }

    /**
     * 对数据源中敏感信息进行加密处理需要复写解析接口
     *
     * @return EncryptablePropertyResolver encryptable property resolver
     */
    @Bean(name = "encryptablePropertyResolver")
    public EncryptablePropertyResolver encryptablePropertyResolver() {
        return new EncryptablePropertyResolverImp();
    }
}
