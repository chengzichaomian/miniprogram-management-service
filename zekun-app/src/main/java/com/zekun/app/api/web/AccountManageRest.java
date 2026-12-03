/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.web;

import com.zekun.app.bean.AccountInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.appmanage.AccountListRequest;
import com.zekun.app.constants.WebRestConstants;
import com.zekun.app.service.AccountManageService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号管理接口
 *
 * @ClassName : AccountManageRest
 * @Description :
 * @author Zekun
 * @since 2022/3/14 11:12
 * @Version : V1.0
 */
@RestController
@RequestMapping(WebRestConstants.ACCOUNT_MANAGEMENT_V1)
public class AccountManageRest {
    @Autowired
    private AccountManageService accountManageService;

    /**
     * 查询当前登录帐号详情
     *
     * @return 账号信息
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.ACCOUNT_MODULE,
            objectType = WebRestConstants.ACCOUNT_MANAGEMENT_V1 + WebRestConstants.QUERY_LOGIN_ACCOUNT,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @GetMapping(value = WebRestConstants.QUERY_LOGIN_ACCOUNT)
    public ZekunResult<AccountInfo> queryCurAccount() throws ZekunException {
        return this.accountManageService.queryCurAccount();
    }

    /**
     * 管理员查询所有账号列表
     *
     * @param accountListRequest 请求体
     * @return 所有账号列表
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.ACCOUNT_MODULE,
            objectType = WebRestConstants.ACCOUNT_MANAGEMENT_V1 + WebRestConstants.QUERY_ALL_ACCOUNT,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_ALL_ACCOUNT)
    public ZekunResult<MiniAppResponse<AccountInfo>> queryAccountList(
            @RequestBody AccountListRequest accountListRequest) throws ZekunException {
        return this.accountManageService.queryAccountsList(accountListRequest);
    }

    /**
     * 管理员查询账号详情
     *
     * @param accountListRequest 请求体
     * @return 账号信息
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.ACCOUNT_MODULE,
            objectType = WebRestConstants.ACCOUNT_MANAGEMENT_V1 + WebRestConstants.QUERY_ACCOUNTS_BY_ID,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_ACCOUNTS_BY_ID)
    public ZekunResult<MiniAppResponse<AccountInfo>> queryAccountById(
            @RequestBody AccountListRequest accountListRequest) throws ZekunException {
        return this.accountManageService.queryAccountsList(accountListRequest);
    }
}
