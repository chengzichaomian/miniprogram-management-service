/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.web;

import com.zekun.app.constants.WebRestConstants;
import com.zekun.app.csrf.CsrfService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 获取csrf token接口
 *
 * @since 2022-07-23
 */
@RestController
@RequestMapping(WebRestConstants.THIRD_PART_MODULE)
public class FetchCsrfTokenRest {
    @Autowired
    private CsrfService csrfService;

    /**
     * 获取csrf
     *
     * @return ZekunResult
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.THIRD_PART_MODULE + WebRestConstants.FETCH_CSRF_TOKEN,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @GetMapping(value = WebRestConstants.FETCH_CSRF_TOKEN)
    public ZekunResult fetchCsrfToken() {
        return this.csrfService.fetchCsrfToken();
    }
}
