/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.locale;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 功能描述
 *
 * @since 2022-02-26
 */
@Configuration
public class I18Config implements WebMvcConfigurer {
    /**
     * 返回自定义语言处理
     *
     * @return LocaleResolver
     */
    @Bean
    public LocaleResolver localeResolver() {
        return new ZekunLocaleResolver();
    }
}
