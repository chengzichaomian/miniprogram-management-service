/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.redis.configuration;

import com.zekun.common.consts.ZekunConst;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisConnectionException;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.lettuce.core.codec.StringCodec;
import io.lettuce.core.masterreplica.MasterReplica;
import io.lettuce.core.masterreplica.StatefulRedisMasterReplicaConnection;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Lettuce配置连接
 *
 * @since 2023-08-09
 */
@RequiredArgsConstructor
@Configuration
@ConditionalOnClass(name = "io.lettuce.core.RedisURI")
@EnableConfigurationProperties(value = LettuceProperties.class)
@Slf4j
@Data
public class LettuceConfiguration {

    private final LettuceProperties lettuceProperties;

    private String currentMode;

    /**
     * 获取redis资源配置
     *
     * @return ClientResources
     */
    @Bean(destroyMethod = "shutdown")
    public ClientResources clientResources() {
        return DefaultClientResources.create();
    }

    /**
     * 1.1 创建单节点redis URI
     *
     * @return RedisURI
     */
    @Bean
    @ConditionalOnExpression(ZekunConst.SINGLE_CONDITION)
    public RedisURI singleRedisUri() {
        return RedisURI.builder()
                .withHost(lettuceProperties.getHost())
                .withPort(lettuceProperties.getPort())
                .withPassword(new StringBuilder(lettuceProperties.getPassword()))
                .build();
    }

    /**
     * 1.2 创建单节点redis客户端
     *
     * @param clientResources 资源配置
     * @param redisUri RedisURI
     * @return RedisClient
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression(ZekunConst.SINGLE_CONDITION)
    public RedisClient singleRedisClient(ClientResources clientResources, @Qualifier("singleRedisUri") RedisURI redisUri) {
        return RedisClient.create(clientResources, redisUri);
    }

    /**
     * 1.3 创建单节点redis连接
     *
     * @param singleRedisClient 单节点redis客户端
     * @return StatefulRedisConnection
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnExpression(ZekunConst.SINGLE_CONDITION)
    public StatefulRedisConnection<String, String> singleRedisConnection(@Qualifier("singleRedisClient") RedisClient singleRedisClient) {
        this.currentMode = ZekunConst.REDIS_SINGLE;
        StatefulRedisConnection<String, String> connection = null;
        try {
            connection = singleRedisClient.connect();
            log.info("Success to establish a connection to Single Redis.");
        } catch (RedisConnectionException e) {
            log.error("Unable to establish a connection to Single Redis - " + e.getCause().getMessage());
        }
        return connection;
    }

    /**
     * 2.1 创建主从redis URI
     *
     * @return List<RedisURI>
     */
    @Bean
    @ConditionalOnExpression(ZekunConst.REPLICA_CONDITION)
    public List<RedisURI> replicaRedisUris() {
        LettuceReplicaProperties replicaProperties = lettuceProperties.getReplica();
        return generateUris(replicaProperties.getNodes());
    }

    /**
     * 2.2 创建主从redis客户端
     *
     * @param clientResources 资源配置
     * @return RedisClient
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression(ZekunConst.REPLICA_CONDITION)
    public RedisClient replicaRedisClient(ClientResources clientResources) {
        return RedisClient.create(clientResources);
    }

    /**
     * 2.3 创建主从redis连接
     *
     * @param replicaRedisClient 主从redis客户端
     * @param redisUris List<RedisURI>
     * @return StatefulRedisMasterReplicaConnection
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnExpression(ZekunConst.REPLICA_CONDITION)
    public StatefulRedisMasterReplicaConnection<String, String> replicaRedisConnection(@Qualifier("replicaRedisClient") RedisClient replicaRedisClient,
                                                                                     @Qualifier("replicaRedisUris") List<RedisURI> redisUris) {
        this.currentMode = ZekunConst.REDIS_REPLICA;
        StatefulRedisMasterReplicaConnection<String, String> connection = null;
        try {
            connection = MasterReplica.connect(replicaRedisClient, StringCodec.UTF8, redisUris);
            log.info("Success to establish a connection to Replica Redis.");
        } catch (RedisConnectionException e) {
            log.error("Unable to establish a connection to Replica Redis - " + e.getCause().getMessage());
        }
        return connection;
    }

    /**
     * 3.1 创建哨兵redis URI
     *
     * @return RedisURI
     */
    @Bean
    @ConditionalOnExpression(ZekunConst.SENTINEL_CONDITION)
    public RedisURI sentinelRedisUri() {
        LettuceSentinelProperties sentinelProperties = lettuceProperties.getSentinel();
        return RedisURI.builder()
                .withPassword(new StringBuilder(lettuceProperties.getPassword()))
                .withSentinel(lettuceProperties.getHost(), lettuceProperties.getPort())
                .withSentinelMasterId(sentinelProperties.getMasterId())
                .build();
    }

