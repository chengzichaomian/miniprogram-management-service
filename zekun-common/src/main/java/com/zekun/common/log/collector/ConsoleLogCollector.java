/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.log.collector;

import com.zekun.common.log.data.LogData;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 控制台日志输出
 *
 * @since 2023-01-12
 */
@Component
public class ConsoleLogCollector implements LogCollector {
    @Override
    public void collect(LogData data) {
        Logger logger = LoggerFactory.getLogger(data.getLoggerName());
        try {
            logger.info(new ObjectMapper().writeValueAsString(data));
        } catch (JsonProcessingException e) {
            logger.error("change logdata to String error, JsonProcessingException");
        }
    }
}
