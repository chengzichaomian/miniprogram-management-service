/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.etcd;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.etcd.client.EtcdClient;
import com.zekun.common.etcd.client.EtcdClientFactory;
import com.zekun.common.exception.ZekunRuntimeException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * util to load etcd configurations
 *
 * @since 2023-11-15
 */
public class ConfigLoader {
    private static final Logger LOG = LoggerFactory.getLogger(ConfigLoader.class);

    /**
     * build property source from etcd configurations
     *
     * @return property source
     */
    public static Map<String, Object> loadEtcdProperties() {
        EtcdClient client = getEtcdClient();
        // container to hold all build config items
        Map<String, ConfigItemValue> configs = new LinkedHashMap<>();
        Optional<String> op = client.getProperty();
        if (!op.isPresent()) {
            LOG.error("required etcd config path {} not exist or read failed, please check", client.getFullEtcdKey());
        } else {
            EtcdClientFactory.build(op.get(), configs);
        }
        return EtcdClientFactory.getEtcdProperties(configs);
    }

    /**
     * watch etcd configuration
     */
    public static void watchEtcdProperties() {
        EtcdClient client = getEtcdClient();
        client.getConfigAndAutoUpdate();
    }


    private static EtcdClient getEtcdClient() {
        // get etcd client
        Optional<EtcdClient> optional = EtcdClient.get();
        if (!optional.isPresent()) {
            LOG.error("etcd has not been initialized, could not load configurations");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.ETCD.CLIENT.FAIL"));
        }

        return optional.get();
    }
}
