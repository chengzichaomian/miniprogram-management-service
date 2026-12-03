/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.open.account;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.account.DeleteAccountRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AccountService;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 帐户open接口
 *
 * @since 2022-08-02
 */
@RestController
@RequestMapping(value = RestConstants.OPEN_ACCOUNT_PATH, produces = "application/json")
public class OpenAccountManageRest {
    @Autowired
    private AccountService accountService;

    /**
     * 用户销户接口
     *
     * @param deleteAccountRequest 销户请求
     * @return 更新处理结果
     */
    @AuditLog(moduleName = RestConstants.ACCOUNT_MODULE,
            objectType = RestConstants.OPEN_ACCOUNT_PATH + RestConstants.DELETE_ACCOUNT,
            operationName = LogData.OperateType.DELETE,
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.DELETE_ACCOUNT)
    @ApiPermission(RoleType.ALL)
    public ZekunResult deleteAccount(@RequestBody DeleteAccountRequest deleteAccountRequest) {
        return this.accountService.delete(deleteAccountRequest);
    }
}
