/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rest.service;

import static com.zekun.common.consts.ExternalUriConstants.EXTERNAL_URI_LIST;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.utils.ServletRequestUtil;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

/**
 * 统一rest服务
 *
 * @since 2022-03-04
 */
@Slf4j
@Component
public class ZekunRestService {
    @Autowired
    @Qualifier("inner-rest-template")
    private RestTemplate innerRestTemplate;

    @Autowired
    @Qualifier("ssl-rest-template")
    private RestTemplate sslRestTemplate;

    /**
     * 封装GET请求
     *
     * @param serviceName ip:port
     * @param uri 接口定义
     * @param type type
     * @return the t
     * @throws ZekunException resource manager exception
     */
    public <T> T doGet(String serviceName, String uri, ParameterizedTypeReference<T> type) throws ZekunException {
        return exchange(serviceName, uri, HttpMethod.GET, null, type, MediaType.APPLICATION_JSON);
    }

    /**
     * 封装POST请求
     *
     * @param serviceName ip:port
     * @param uri 接口定义
     * @param body 请求体
     * @param type type
     * @return the t
     * @throws ZekunException resource manager exception
     */
    public <T> T doPost(String serviceName, String uri, Object body, ParameterizedTypeReference<T> type)
            throws ZekunException {
        return exchange(serviceName, uri, HttpMethod.POST, body, type, MediaType.APPLICATION_JSON);
    }

    /**
     * 封装带 content-type 的 POST 请求
     *
     * @param serviceName ip:port
     * @param uri 接口定义
     * @param body 请求体
     * @param type type
     * @param contentType content-type
     * @return the t
     * @throws ZekunException resource manager exception
     */
    public <T> T doPost(String serviceName, String uri, Object body, ParameterizedTypeReference<T> type,
            MediaType contentType) throws ZekunException {
        return exchange(serviceName, uri, HttpMethod.POST, body, type, contentType);
    }

    private HttpEntity createHttpEntity(Object body, MediaType contentType, boolean needAuthHeader) {
        HttpHeaders headers = new HttpHeaders();
        String Authorization = ServletRequestUtil.getRequest().getHeader(ZekunConst.AUTH);
        String csrfToken = ServletRequestUtil.getRequest().getHeader(ZekunConst.CT);
        String accessToken = ServletRequestUtil.getCookieByName(ZekunConst.AT);
        String lang = ServletRequestUtil.getRequest().getHeader(ZekunConst.LANG);
        String siteId = ServletRequestUtil.getRequest().getHeader(ZekunConst.SITE_ID);

        if (needAuthHeader && Authorization != null) {
            headers.set(ZekunConst.AUTH, Authorization);
        }
        if (csrfToken != null) {
            headers.set(ZekunConst.CT, csrfToken);
        }
        if (accessToken != null) {
            headers.set(ZekunConst.AT, accessToken);
        }
        if (lang != null) {
            headers.set(ZekunConst.LANG, lang);
        }
        if (siteId != null) {
            headers.set(ZekunConst.SITE_ID, siteId);
        }
        headers.setContentType(contentType);
        return new HttpEntity<>(body, headers);
    }

    private <T> T exchange(String serviceName, String uri, HttpMethod method, Object body,
            ParameterizedTypeReference<T> type, MediaType contentType) throws ZekunException {
        if (StringUtils.isEmpty(serviceName)) {
            log.error("serviceName is empty.");
        }
        boolean needAuthHeader = !EXTERNAL_URI_LIST.contains(uri);
        HttpEntity<?> requestEntity = createHttpEntity(body, contentType, needAuthHeader);
        StringBuilder url = new StringBuilder();
        url.append(serviceName).append(ZekunConst.PATH_SEPARATOR).append(uri);
        ResponseEntity<T> response;
        try {
            if (url.toString().startsWith(ZekunConst.HTTPS_HEADER)) {
                log.info("sslRestTemplate:" + sslRestTemplate);
                response = sslRestTemplate.exchange(url.toString(), method, requestEntity, type);
            } else {
                log.info("innerRestTemplate:" + innerRestTemplate);
                response = innerRestTemplate.exchange(url.toString(), method, requestEntity, type);
            }
        } catch (HttpServerErrorException e) {
            log.error("Send rest message failed, HttpServerErrorException", e);

            String errMsg = e.getMessage();
            if (errMsg != null) {
                String msgKey = "\"message\":";
                int index = errMsg.indexOf(msgKey);
                errMsg = errMsg.substring(index + msgKey.length() + 1, errMsg.length() - 3);
            }
            throw new ZekunException(errMsg);
        } catch (Exception e) {
            log.error("Send rest message failed, Exception", e);
            throw new ZekunException("ZEKUN.FAIL");
        }
        if (response == null) {
            log.error("response is null.");
            throw new ZekunException("ZEKUN.FAIL");
        }
        return response.getBody();
    }
}
