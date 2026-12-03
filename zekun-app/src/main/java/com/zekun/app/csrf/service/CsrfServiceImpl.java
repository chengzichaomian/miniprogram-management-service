/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.csrf.service;

import static com.zekun.common.consts.ExternalUriConstants.FETCH_CSRF_TOKEN;
import static com.zekun.common.consts.ExternalUriConstants.VERIFY_CSRF_TOKEN;

import com.zekun.app.csrf.CsrfService;
import com.zekun.app.csrf.FetchCsrfResult;
import com.zekun.app.csrf.VerifyCsrfResult;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunReturn;
import com.zekun.common.rest.service.ZekunRestService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

import javax.servlet.http.HttpServletRequest;

/**
 * csrf服务
 *
 * @since 2022-07-23
 */
@Service
@Slf4j
public class CsrfServiceImpl implements CsrfService {
    @Value("${zekun.csrf.obtainServer}")
    private String obtainServer;

    @Value("${zekun.csrf.validateServer}")
    private String validateServer;

    @Autowired
    private ZekunRestService zekunRestService;

    private static class ZekunResultCsrfReference extends ParameterizedTypeReference<FetchCsrfResult> {}

    private static class ZekunResultVerifyCsrfReference extends ParameterizedTypeReference<VerifyCsrfResult> {}

    /**
     * 获取CSRF TOKEN
     *
     * @return CsrfResult
     */
    @Override
    public ZekunResult fetchCsrfToken() {
        FetchCsrfResult fetchCsrfResult = null;
        try {
            fetchCsrfResult =
                    zekunRestService.doPost(obtainServer, FETCH_CSRF_TOKEN, null, new ZekunResultCsrfReference());
            if (fetchCsrfResult == null || !"0".equals(fetchCsrfResult.getResCode())) {
                log.error("fetchCsrfToken failed.");
                ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
            }
        } catch (ZekunException me) {
            log.error("fetchCsrfToken failed: ", me);
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
        }
        return new ZekunResult(ZekunResultType.SUCCESS, fetchCsrfResult.getResMsg(), fetchCsrfResult.getResult());
    }

    /**
     * 校验CSRF TOKEN
     *
     * @param request HttpServletRequest
     * @return VerifyCsrfResult
     */
    @Override
    public ZekunResult verifyCsrfToken(HttpServletRequest request) {
        VerifyCsrfResult verifyCsrfResult = null;
        try {
            verifyCsrfResult =
                    zekunRestService.doPost(
                            validateServer, VERIFY_CSRF_TOKEN, null, new ZekunResultVerifyCsrfReference());
        } catch (HttpServerErrorException e) {
            log.error("Send rest message failed, HttpServerErrorException", e);
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
        } catch (Exception e) {
            log.error("Send rest message failed, Exception", e);
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
        }
        if (verifyCsrfResult == null || !"0".equals(verifyCsrfResult.getResCode())) {
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.AUTH_FAILED));
        }
        return new ZekunResult(ZekunResultType.SUCCESS, verifyCsrfResult.getResMsg(), verifyCsrfResult.getResult());
    }
}
