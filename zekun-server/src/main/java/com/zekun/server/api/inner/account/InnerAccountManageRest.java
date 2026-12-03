/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner.account;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.account.Account;
import com.zekun.server.bean.appmanage.AccountManageRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AccountService;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部微服务调用帐号接口管理
 *
 * @since 2022-03-09
 */
@RestController
@RequestMapping(value = RestConstants.INNER_ACCOUNT_PATH, produces = "application/json")
public class InnerAccountManageRest {
    @Autowired
    private AccountService accountService;

    /**
     * 根据条件查询帐号信息
     *
     * @return ZekunResult 帐号信息列表
     */
    @AuditLog(moduleName = RestConstants.ACCOUNT_MODULE,
            objectType = RestConstants.INNER_ACCOUNT_PATH + RestConstants.QUERY_CURRENT_ACCOUNT,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_CURRENT_ACCOUNT, method = RequestMethod.GET)
    @ApiPermission( {RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<Account> queryAccount() {
        Account account = new Account();
        account.setTenantId(ZekunContext.getTenantId());
        account.setAccountId(ZekunContext.getAccountId());
        account.setAccountType(ZekunContext.getAccountType());
        return ZekunResultBuilder.successWithData(account, ZekunResultType.SUCCESS);
    }

    /**
     * 超管查询所有账号信息
     *
     * @param accountListRequest AccountManageRequest
     * @return 超管账号信息
     */
    @AuditLog(moduleName = RestConstants.ACCOUNT_MODULE,
            objectType = RestConstants.INNER_ACCOUNT_PATH + RestConstants.QUERY_ACCOUNT_LIST,
            operationName = LogData.OperateType.QUERY,
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_ACCOUNT_LIST)
    @ApiPermission({RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<Account>> queryAccountList(@RequestBody AccountManageRequest accountListRequest) {
        MiniAppResponse<Account> data = accountService.queryAccountList(accountListRequest);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }
}
