/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.impl;

import static com.zekun.app.constants.RestConstants.ACCOUNT_CURRENT_QUERY_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_ACCOUNT_LIST_PATH;

import com.zekun.app.bean.AccountInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.appmanage.AccountListRequest;
import com.zekun.app.service.AccountManageService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

import com.zekun.common.rest.service.ZekunRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * 帐户管理
 *
 * @ClassName : AccountManageServiceImpl
 * @Description :
 * @author Zekun
 * @since Created in 2022/3/14 11:18
 * @Version : V1.0
 */

@Service
public class AccountManageServiceImpl implements AccountManageService {
    @Value("${zekun.service.zekunServiceName}")
    private String zekunServiceName;

    @Autowired
    private ZekunRestService zekunRestService;

    private static class ZekunResultAccountReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<AccountInfo>>> {
    }

    private static class ZekunAccountReference extends ParameterizedTypeReference<ZekunResult<AccountInfo>> {}

    /**
     * 超管查询所有账号和分页信息
     *
     * @param accountListRequest 请求参数
     * @return 超管查询所有账号和分页信息
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult<MiniAppResponse<AccountInfo>> queryAccountsList(AccountListRequest accountListRequest)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_ACCOUNT_LIST_PATH, accountListRequest,
                new AccountManageServiceImpl.ZekunResultAccountReference());
    }

    /**
     * 当前登录用户查询帐号信息
     *
     * @return 当前登录用户查询帐号信息
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult<AccountInfo> queryCurAccount() throws ZekunException {
        return zekunRestService.doGet(zekunServiceName, ACCOUNT_CURRENT_QUERY_PATH,
            new AccountManageServiceImpl.ZekunAccountReference());
    }
}
