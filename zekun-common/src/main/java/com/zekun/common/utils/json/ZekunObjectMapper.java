/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.json;

import java.time.Instant;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

/**
 * 序列化和反序列化处理
 *
 * @since 2022-4-7
 */
public class ZekunObjectMapper extends ObjectMapper {
    private static final long serialVersionUID = 1603058579365834627L;

    private static final Module MODULE = new SimpleModule() {
        private static final long serialVersionUID = 668016718912795421L;

        {
            // 此处设定默认的序列化/反序列化器
            addSerializer(Instant.class, new InstantSerializer());
            addDeserializer(Instant.class, new InstantDeserializer());
        }
    };

    /**
     * ZekunObjectMapper
     */
    public ZekunObjectMapper() {
        super();
        disableFailedOnEmptyBeans();
        registerModule(MODULE);
    }

    private void disableFailedOnEmptyBeans() {
        disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }
}
