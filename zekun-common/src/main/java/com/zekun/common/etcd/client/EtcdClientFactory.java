/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.etcd.client;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.etcd.ConfigItemValue;
import com.zekun.common.etcd.ConfigItemValueType;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.json.JsonUtil;

import com.fasterxml.jackson.core.type.TypeReference;

import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.ClientBuilder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.TrustManagerFactory;

/**
 * 构造etcd客户端的工厂类。
 *
 * @since 2023-11-18
 */
public class EtcdClientFactory {
    private static final Logger LOG = LoggerFactory.getLogger(EtcdClientFactory.class);

    /**
     * 构造etcd客户端。
     *
     * @param config etcd配置。
     * @return etcd客户端 。
     * @throws ZekunException 构造etcd客户端异常。
     */
    public static Client getEtcdClient(EtcdConfig config) throws ZekunException {
        String endpoints = config.getClusterEndpoints();
        String user = config.getClusterUser();
        String password = config.getClusterPass();
        if (StringUtils.isEmpty(endpoints)) {
            throw new ZekunException("etcd endpoints is not setted!");
        }

        ClientBuilder builder = Client.builder();
        boolean useSsl = false;
        List<String> endPoints = new ArrayList<>();
        String[] array = endpoints.split(ZekunConst.URI_SEPARATOR);
        for (String endPoint : array) {
            String temp = endPoint.trim().toLowerCase(Locale.ENGLISH);
            if (temp.startsWith(ZekunConst.HTTPS_HEADER)) {
                useSsl = true;
                endPoints.add(temp);
            } else if (temp.startsWith(ZekunConst.HTTP_HEADER)) {
                endPoints.add(temp);
            } else {
                endPoints.add(ZekunConst.HTTP_HEADER + temp);
            }
        }
        builder.endpoints(endPoints.toArray(new String[0]));
        if (StringUtils.isNotEmpty(user) && StringUtils.isNotEmpty(password)) {
            builder.user(ByteSequence.from(user, StandardCharsets.UTF_8))
                .password(ByteSequence.from(password, StandardCharsets.UTF_8));
        }

        if (useSsl) {
            try {
                SslContext sslContext = buildSSLContext(config);
                builder.sslContext(sslContext);
            } catch (GeneralSecurityException | IOException e) {
                throw new ZekunException("build etcd client failed!", e);
            }
        }
        return builder.build();
    }

    private static SslContext buildSSLContext(EtcdConfig config)
        throws GeneralSecurityException, IOException {
        // 加载可信的服务端根证书
        SslContextBuilder sslContextBuilder = SslContextBuilder.forClient();
        String trustStoreLocation = config.getTrustStore();
        String trustStorePassword = config.getTrustStorePassword();
        if (StringUtils.isEmpty(trustStoreLocation) || StringUtils.isEmpty(trustStorePassword)) {
            throw new GeneralSecurityException("trust store location is not setted!");
        }
        // 加载CA证书
        KeyStore ts = KeyStore.getInstance("JKS");
        loadCertPassword(trustStoreLocation, trustStorePassword, ts);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(ts);
        sslContextBuilder.trustManager(tmf);

        // 加载客户端证书
        String keyStoreLocation = config.getKeyStore();
        String keyStorePassword = config.getKeyStorePassword();
        if (StringUtils.isNotEmpty(keyStoreLocation) && StringUtils.isNotEmpty(keyStorePassword)) {
            Security.addProvider(new BouncyCastleProvider());
            KeyStore ks = KeyStore.getInstance("PKCS12", BouncyCastleProvider.PROVIDER_NAME);
            loadCertPassword(keyStoreLocation, keyStorePassword, ks);
            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, keyStorePassword.toCharArray());
            sslContextBuilder.keyManager(kmf);
        }

        return sslContextBuilder.build();
    }

    private static void loadCertPassword(String trustStoreLocation, String trustStorePassword, KeyStore keyStore)
        throws IOException, NoSuchAlgorithmException, CertificateException {
        File file = FileUtils.getFile(trustStoreLocation);
        if (file != null && file.exists()) {
            try (InputStream is = new FileInputStream(file)) {
                keyStore.load(is, trustStorePassword.toCharArray());
            }
        } else {
            try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(trustStoreLocation)) {
                keyStore.load(is, trustStorePassword.toCharArray());
            }
        }
    }

    /**
     * updateConfig 更新配置
     *
     * @param jsonConfig String
     */
    public static void updateConfig(String jsonConfig) {
        Map<String, ConfigItemValue> items = new LinkedHashMap<>();
        build(jsonConfig, items);
        Map<String, Object> properties = getEtcdProperties(items);
        ZekunConfigContext.get().load(properties);
    }

    /**
     * build config items
     *
     * @param sourceContent source config content
     * @param target config items container
     */
    public static void build(String sourceContent, Map<String, ConfigItemValue> target) {
        if (StringUtils.isBlank(sourceContent)) {
            return;
        }
        Map<String, ConfigItemValue> source = getConfigItemValueMap(sourceContent);
        source.forEach((key, item) -> {
            // set config item key
            item.setKey(key);
            // target does not contains config item, add to target
            if (!target.containsKey(key)) {
                target.put(key, item);
                return;
            }

            Optional<ConfigItemValueType> optional = ConfigItemValueType.get(item.getValueType());
            if (!optional.isPresent()) {
                // unknown value type
                return;
            }

            switch (optional.get()) {
                case INT: {
                    int val = item.getIntValue();
                    if (val != 0 && val != target.get(key).getIntValue()) {
                        target.put(key, item);
                    }
                    break;
                }
                case STRING:
                case ADDRESS:
                case ADDRESS_LIST:
                case PASSWORD: {
                    String val = item.getStrValue();
                    if (StringUtils.isNotBlank(val) && !val.equals(target.get(key).getStrValue())) {
                        target.put(key, item);
                    }
                    break;
                }
                case BOOL: {
                    boolean val = item.isBoolValue();
                    if (val && !target.get(key).isBoolValue()) {
                        target.put(key, item);
                    }
                    break;
                }
                default: {
                    break;
                }
            }
        });
    }

    private static Map<String, ConfigItemValue> getConfigItemValueMap(String sourceContent) {
        Map<String, ConfigItemValue> source;
        try {
            source = JsonUtil.json2obj(sourceContent, new TypeReference<Map<String, ConfigItemValue>>() {});
        } catch (IOException e) {
            LOG.error("map json string to object failed caused by {}", e.getMessage());
            PrintStackTrace.printCallList(e);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.PARAMETER.INVALID"));
        }
        return source;
    }

    /**
     * Gets etcd properties.
     *
     * @param items the items
     * @return the etcd properties
     */
    public static Map<String, Object> getEtcdProperties(Map<String, ConfigItemValue> items) {
        // build property map from config items, ignore null or empty value
        Map<String, Object> properties = new HashMap<>();
        items.forEach((key, item) -> {
            if (item.getValue() instanceof String) {
                if (StringUtils.isNotBlank((String) item.getValue())) {
                    properties.put(key, item.getValue());
                }
            } else {
                if (item.getValue() != null) {
                    properties.put(key, item.getValue());
                }
            }
        });
        return properties;
    }
}
