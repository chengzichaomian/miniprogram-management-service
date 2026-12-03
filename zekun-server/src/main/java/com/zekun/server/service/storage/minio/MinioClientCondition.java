/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage.minio;

import static com.zekun.common.consts.ZekunConst.STORAGE_MINIO;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * 实现 MinioClient Bean 注入条件
 *
 * @since 2022-11-28
 */
public class MinioClientCondition implements Condition {

    /**
     * 重写 matches 方法
     *
     * @param context ConditionContext
     * @param metadata AnnotatedTypeMetadata
     * @return 是否需要注入 MinioClient Bean
     */
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        Environment environment = context.getEnvironment();
        String storageMode = environment.getProperty("zekun.upload.storage.mode");
        return STORAGE_MINIO.equals(storageMode);
    }
}
