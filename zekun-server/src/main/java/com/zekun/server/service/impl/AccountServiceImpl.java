/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.PageHelp;
import com.zekun.common.pagedata.Pagination;
import com.zekun.common.pagedata.StringUtil;
import com.zekun.common.utils.ConvertUtils;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.AppMemberInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.account.Account;
import com.zekun.server.bean.account.CreateMiniAccountRequest;
import com.zekun.server.bean.account.DeleteAccountRequest;
import com.zekun.server.bean.account.UpdateMiniAccountRequest;
import com.zekun.server.bean.appmanage.AccountManageRequest;
import com.zekun.server.enums.AccountType;
import com.zekun.server.enums.MemberRole;
import com.zekun.server.enums.MemberStatus;
import com.zekun.server.mapper.AccountDao;
import com.zekun.server.mapper.AppCenterMapper;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.service.AccountService;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.common.compat.sensitive.DataMasking;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 帐号服务
 *
 * @author Zekun
 * @since 2022-02-08
 */
@Service
@Slf4j
@ProcessLog
public class AccountServiceImpl implements AccountService {
    @Autowired
    private AccountDao accountDao;

    @Autowired
    private AppDao appDao;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private AppCenterMapper appCenterMapper;

    @Override
    public Account queryAccount(String tenantId, String userId) {
        return accountDao.queryAccount(tenantId, userId);
    }

    @Override
    public Account queryAccountByAccountId(String accountId) {
        return null;
    }

