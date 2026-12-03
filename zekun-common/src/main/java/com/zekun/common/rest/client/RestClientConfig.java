/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rest.client;

import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 在springboot的配置文件（application.yml）中，可配置rest客户端的初始化参数，如下：
 * <blockquote>
 *
 * <pre>
 *   rest-client:
 *     # 客户端证书文件
 *     keyStore: config/certs/zekun_client.p12
 *     # 客户端证书文件的密码
 *     keyStorePassword: ENC(xxx)
 *     # 客户端证书文件
 *     trustStore: config/certs/trustStore.jks
 *     # 客户端证书文件的密码
 *     trustStorePassword: ENC(xxx)
 *     # 连接超时时间，单位为秒
 *     connectTimeoutInSeconds: 10
 *     # 读取超时时间，单位为秒
 *     readTimeoutInSeconds: 10
 *     # 请求超时时间，单位为秒
 *     requestTimeoutInSeconds: 10
 * </pre>
 *
 * </blockquote>
 *
 * @since 2022-09-01
 */
@Component
@ConfigurationProperties(prefix = "rest-client")
@Data
public class RestClientConfig implements Cloneable {
    @ToString.Exclude
    private String keyStore;

    @ToString.Exclude
    private String keyStorePassword;

    @ToString.Exclude
    private String trustStore;

    @ToString.Exclude
    private String trustStorePassword;

    // 是否校验证书的主机名，true表示校验，false表示不校验。
    private boolean verifyHostname = true;

    // 连接超时时间，单位为妙。
    private int connectTimeoutInSeconds = 10;

    // 读取超时时间，单位为妙。
    private int readTimeoutInSeconds = 10;

    // 请求超时时间，单位为妙。
    private int requestTimeoutInSeconds = 10;

    // 连接池的最大数目
    private int maxConnections = 10;

    // 单个路由的最大连接数
    private int maxConnectionsPerRoute = 10;

    /**
     * 链接时间
     *
     * @return int
     */
    public int getConnectTimeoutInMilliseconds() {
        return connectTimeoutInSeconds * 1000;
    }

    /**
     * 读超时
     *
     * @return int
     */
    public int getReadTimeoutInMilliseconds() {
        return readTimeoutInSeconds * 1000;
    }

    /**
     * 请求超时
     *
     * @return int
     */
    public int getRequestTimeoutInMilliseconds() {
        return requestTimeoutInSeconds * 1000;
    }

    @Override
    public RestClientConfig clone() throws CloneNotSupportedException {
        return (RestClientConfig) super.clone();
    }
}
