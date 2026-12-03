/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.filter;

import com.zekun.common.filter.InterfaceLogFilter;
import com.zekun.common.filter.LanguageFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.Filter;

/**
 * ZekunServer过滤器注册
 *
 * @since 2022-03-11
 */
@Configuration
public class ZekunServerFilterRegister implements WebMvcConfigurer {
    /**
     * 接口请求过滤器
     *
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean interfaceAuthFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setFilter(new DelegatingFilterProxy("interfaceAuthFilter"));
        registrationBean.setName("interfaceAuthFilter");
        registrationBean.setOrder(4);
        registrationBean.addUrlPatterns("/zekun-cloud/api/app/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/inner/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/open/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/ide/*");

        return registrationBean;
    }

    /**
     * 租户管理模式过滤器
     *
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean tenantModeFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setFilter(new DelegatingFilterProxy("tenantModeFilter"));
        registrationBean.setName("tenantModeFilter");
        registrationBean.setOrder(5);
        registrationBean.addUrlPatterns("/zekun-cloud/api/inner/*");

        return registrationBean;
    }

    /**
     * 接口请求过滤器注册
     *
     * @return Filter
     */
    @Bean
    public Filter interfaceAuthFilter() {
        return new InterfaceAuthFilter();
    }

    /**
     * 租户管理模式过滤器注册
     *
     * @return Filter
     */
    @Bean
    public Filter tenantModeFilter() {
        return new TenantModeFilter();
    }

    /**
     * 接口日志过滤器注册
     *
     * @return 接口日志过滤器注册
     */
    @Bean
    public FilterRegistrationBean interfaceLogFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setFilter(new DelegatingFilterProxy("interfaceLogFilter"));
        registrationBean.setName("interfaceLogFilter");
        registrationBean.setOrder(2);
        registrationBean.addUrlPatterns("/zekun-cloud/api/app/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/inner/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/open/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/ide/*");

        return registrationBean;
    }

    /**
     * 接口日志过程器
     *
     * @return 接口日志过滤器
     */
    @Bean
    public Filter interfaceLogFilter() {
        return new InterfaceLogFilter();
    }

    /**
     * SDK接口过滤器注册
     *
     * @return SDK接口过滤器注册
     */
    @Bean
    public FilterRegistrationBean sdkAuthFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setFilter(new DelegatingFilterProxy("sdkAuthFilter"));
        registrationBean.setName("sdkAuthFilter");
        registrationBean.setOrder(3);
        registrationBean.addUrlPatterns("/zekun-cloud/api/app/*");

        return registrationBean;
    }

    /**
     * SDK接口过程器
     *
     * @return SDK接口过滤器
     */
    @Bean
    public Filter sdkAuthFilter() {
        return new SdkAuthFilter();
    }

    /**
     * 语言设置过滤器
     *
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean languageFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setFilter(new DelegatingFilterProxy("languageFilter"));
        registrationBean.setName("languageFilter");
        registrationBean.setOrder(1);
        registrationBean.addUrlPatterns("*");

        return registrationBean;
    }

    /**
     * 语言设置过程器
     *
     * @return 语言设置过程器
     */
    @Bean
    public Filter languageFilter() {
        return new LanguageFilter();
    }
}