    /**
     * 3.2 创建哨兵redis客户端
     *
     * @param clientResources 资源配置
     * @return RedisClient
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression(ZekunConst.SENTINEL_CONDITION)
    public RedisClient sentinelRedisClient(ClientResources clientResources) {
        return RedisClient.create(clientResources);
    }

    /**
     * 3.3 创建哨兵redis连接
     *
     * @param sentinelRedisClient 哨兵redis客户端
     * @param redisUri RedisURI
     * @return StatefulRedisMasterReplicaConnection
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnExpression(ZekunConst.SENTINEL_CONDITION)
    public StatefulRedisMasterReplicaConnection<String, String> sentinelRedisConnection(@Qualifier("sentinelRedisClient") RedisClient sentinelRedisClient,
                                                                                      @Qualifier("sentinelRedisUri") RedisURI redisUri) {
        this.currentMode = ZekunConst.REDIS_SENTINEL;
        StatefulRedisMasterReplicaConnection<String, String> connection = null;
        try {
            connection = MasterReplica.connect(sentinelRedisClient, StringCodec.UTF8, redisUri);
            log.info("Success to establish a connection to Redis Sentinel.");
        } catch (RedisConnectionException e) {
            log.error("Unable to establish a connection to Redis Sentinel - " + e.getCause().getMessage());
        }
        return connection;
    }

    /**
     * 4.1 创建redis集群URI
     *
     * @return List<RedisURI>
     */
    @Bean
    @ConditionalOnExpression(ZekunConst.CLUSTER_CONDITION)
    public List<RedisURI> clusterRedisUri() {
        LettuceClusterProperties clusterProperties = lettuceProperties.getCluster();
        return generateUris(clusterProperties.getNodes());
    }

    /**
     * 4.2 创建redis集群客户端
     *
     * @param clientResources 资源配置
     * @param redisUris List<RedisURI>
     * @return RedisClusterClient
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression(ZekunConst.CLUSTER_CONDITION)
    public RedisClusterClient clusterRedisClient(ClientResources clientResources, @Qualifier("clusterRedisUri") List<RedisURI> redisUris) {
        return RedisClusterClient.create(clientResources, redisUris);
    }

    /**
     * 4.3 创建redis集群连接
     *
     * @param clusterClient 集群客户端
     * @return StatefulRedisClusterConnection
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnExpression(ZekunConst.CLUSTER_CONDITION)
    public StatefulRedisClusterConnection<String, String> clusterRedisConnection(@Qualifier("clusterRedisClient") RedisClusterClient clusterClient) {
        this.currentMode = ZekunConst.REDIS_CLUSTER;
        StatefulRedisClusterConnection<String, String> connection = null;
        try {
            connection = clusterClient.connect();
            log.info("Success to establish a connection to Redis Cluster.");
        } catch (RedisConnectionException e) {
            log.error("Unable to establish a connection to Redis Cluster - " + e.getCause().getMessage());
        }
        return connection;
    }

    private List<RedisURI> generateUris(List<String> nodes) {
        List<RedisURI> uris = new ArrayList<>();
        for (String node : nodes) {
            String[] strArr = node.split(ZekunConst.COLON);
            String host = strArr[0];
            int port = Integer.parseInt(strArr[1]);
            RedisURI uri = RedisURI.builder()
                .withHost(host)
                .withPort(port)
                .withPassword(new StringBuilder(lettuceProperties.getPassword()))
                .build();
            uris.add(uri);
        }
        return uris;
    }
}
