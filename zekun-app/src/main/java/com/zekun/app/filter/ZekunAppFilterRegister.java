/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.filter;

import javax.servlet.Filter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.zekun.common.filter.InterfaceLogFilter;
import com.zekun.common.filter.LanguageFilter;

/**
 * ZekunApp过滤器注册
 *
 * @since 2022-03-11
 */
@Configuration
public class ZekunAppFilterRegister implements WebMvcConfigurer {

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
        registrationBean.setOrder(3);
        registrationBean.addUrlPatterns("/zekun-cloud/api/web/*");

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
     * /api/web接口过滤器
     *
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean csrfVerifyFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setName("csrfVerifyFilter");
        registrationBean.setFilter(new DelegatingFilterProxy("csrfVerifyFilter"));
        registrationBean.setOrder(1);
        registrationBean.addUrlPatterns("/zekun-cloud/api/web/account-management/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/web/miniapp-manager/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/web/miniapp-service/*");
        registrationBean.addUrlPatterns("/zekun-cloud/api/web/config-management/v1/updateKeyInfo");

        return registrationBean;
    }

    /**
     * /api/web请求过滤器注册
     *
     * @return Filter
     */
    @Bean
    public Filter csrfVerifyFilter() {
        return new CsrfVerifyFilter();
    }

    /**
     * 接口日志过滤器注册
     *
     * @return 日志过滤器
     */
    @Bean
    public FilterRegistrationBean logFilterRegister() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setName("interfaceLogFilter");
        registrationBean.setFilter(new DelegatingFilterProxy("interfaceLogFilter"));
        registrationBean.setOrder(2);
        registrationBean.addUrlPatterns("/zekun-cloud/api/*");

        return registrationBean;
    }

    /**
     * 日志过滤器
     *
     * @return 日志过滤器
     */
    @Bean
    public Filter interfaceLogFilter() {
        return new InterfaceLogFilter();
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
