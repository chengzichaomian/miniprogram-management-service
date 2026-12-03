/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service;

import com.zekun.app.bean.AccountInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.appmanage.AccountListRequest;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

/**
 * 帐户管理
 *
 * @ClassName : AccountManageService
 * @Description :
 * @author Zekun
 * @since Created in 2022/3/14 11:14
 * @Version : V1.0
 */
public interface AccountManageService {
    /**
     * 超管查询所有账号信息
     *
     * @param accountListRequest 请求参数
     * @return 超管查询账号信息
     * @throws ZekunException 异常
     * @since 2022-3-9
     */
    ZekunResult<MiniAppResponse<AccountInfo>> queryAccountsList(AccountListRequest accountListRequest)
            throws ZekunException;

    /**
     * 查询当前帐户
     *
     * @return 帐户信息
     * @throws ZekunException 异常
     */
    ZekunResult<AccountInfo> queryCurAccount() throws ZekunException;
}
