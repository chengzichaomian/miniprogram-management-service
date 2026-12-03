/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.etcd.client;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunRuntimeException;

import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.KeyValue;
import io.etcd.jetcd.Watch;
import io.etcd.jetcd.common.exception.EtcdException;
import io.etcd.jetcd.kv.GetResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * wrapper for etcd client
 *
 * @since 2023-11-15
 */
public class EtcdClient {
    private static final Logger LOG = LoggerFactory.getLogger(EtcdClient.class);

    /**
     * current singleton instance
     */
    private static volatile EtcdClient instance;

    /**
     * etcd configurations
     */
    private EtcdConfig conf;

    /**
     * real etcd client
     */
    private Client client;

    /**
     * make constructor private, use singleton mode
     *
     * @param etcdConfig the etcd config
     * @param etcdClient the etcd client
     */
    private EtcdClient(EtcdConfig etcdConfig, Client etcdClient) {
        this.conf = etcdConfig;
        this.client = etcdClient;
    }

    /**
     * build client
     *
     * @param config configurations
     * @throws ZekunException throws when build client failed
     */
    public static void build(EtcdConfig config) throws ZekunException {
        if (instance != null) {
            return;
        }

        synchronized (EtcdClient.class) {
            if (instance != null) {
                return;
            }

            LOG.info("init etcd client configurations");
            instance = new EtcdClient(config, EtcdClientFactory.getEtcdClient(config));
            LOG.info("build etcd client successfully");
        }
    }

    /**
     * read property value by property key
     *
     * @return property value
     */
    public Optional<String> getProperty() {
        String fullPropKey = getFullEtcdKey();
        try (KV kv = this.client.getKVClient()) {
            CompletableFuture<GetResponse> future = kv.get(ByteSequence.from(fullPropKey, StandardCharsets.UTF_8));
            // read value in one minute
            GetResponse response = future.get(60, TimeUnit.SECONDS);
            if (response == null || response.getCount() == 0) {
                return Optional.empty();
            }
            if (response.getCount() > 1) {
                LOG.warn("there are more than one results for key: {} , and will return the first", fullPropKey);
            }
            KeyValue first = response.getKvs().get(0);
            if (first == null || first.getValue() == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(first.getValue().toString(StandardCharsets.UTF_8));
        } catch (EtcdException ex) {
            LOG.error("connect to etcd failed, key: {}, caused by {}", fullPropKey, ex.getMessage());
        } catch (InterruptedException | ExecutionException ex) {
            LOG.error("read etcd config failed, key: {}, caused by {}", fullPropKey, ex.getMessage());
        } catch (TimeoutException ex) {
            LOG.error("read etcd config timout, key: {}, caused by {}", fullPropKey, ex.getMessage());
        }

        return Optional.empty();
    }

    /**
     * etcd real key format demo: /{clusterIdentity}/config/zekun
     *
     * @return etcd key
     */
    public String getFullEtcdKey() {
        return ZekunConst.PATH_SEPARATOR + conf.getClusterIdentifier() + ZekunConst.ETCD_KEY_SUFFIX;
    }

    /**
     * 获取指定集群和微服务的所有配置， 并启动一个新的线程监听etcd的变化，自动更新到配置工具中
     */
    public void getConfigAndAutoUpdate() {
        String fullPropKey = getFullEtcdKey();
        Thread thread = new Thread(() -> updateConfig(fullPropKey));
        thread.setName("watch-etcd-config-thread");
        thread.setUncaughtExceptionHandler(
            (Thread th, Throwable ex) -> LOG.error("catch a exception in {}, {}", th.getName(), ex.getMessage()));
        thread.start();
    }

    private void updateConfig(String fullPropKey) {
        CountDownLatch syncTool = new CountDownLatch(1);
        Watch.Listener listener = Watch.listener(response -> {
            LOG.info("Watching for key={}", fullPropKey);
            response.getEvents().forEach(watchEvent -> {
                    String eventValue = Optional.ofNullable(watchEvent.getKeyValue().getValue())
                        .map(bs -> bs.toString(StandardCharsets.UTF_8))
                        .orElse("");
                    EtcdClientFactory.updateConfig(eventValue);
                }
            );
        });

        try (Watch watch = this.client.getWatchClient(); Watch.Watcher watcher =
            watch.watch(ByteSequence.from(fullPropKey, StandardCharsets.UTF_8), listener)) {
            LOG.info("start to watch {}, watcher={}", fullPropKey, watcher);
            syncTool.await();
        } catch (Exception e) {
            LOG.error("update config from etcd faild", e);
        }
    }

    /**
     * get current client
     *
     * @return client instance
     */
    public static synchronized Optional<EtcdClient> get() {
        if (instance == null) {
            LOG.warn("etcd client has not been initialized");
            return Optional.empty();
        }

        if (instance.client == null) {
            try {
                EtcdClient.build(instance.conf);
            } catch (ZekunException e) {
                LOG.error("build etcd client failed caused by {}", e.getMessage());
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    "ZEKUN.ETCD.CLIENT.FAIL"));
            }
        }

        return Optional.of(instance);
    }
}
