/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server;

import com.zekun.common.listener.ZekunEnvironmentPreparedEventListener;
import com.zekun.common.rest.client.InnerRestTemplateBuilder;
import com.zekun.common.rest.client.RestTemplateFactory;
import com.zekun.server.service.storage.minio.MinioClientCondition;
import com.zekun.server.service.storage.minio.MinioClientFactory;
import com.zekun.server.webconfigure.ServerSecurityConfiguration;

import io.minio.MinioClient;
import io.minio.errors.MinioException;
import lombok.extern.slf4j.Slf4j;

import org.apache.hc.core5.ssl.SSLContexts;
import org.mybatis.spring.annotation.MapperScan;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Application start up
 *
 * @since 2022-01-18
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.zekun"})
@MapperScan("com.zekun.server.mapper")
@Slf4j
@EnableScheduling
public class ApplicationStartup {
    /*
     * springboot加固项：
     * 规则2.2.10：关闭会话facade回收重利用功
     * 规则2.2.16：禁用额外的路径分隔符
     * 规则2.2.17：禁用自定义头状态信息
     */
    static {
        System.setProperty("org.apache.catalina.connector.RECYCLE_FACADES", "true");
        System.setProperty("org.apache.catalina.connector.CoyoteAdapter.ALLOW_BACKSLASH", "false");
        System.setProperty("org.apache.tomcat.util.buf.UDecoder.ALLOW_ENCODED_SLASH", "false");
        System.setProperty("org.apache.coyote.USE_CUSTOM_STATUS_MSG_IN_HEADER", "false");
        System.setProperty("org.apache.catalina.STRICT_SERVLET_COMPLIANCE", "true");
    }

    @Bean(name = "inner-rest-template")
    RestTemplate restTemplate() throws Exception {
        InnerRestTemplateBuilder builder =
                new InnerRestTemplateBuilder(SSLContexts.custom().loadTrustMaterial((chain, authType) -> true).build());
        return builder.build();
    }

    @Bean(name = "ssl-rest-template")
    RestTemplate restTemplate(@Autowired RestTemplateFactory restTemplateFactory) throws RestClientException {
        return restTemplateFactory.getRestTemplate();
    }

    @Conditional(MinioClientCondition.class)
    @Bean(name = "minio-client")
    MinioClient buildMinioClient(@Autowired MinioClientFactory minioClientFactory) throws MinioException {
        return minioClientFactory.buildMinioClient();
    }

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ApplicationStartup.class);
        app.addListeners(new ZekunEnvironmentPreparedEventListener());
        app.run(args);
    }

    /**
     * Web security config
     *
     * @since 2021/2/2
     */
    @Configuration
    @Import({ServerSecurityConfiguration.class})
    public static class WebSecurityConfig {
    }
}
