/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.runner;

import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.server.service.keymanagement.KeyManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 启动完成执行
 *
 * @since 2023-1-22
 */
@Component
@Slf4j
public class ZekunApplicationRunner implements ApplicationRunner {
    private final ExecutorService executorService = new ThreadPoolExecutor(
        1,
        1,
        1,
        TimeUnit.SECONDS,
        new LinkedBlockingDeque<>(),
        Executors.defaultThreadFactory(),
        new ThreadPoolExecutor.DiscardOldestPolicy());

    @Autowired
    KeyManagementService keyManagementService;

    /**
     * Callback used to run the bean.
     *
     * @param args incoming application arguments
     */
    @Override
    public void run(ApplicationArguments args) {
        if (ZekunConfigContext.get().getUploadSignature()) {
            executorService.submit(() -> {
                log.info("Initialize key information.");
                keyManagementService.insertKeysInfo();
            });
        }
    }
}
