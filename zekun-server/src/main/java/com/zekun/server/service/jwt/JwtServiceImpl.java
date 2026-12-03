/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.jwt;

import com.zekun.common.rest.service.ZekunRestService;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * jwt服务实现
 *
 * @since 2022-08-31
 */
@Service
@Slf4j
public class JwtServiceImpl implements JwtService {
    @Value("${zekun.jwt.secret}")
    private String secret;

    @Autowired
    ZekunRestService zekunRestService;

    /**
     * 获取JWT秘钥
     *
     * @return String
     */
    @Override
    public String fetchJwtKey() {
        if (StringUtils.isEmpty(secret)) {
            log.error("JWT_SECRET_KEY is empty.");
            return "";
        }
        return secret;
    }
}