    /**
     * 创建账户
     *
     * @param request 请求
     * @return ZekunResult
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult create(CreateMiniAccountRequest request) {
        // 判断用户是否存在
        Account account = queryAccount(request.getTenantId(), request.getUserId());
        if (account != null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.USER.EXIST");
        }
        accountDao.insertAccount(buildAccount(request));
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 销户
     *
     * @param request 请求
     * @return ZekunResult
     */
    @Transactional(timeout = 10)
    @Override
    public ZekunResult delete(DeleteAccountRequest request) {
        String userId = ZekunContext.getUserId();
        String tenantId = ZekunContext.getTenantId();
        int forceDelete = request.getForceDelete();
        // 查询帐户信息
        Account account = queryAccount(tenantId, userId);
        if (account == null) {
            log.warn("The account does not exist.");
            return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
        }

        // 帐户下关联的小程序列表
        List<String> mappIds = appCenterMapper.queryAppIdsByTenantIdAndOwnerId(account.getAccountId(), tenantId);
        if (CollectionUtils.isNotEmpty(mappIds)) {
            // 删除帐户下的小程序信息
            ZekunResult result = appCenterService.deleteApp(tenantId, mappIds, forceDelete);
            if (result.getType() != ZekunResultType.SUCCESS) {
                return result;
            }
            // 删除文件
            List<StorageInfo> storageInfos = ConvertUtils.objectToList(result.getData(), StorageInfo.class);
            List<String> objectKeys = storageInfos.stream()
                    .map(StorageInfo::getMappObjectKey)
                    .collect(Collectors.toList());
            appCenterService.deleteStorageFiles(objectKeys);
        }

        // 删除帐户信息
        accountDao.deleteAccount(account.getAccountId(), tenantId);
        // 删除帐户作为成员的信息
        appCenterMapper.deleteAsMember(account.getAccountId(), tenantId);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 更新账户信息
     *
     * @param request 请求
     * @return ZekunResult
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult update(UpdateMiniAccountRequest request) {
        // 判断用户是否存在
        Account account = queryAccount(request.getTenantId(), request.getUserId());
        if (account == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.USER.NOT.EXIST");
        }
        if (buildUpdateAccount(account, request)) {
            log.warn("No account information to update.");
            return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
        }
        accountDao.updateAccount(account);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private boolean buildUpdateAccount(Account account, UpdateMiniAccountRequest request) {
        boolean changeFlag = false;
        // 目前只支持更新名称、email、号码信息、状态信息, 不传或者传空则不更新
        if (!StringUtils.isEmpty(request.getTenantName())) {
            account.setTenantName(request.getTenantName());
            changeFlag = true;
        }
        if (!StringUtils.isEmpty(request.getUserName())) {
            account.setUserName(request.getUserName());
            changeFlag = true;
        }
        if (!StringUtils.isEmpty(request.getStatus())) {
            account.setStatus(request.getStatus());
            changeFlag = true;
        }
        if (!StringUtils.isEmpty(request.getEmail())) {
            account.setEmail(request.getEmail());
            changeFlag = true;
        }
        if (!StringUtils.isEmpty(request.getPhoneNumber())) {
            account.setPhoneNumber(request.getPhoneNumber());
            changeFlag = true;
        }
        Instant instant = Instant.now();
        account.setModifyTime(instant);
        return changeFlag;
    }

    /**
     * 超管查询所有账号信息
     *
     * @param accountListRequest 请求体
     * @return 分页的账号信息
     * @since 2022-3-9
     */
    @Override
    public MiniAppResponse<Account> queryAccountList(AccountManageRequest accountListRequest) {
        List<Account> accountInfos = accountDao.queryAccountList(accountListRequest, AccountType.DEVELOPER,
                ZekunContext.getTenantId());
        // email脱敏
        desensitize(accountInfos);
        Pagination pagination = new Pagination(accountListRequest.getPage(),
                accountListRequest.getPageSize(), accountInfos.size());
        PageHelp pageHelp = new PageHelp();
        List<Account> info = pageHelp.interceptPageListData(accountInfos, pagination);
        return new MiniAppResponse<>(info, pagination);
    }

    /**
     * 根据JWT声明同步租户账号
     *
     * @param claims Claims
     * @return ZekunResult
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult syncAccountFromClaims(Claims claims) {
        String tenantId = claims.get("tenantID", String.class);
        String userId = claims.get("userID", String.class);
        String tenantName = claims.get("tenantName", String.class);
        String userName = claims.get("username", String.class);
        Account account = queryAccount(tenantId, userId);
        if (account == null) {
            CreateMiniAccountRequest request = new CreateMiniAccountRequest();
            request.setTenantId(tenantId);
            request.setTenantName(tenantName);
            request.setUserId(userId);
            request.setUserName(userName);
            // 创建新用户
            account = buildAccount(request);
            accountDao.insertAccount(account);
            // 把新用户加到小程序开发群组表t_miniapp_member
            insertMemberTable(tenantId, account.getAccountId());
        } else {
            // 支持更新的用户信息
            account.setTenantName(tenantName);
            account.setUserName(userName);
            accountDao.updateAccount(account);
        }
        return new ZekunResult(ZekunResultType.SUCCESS, "", account);
    }

    /**
     * 查询数据库中admin帐户的数量
     *
     * @return admin帐户的数量
     */
    @Override
    public int countAdmins() {
        return accountDao.countAdmins();
    }

    private void insertMemberTable(String tenantId, String accountId) {
        // 从t_miniapp表中过滤出有效mappIds
        List<String> mappIds = appCenterMapper.queryAppIdsByTenantId(tenantId);
        List<AppMemberInfo> appMemberInfos = new ArrayList<>(mappIds.size());
        // 循环插入到该租户下的所有app中
        for (String appId : mappIds) {
            Instant instant = Instant.now();
            AppMemberInfo memberInfo = new AppMemberInfo();
            memberInfo.setMappId(appId);
            memberInfo.setTenantId(tenantId);
            memberInfo.setMappMemberId(MiniAppUtils.getUUID());
            memberInfo.setMemberAccountId(accountId);
            memberInfo.setMemberRole(MemberRole.DEV);
            memberInfo.setStatus(MemberStatus.NORMAL);
            memberInfo.setCreateTime(instant);
            appMemberInfos.add(memberInfo);
        }
        if (appMemberInfos.size() != 0) {
            appDao.batchInsertAppMember(appMemberInfos);
        }
    }

    private Account buildAccount(CreateMiniAccountRequest request) {
        Account account = new Account();
        account.setTenantId(request.getTenantId());
        account.setTenantName(request.getTenantName());
        account.setUserId(request.getUserId());
        account.setUserName(request.getUserName());
        account.setAccountType(request.getAccountType() == null ? "DEVELOPER" : request.getAccountType());
        account.setAccountClass(request.getAccountClass() == null ? "PERSONAL" : request.getAccountClass());
        account.setEmail(request.getEmail());
        account.setPhoneNumber(request.getPhoneNumber());

        account.setAccountId(MiniAppUtils.getUUID());
        account.setStatus("ACTIVE");
        Instant instant = Instant.now();
        account.setStatusTime(instant);
        account.setCreateTime(instant);
        account.setModifyTime(instant);

        return account;
    }

    private void desensitize(List<Account> accountInfos) {
        accountInfos.forEach(account -> {
            if (!StringUtil.isEmpty(account.getEmail())) {
                account.setEmail(DataMasking.mask("email", account.getEmail()));
            }
            if (!StringUtil.isEmpty(account.getPhoneNumber())) {
                account.setPhoneNumber(DataMasking.mask("phone", account.getPhoneNumber()));
            }
        });
    }
}
