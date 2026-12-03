/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.listener;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.etcd.ConfigLoader;
import com.zekun.common.etcd.client.EtcdClient;
import com.zekun.common.etcd.client.EtcdConfig;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.env.OriginTrackedMapPropertySource;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertyResolver;

import java.util.Map;

/**
 * 应用环境准备阶段的自定义监听器，用于在 Spring 容器启动前完成引导配置初始化。
 *
 * <p>职责：
 * <ol>
 *   <li>若配置了 etcd，则建立客户端连接；</li>
 *   <li>把 etcd 中的配置加载进应用配置上下文，并以最高优先级注入 Environment；</li>
 *   <li>注册 etcd 配置变更监听，实现配置热更新。</li>
 * </ol>
 *
 * @since 2023-08-31
 */
@Slf4j
public class ZekunEnvironmentPreparedEventListener implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {
    /**
     * etcd 属性源名称前缀。
     */
    private static final String ETCD_SOURCE_PREFIX = "MAGNO:ETCD:";

    /**
     * etcd 客户端是否已初始化。
     */
    private boolean isEtcdInitialized = false;

    /**
     * 处理环境准备事件。
     *
     * @param event 环境准备事件
     */
    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        ConfigurableEnvironment env = event.getEnvironment();

        // 初始化 etcd
        initEtcd(env);
        // 把全部应用配置加载到配置上下文
        env.getPropertySources().forEach(item -> {
            if (item instanceof OriginTrackedMapPropertySource) {
                for (String propName : ((OriginTrackedMapPropertySource) item).getPropertyNames()) {
                    ZekunConfigContext.get().load(propName, env.getProperty(propName));
                }
            }
        });

        // 若启用了 etcd，则从中加载配置
        if (isEtcdInitialized) {
            Map<String, Object> properties = ConfigLoader.loadEtcdProperties();
            // 刷新应用配置上下文
            ZekunConfigContext.get().load(properties);
            // 把 etcd 配置以最高优先级加入属性源
            env.getPropertySources().addFirst(
                    new OriginTrackedMapPropertySource(ETCD_SOURCE_PREFIX + ZekunConst.PATH_ROOT, properties));
            ConfigLoader.watchEtcdProperties();
        }
    }

    /**
     * 初始化 etcd 客户端；未配置时跳过。
     *
     * @param resolver 属性解析器
     */
    @SneakyThrows
    private void initEtcd(PropertyResolver resolver) {
        EtcdConfig config = new EtcdConfig(resolver);
        if (!config.initialized()) {
            log.warn("etcd is not configured, will ignore initialization");
            return;
        }

        EtcdClient.build(config);
        this.isEtcdInitialized = true;
    }
}
