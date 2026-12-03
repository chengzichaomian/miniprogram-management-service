/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.webconfigure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * web安全配置，关闭csrf
 *
 * @since 2022-03-15
 */
@Configuration
@EnableWebSecurity
public class ServerSecurityConfiguration {
    /**
     * 配置拦截规则
     *
     * @param http HttpSecurity
     * @return SecurityFilterChain
     * @throws Exception 异常类
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable();
        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        return http.build();
    }
}
