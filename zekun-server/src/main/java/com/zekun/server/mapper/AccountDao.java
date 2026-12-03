/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import java.util.List;

import com.zekun.server.enums.AccountType;
import com.zekun.server.bean.appmanage.AccountManageRequest;
import com.zekun.server.bean.account.Account;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 帐号 Dao
 *
 * @author Zekun
 * @since 2022-02-08
 */
@Mapper
public interface AccountDao {
    /**
     * 条件查询帐号
     *
     * @param tenantId String
     * @param userId String
     * @return 帐号信息
     */
    Account queryAccount(@Param("tenantId") String tenantId, @Param("userId") String userId);

    /**
     * 根据租户Id查询帐号
     *
     * @param tenantId String
     * @return 帐号信息
     */
    List<String> queryAccountByTenantId(@Param("tenantId") String tenantId);

    /**
     * 条件查询帐号
     *
     * @param accountId String
     * @return 帐号信息
     */
    Account queryAccountByAccountId(@Param("accountId") String accountId);

    /**
     * 创建帐号
     *
     * @param account 帐号信息
     */
    void insertAccount(Account account);

    /**
     * 删除帐号
     *
     * @param accountId 帐号Id
     * @param tenantId 租户Id
     */
    void deleteAccount(@Param("accountId") String accountId, @Param("tenantId") String tenantId);

    /**
     * 更新帐号
     *
     * @param account 帐号信息
     */
    void updateAccount(Account account);

    /**
     * 帐号列表
     *
     * @param accountListRequest 帐户列表
     * @param accountType 帐户类型
     * @param tenantId 租户id
     * @return 帐号列表
     */
    List<Account> queryAccountList(@Param("request") AccountManageRequest accountListRequest,
            @Param("accountType") AccountType accountType, @Param("tenantId") String tenantId);

    /**
     * 批量查询小程序成员信息
     *
     * @param ids 小程序成员Ids
     * @return 成员信息
     * @since 2022-3-11
     */
    List<Account> queryAccountByIds(@Param("ids") List<String> ids);

    /**
     * 数据库中Admin帐户的数量
     *
     * @return Admin数量
     */
    int countAdmins();

    /**
     * 根据租户Id查询管理员账号
     *
     * @param tenantId String
     * @return 帐号信息
     */
    Account queryAdminByTenantId(@Param("tenantId") String tenantId);

    /**
     * 查询管理员账号
     *
     * @return 帐号信息
     */
    Account queryAdmin();
}
