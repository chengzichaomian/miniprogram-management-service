/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.ctx;

import java.util.HashMap;
import java.util.Map;

/**
 * 上下文信息
 * 用于获取登录用户、租户相关信息
 *
 * @since 2022-02-25
 */
public class ZekunContext {
    private static ThreadLocal<Context> localSession = ThreadLocal.withInitial(Context::new);

    private ZekunContext() {}

    private static class Context {
        UserInfo userInfo;

        Map<String, Object> ctxData = new HashMap<>();
    }

    /**
     * OperatorInfo上下文用户信息
     *
     */
    private static class UserInfo {
        String tenantId;
        String tenantName;
        String userId;
        String userName;
        String accountId;
        String accountType;
        String siteId;
    }

    /**
     * Init context *
     *
     * @param tenantId tenant id
     * @param tenantName tenantName
     * @param userId user id
     * @param userName userName
     * @param accountId accountId
     * @param accountType accountType
     */
    public static void initContext(
            String tenantId, String tenantName, String userId, String userName, String accountId, String accountType) {
        UserInfo info = new UserInfo();
        info.tenantId = tenantId;
        info.tenantName = tenantName;
        info.userId = userId;
        info.userName = userName;
        info.accountId = accountId;
        info.accountType = accountType;
        init(info);
    }

    private static void init(UserInfo userInfo) {
        localSession.get().userInfo = userInfo;
        localSession.get().ctxData.clear();
    }

    /**
     * Gets tenant id *
     *
     * @return the tenant id
     */
    public static String getTenantId() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.tenantId : null;
    }

    /**
     * Gets tenant name *
     *
     * @return the tenant name
     */
    public static String getTenantName() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.tenantName : null;
    }

    /**
     * Sets tenant id
     *
     * @param tenantId tenant id
     */
    public static void setTenantId(String tenantId) {
        UserInfo info = localSession.get().userInfo;
        if (info == null) {
            info = new UserInfo();
            localSession.get().userInfo = info;
        }
        info.tenantId = tenantId;
    }

    /**
     * Gets user id *
     *
     * @return the user id
     */
    public static String getUserId() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.userId : null;
    }

    /**
     * Gets user name *
     *
     * @return the user name
     */
    public static String getUserName() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.userName : null;
    }

    /**
     * Gets account id *
     *
     * @return the account id
     */
    public static String getAccountId() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.accountId : null;
    }

    /**
     * Gets Account Type *
     *
     * @return the Account Type
     */
    public static String getAccountType() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.accountType : null;
    }

    /**
     * Sets siteId
     *
     * @param siteId siteId
     */
    public static void setSiteId(String siteId) {
        UserInfo info = localSession.get().userInfo;
        if (info == null) {
            info = new UserInfo();
            localSession.get().userInfo = info;
        }
        info.siteId = siteId;
    }

    /**
     * Gets siteId
     *
     * @return siteId
     */
    public static String getSiteId() {
        UserInfo info = localSession.get().userInfo;
        return info != null ? info.siteId : null;
    }
}
