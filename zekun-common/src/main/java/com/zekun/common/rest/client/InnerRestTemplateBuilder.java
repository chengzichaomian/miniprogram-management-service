/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rest.client;

import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;

import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;

import com.zekun.common.rest.DefaultX509TrustManager;

/**
 * RestTemplateBuilder
 *
 * @since 2022-03-03
 */
public class InnerRestTemplateBuilder {
    private SSLContext sslContext;
    private int connectTimeout = 60000;
    private int readTimeout = 300000;

    /**
     * InnerRestTemplateBuilder
     *
     * @param sslContext SSLContext
     */
    public InnerRestTemplateBuilder(SSLContext sslContext) {
        this.sslContext = sslContext;
    }

    /**
     * 创建RestTemplate
     *
     * @return RestTemplate
     * @throws Exception 异常
     */
    public RestTemplate build() throws Exception {
        return new RestTemplate(this.buildClientHttpRequestFactory());
    }

    private ClientHttpRequestFactory buildClientHttpRequestFactory() {
        OkHttpClient httpClient =
                new OkHttpClient.Builder().connectionPool(new ConnectionPool())
                        .connectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                        .readTimeout(readTimeout, TimeUnit.MILLISECONDS)
                        .sslSocketFactory(sslContext.getSocketFactory(), new DefaultX509TrustManager(null))
                        .hostnameVerifier(NoopHostnameVerifier.INSTANCE)
                        .build();

        OkHttp3ClientHttpRequestFactory factory = new OkHttp3ClientHttpRequestFactory(httpClient);
        factory.setConnectTimeout(this.connectTimeout);
        factory.setReadTimeout(this.readTimeout);
        return factory;
    }
}
