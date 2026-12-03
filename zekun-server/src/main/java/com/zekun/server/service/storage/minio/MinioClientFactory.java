/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage.minio;

import com.zekun.common.rest.client.RestClientConfig;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import io.minio.MinioClient;
import io.minio.errors.MinioException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;

/**
 * 构造 {@code MinioClient} 客户端的工厂类
 *
 * @since 2022-11-28
 */
@Component
@Slf4j
public class MinioClientFactory {

    @Autowired
    private MinioConfigProperties minioConfig;

    @Autowired
    private RestClientConfig clientConfig;

    /**
     * 根据application.yml中的配置信息，构造{@code MinioClient}客户端
     * {@code MinioClient}的初始化参数，请参考{@link MinioConfigProperties}类的说明。
     *
     * @return 构造的{@code RestTemplate}对象
     * @throws MinioException 构造客户端失败
     * @see MinioConfigProperties
     */
    public MinioClient buildMinioClient() throws MinioException {
        return buildMinioClient(minioConfig);
    }

    /**
     * 根据Minio客户端配置信息，构造构造{@code MinioClient}对象
     *
     * @param minioConfig Minio客户端配置信息
     * @return 构造的{@code MinioClient}对象
     * @throws MinioException 构建失败
     */
    public MinioClient buildMinioClient(MinioConfigProperties minioConfig) throws MinioException {
        try {
            return MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAk(), minioConfig.getSk())
                .httpClient(httpClient(clientConfig))
                .build();
        } catch (Exception e) {
            log.error("create minio client exception!", e);
            throw new MinioException("create minio client exception!");
        }
    }

    private OkHttpClient httpClient(RestClientConfig config) throws GeneralSecurityException, IOException {
        return new OkHttpClient.Builder()
            .sslSocketFactory(buildSSLContext(config).getSocketFactory(), getTrustManager(config))
            .build();
    }

    private X509TrustManager getTrustManager(RestClientConfig config) throws GeneralSecurityException, IOException {
        String trustStoreFile = config.getTrustStore();
        String trustStorePassword = config.getTrustStorePassword();
        KeyStore trustStore = KeyStore.getInstance("JKS");

        File file = FileUtils.getFile(trustStoreFile);
        if (file != null && file.exists()) {
            try (InputStream is = Files.newInputStream(file.toPath())) {
                trustStore.load(is, trustStorePassword.toCharArray());
            }
        }

        TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagerFactory.init(trustStore);
        TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
        if (trustManagers.length != 1 || !(trustManagers[0] instanceof X509TrustManager)) {
            throw new GeneralSecurityException("There is no trustManager.");
        }
        return (X509TrustManager) trustManagers[0];
    }

    private SSLContext buildSSLContext(RestClientConfig config) throws GeneralSecurityException, IOException {
        // 加载可信的服务端根证书
        SSLContextBuilder sslContextBuilder = SSLContexts.custom();
        String trustStoreFile = config.getTrustStore();
        String trustStorePassword = config.getTrustStorePassword();
        if (StringUtils.isNotEmpty(trustStoreFile) && StringUtils.isNotEmpty(trustStorePassword)) {
            File file = FileUtils.getFile(trustStoreFile);
            if (file != null && file.exists()) {
                sslContextBuilder.loadTrustMaterial(file, trustStorePassword.toCharArray());
            } else {
                URL url = new ClassPathResource(trustStoreFile).getURL();
                sslContextBuilder.loadTrustMaterial(url, trustStorePassword.toCharArray());
            }
        }

        return sslContextBuilder.build();
    }
}
