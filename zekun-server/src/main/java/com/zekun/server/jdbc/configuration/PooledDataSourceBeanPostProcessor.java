/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.jdbc.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

/**
 * 数据库配置
 *
 * @since 2022 /10/13
 */
@Slf4j
public class PooledDataSourceBeanPostProcessor implements BeanPostProcessor {
    /**
     * Post process after initialization object
     *
     * @param bean     bean
     * @param beanName bean name
     * @return the object
     * @throws BeansException beans exception
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DataSource) {
            DataSource dataSource = (DataSource) bean;
            preConnect(dataSource);
        }

        return bean;
    }

    /**
     * Post process before initialization object
     *
     * @param bean     bean
     * @param beanName bean name
     * @return the object
     * @throws BeansException beans exception
     */
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    /**
     * Pre connect *
     *
     * @param dataSource data source
     */
    private void preConnect(DataSource dataSource) {
        Connection connection = null;
        try {
            // Trigger JDBC connection pool creation.
            log.info("Begin to Pre-connection to db server");
            long beginTime = System.currentTimeMillis();
            connection = dataSource.getConnection();
            long constTime = System.currentTimeMillis() - beginTime;
            log.info(String.format(Locale.ENGLISH, "Pre-connection to db server successfully, const %s ms",
                    constTime));
        } catch (SQLException ex) {
            log.error("Failed to Pre-connection to db server");
        } finally {
            if (connection != null) {
                try {
                    // Return the connection to the pool.
                    connection.close();
                } catch (SQLException ex) {
                    log.error("Failed to Pre-connection to db server");
                }
            }
        }
    }
}
