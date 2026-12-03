/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rest.client;

import com.zekun.common.rest.DefaultX509TrustManager;

import lombok.extern.slf4j.Slf4j;
import okhttp3.CipherSuite;
import okhttp3.ConnectionPool;
import okhttp3.ConnectionSpec;
import okhttp3.OkHttpClient;
import okhttp3.TlsVersion;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.ssl.HttpsSupport;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/**
 * 构造构造{@code RestTemplate}客户端的工厂类。
 *
 * @since 2022-09-01
 */
@Component
@Slf4j
public class RestTemplateFactory {
    @Autowired
    private RestClientConfig clientConfig;

    /**
     * 根据application.yml中的配置信息，构造{@code RestTemplate}客户端。
     * {@code RestTemplate}的初始化参数，请参考{@link RestClientConfig}类的说明。
     *
     * @return rest客户端。
     * @throws RestClientException 构造客户端失败。
     * @see RestClientConfig
     */
    public RestTemplate getRestTemplate() throws RestClientException {
        return getRestTemplate(clientConfig);
    }

    /**
     * 根据Rest客户端配置信息，构造构造{@code RestTemplate}对象。
     *
     * @param config Rest客户端配置信息
     * @return 构造的{@code RestTemplate}对象。
     * @throws RestClientException 构建失败。
     */
    public RestTemplate getRestTemplate(RestClientConfig config) throws RestClientException {
        try {
            ClientHttpRequestFactory requestFactory = buildHttpRequestFactory(config);
            return new RestTemplate(requestFactory);
        } catch (GeneralSecurityException e) {
            log.error("create rest client exception!", e);
            throw new RestClientException("create rest client exception!", e);
        } catch (Exception e) {
            log.error("create rest client exception!", e);
            throw new RestClientException("create rest client exception!", e);
        }
    }

    private ClientHttpRequestFactory buildHttpRequestFactory(RestClientConfig config)
            throws GeneralSecurityException, IOException {
        OkHttpClient httpClient = httpClient(config);
        return new OkHttp3ClientHttpRequestFactory(httpClient);
    }

    private OkHttpClient httpClient(RestClientConfig config) throws GeneralSecurityException, IOException {
        HostnameVerifier hostnameVerifier =
                config.isVerifyHostname()
                        ? HttpsSupport.getDefaultHostnameVerifier()
                        : NoopHostnameVerifier.INSTANCE;

        return new OkHttpClient.Builder().connectionPool(new ConnectionPool())
                .connectTimeout(config.getConnectTimeoutInMilliseconds(), TimeUnit.MILLISECONDS)
                .readTimeout(config.getReadTimeoutInMilliseconds(), TimeUnit.MILLISECONDS)
                .connectionSpecs(Arrays.asList(getRestrictedTls(), ConnectionSpec.CLEARTEXT))
                .sslSocketFactory(buildSSLContext(config).getSocketFactory(), getTrustManager(config))
                .hostnameVerifier(hostnameVerifier)
                .build();
    }

    private ConnectionSpec getRestrictedTls() {
        return new ConnectionSpec.Builder(true).tlsVersions(TlsVersion.TLS_1_2, TlsVersion.TLS_1_3)
                .cipherSuites(CipherSuite.TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384,
                        CipherSuite.TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256)
                .build();
    }

    private X509TrustManager getTrustManager(RestClientConfig config) throws GeneralSecurityException, IOException {
        String trustStoreFile = config.getTrustStore();
        String trustStorePassword = config.getTrustStorePassword();
        KeyStore trustStore = KeyStore.getInstance("JKS");
        if (!StringUtils.isNotEmpty(trustStoreFile) || !StringUtils.isNotEmpty(trustStorePassword)) {
            return new DefaultX509TrustManager(null);
        }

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
        } else {
            // 信任所有服务端证书
            sslContextBuilder.loadTrustMaterial(null, (X509Certificate[] chain, String authType) -> true);
        }

        // 加载客户端证书
        String keyStoreFile = config.getKeyStore();
        String keyStorePassword = config.getKeyStorePassword();
        if (StringUtils.isNotEmpty(keyStoreFile) && StringUtils.isNotEmpty(keyStorePassword)) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            File file = FileUtils.getFile(keyStoreFile);
            if (file != null && file.exists()) {
                try (InputStream is = new FileInputStream(file)) {
                    log.info("start load keyStore!");
                    keyStore.load(is, keyStorePassword.toCharArray());
                    log.info("load keyStore! success");
                }
            } else {
                try (InputStream is = new ClassPathResource(keyStoreFile).getInputStream()) {
                    keyStore.load(is, keyStorePassword.toCharArray());
                }
            }
            sslContextBuilder.loadKeyMaterial(keyStore, keyStorePassword.toCharArray());
        }

        return sslContextBuilder.build();
    }
}

