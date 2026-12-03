/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.etcd.client;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.utils.crypto.tool.CryptoTool;

import lombok.Getter;
import lombok.Setter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.PropertyResolver;

/**
 * etcd configurations
 *
 * @since 2023-11-15
 */
@Getter
@Setter
public class EtcdConfig {
    /**
     * parameter key for etcd cluster identifier
     */
    public static final String ETCD_IDENTITY = "zekun.etcd.clusterIdentity";

    /**
     * parameter key for etcd endpoints, separated with comma
     */
    public static final String ETCD_ENDPOINTS = "zekun.etcd.clusterEndpoints";

    /**
     * parameter key for etcd user
     */
    public static final String ETCD_USER = "zekun.etcd.clusterUser";

    /**
     * parameter key for etcd password, encrypted
     */
    public static final String ETCD_PASSWORD = "zekun.etcd.clusterPassword";

    /**
     * parameter key for key store location
     */
    public static final String ETCD_KEYSTORE = "zekun.etcd.keyStore";

    /**
     * parameter key for key store password
     */
    public static final String ETCD_KEYSTORE_PASSWORD = "zekun.etcd.keyStorePassword";

    /**
     * parameter key for trust store location
     */
    public static final String ETCD_TRUSTSTORE = "zekun.etcd.trustStore";

    /**
     * parameter key for trust store password
     */
    public static final String ETCD_TRUSTSTORE_PASSWORD = "zekun.etcd.trustStorePassword";

    /**
     * parameter key for lease timeout
     */
    public static final String ETCD_LEASE_TIMEOUT = "zekun.etcd.leaseTimeout";

    /**
     * parameter key for connect timeout
     */
    public static final String ETCD_CONNECT_TIMEOUT = "zekun.etcd.connectTimeOut";

    /**
     * parameter key for lock timeout
     */
    public static final String ETCD_LOCK_TIMEOUT = "zekun.etcd.lockTimeOut";

    /**
     * etcd cluster identifier
     */
    private String clusterIdentifier;

    /**
     * etcd cluster endpoints, separated with comma
     */
    private String clusterEndpoints;

    /**
     * etcd connection user
     */
    private String clusterUser;

    /**
     * etcd connection password
     */
    private String clusterPass;

    /**
     * key store location
     */
    private String keyStore;

    /**
     * key store password
     */
    private String keyStorePassword;

    /**
     * trust store location
     */
    private String trustStore;

    /**
     * trust store password
     */
    private String trustStorePassword;

    /**
     * lease time out in seconds
     */
    private long leaseTimeOut;

    /**
     * connect time out in seconds
     */
    private long connectTimeOut;

    /**
     * lock timeout in milli seconds
     */
    private long lockTimeOut;

    /**
     * construct configurations with given property resolver
     *
     * @param resolver property resolver
     */
    public EtcdConfig(PropertyResolver resolver) {
        if (resolver == null) {
            return;
        }

        setClusterIdentifier(resolver.getProperty(ETCD_IDENTITY));
        setClusterEndpoints(resolver.getProperty(ETCD_ENDPOINTS));
        setClusterUser(resolver.getProperty(ETCD_USER));
        setClusterPass(resolver.getProperty(ETCD_PASSWORD));
        setKeyStore(resolver.getProperty(ETCD_KEYSTORE));
        setKeyStorePassword(resolver.getProperty(ETCD_KEYSTORE_PASSWORD));
        setTrustStore(resolver.getProperty(ETCD_TRUSTSTORE));
        setTrustStorePassword(resolver.getProperty(ETCD_TRUSTSTORE_PASSWORD));
        // whether password configured, if yes, used to decrypt password
        if (StringUtils.isNotBlank(getClusterPass())) {
            setClusterPass(CryptoTool.decrypt(getClusterPass().substring(ZekunConst.ENCODED_PASSWORD_PRE.length())));
        }

        if (StringUtils.isNotBlank(getKeyStorePassword())) {
            setKeyStorePassword(CryptoTool.decrypt(getKeyStorePassword().substring(ZekunConst.ENCODED_PASSWORD_PRE.length())));
        }

        if (StringUtils.isNotBlank(getTrustStorePassword())) {
            setTrustStorePassword(CryptoTool.decrypt(getTrustStorePassword().substring(ZekunConst.ENCODED_PASSWORD_PRE.length())));
        }

        if (StringUtils.isNotBlank(resolver.getProperty(ETCD_LEASE_TIMEOUT))) {
            setLeaseTimeOut(Long.parseLong(resolver.getProperty(ETCD_LEASE_TIMEOUT)));
        }

        if (StringUtils.isNotBlank(resolver.getProperty(ETCD_CONNECT_TIMEOUT))) {
            setConnectTimeOut(Long.parseLong(resolver.getProperty(ETCD_CONNECT_TIMEOUT)));
        }

        if (StringUtils.isNotBlank(resolver.getProperty(ETCD_LOCK_TIMEOUT))) {
            setLockTimeOut(Long.parseLong(resolver.getProperty(ETCD_LOCK_TIMEOUT)));
        }
    }

    /**
     * whether current etcd configuration is initialized properly
     *
     * @return true or false
     */
    public boolean initialized() {
        return StringUtils.isNotBlank(getClusterIdentifier()) && StringUtils.isNotBlank(getClusterEndpoints());
    }
}
