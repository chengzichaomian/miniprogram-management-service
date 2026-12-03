/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.jdbc.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 数据库连接预处理配置
 *
 * @since 2022/10/13
 */
@Configuration
@ConditionalOnClass({DataSource.class, EmbeddedDatabaseConnection.class})
public class DataSourcePreConnectConfiguration {
    /**
     * 数据源初始化前执行连接预热
     *
     * @return PooledDataSourceBeanPostProcessor
     */
    @Bean
    public PooledDataSourceBeanPostProcessor tomcatJdbcPooledDataSourceBeanPostProcessor() {
        return new PooledDataSourceBeanPostProcessor();
    }
}
