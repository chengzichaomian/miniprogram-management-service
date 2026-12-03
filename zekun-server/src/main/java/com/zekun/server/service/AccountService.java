/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.account.DeleteAccountRequest;
import com.zekun.server.bean.account.UpdateMiniAccountRequest;
import com.zekun.server.bean.appmanage.AccountManageRequest;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.account.CreateMiniAccountRequest;
import com.zekun.server.bean.account.Account;
import io.jsonwebtoken.Claims;

/**
 * Account 服务接口
 *
 * @author Zekun
 * @since 2022-02-08
 */
public interface AccountService {
    /**
     * 条件查询帐户信息
     *
     * @param tenantId String 租户Id
     * @param userId String 用户Id
     * @return 帐号列表
     */
    Account queryAccount(String tenantId, String userId);

    /**
     * 根据AccountId查询帐户信息
     *
     * @param accountId 账户id
     * @return 帐号列表
     */
    Account queryAccountByAccountId(String accountId);

    /**
     * 创建账户
     *
     * @param request 请求
     * @return ZekunResult
     */
    ZekunResult create(CreateMiniAccountRequest request);

    /**
     * 删除账户
     *
     * @param request 请求
     * @return ZekunResult
     */
    ZekunResult delete(DeleteAccountRequest request);

    /**
     * 更新账户信息
     *
     * @param request 请求
     * @return ZekunResult
     */
    ZekunResult update(UpdateMiniAccountRequest request);


    /**
     * 超管查询所有账号信息
     *
     * @param accountListRequest 请求体
     * @return 账号信息
     * @since 2022-3-9
     */
    MiniAppResponse<Account> queryAccountList(AccountManageRequest accountListRequest);

    /**
     * 根据JWT声明同步租户账号，查不到则新建，查到了则更新
     *
     * @param claims Claims
     * @return ZekunResult
     */
    ZekunResult syncAccountFromClaims(Claims claims);

    /**
     * 查询数据库中admin帐户的数量
     *
     * @return admin帐户的数量
     */
    int countAdmins();
}
