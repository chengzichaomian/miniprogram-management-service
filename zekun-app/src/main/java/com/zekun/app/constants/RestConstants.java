/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.constants;

/**
 * RestTemplate常量
 *
 * @since 2022-3-7
 */
public class RestConstants {
    /**
     * 管理员查询所有小程序信息
     */
    public static final String MANAGER_QUERY_APP_LIST_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/queryAppList";

    /**
     * 管理员解禁应用
     */
    public static final String MANAGER_ACTIVE_APP_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/active";

    /**
     * 管理员禁用应用
     */
    public static final String MANAGER_INACTIVE_APP_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/inactive";

    /**
     * 管理员废弃应用
     */
    public static final String MANAGER_DEPRECATE_APP_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/deprecate";

    /**
     * 管理员查询小程序基本信息
     */
    public static final String MANAGER_QUERY_APP_BASE_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/queryAppBaseInfo";

    /**
     * 管理员查询小程序版本信息
     */
    public static final String MANAGER_QUERY_APP_VERSIONS_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/queryAppVersions";

    /**
     * 管理员查询小程序成员信息
     */
    public static final String MANAGER_QUERY_APP_MEMBERS_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appmanagement/queryAppMembers";

    /**
     * 管理员注册宿主应用
     */
    public static final String MANAGER_REGISTER_HOSTAPP_PATH = "/zekun-cloud/api/inner/hostapp-manager/v1/registerHost";

    /**
     * 管理员更新宿主应用
     */
    public static final String MANAGER_UPDATE_HOSTAPP_PATH = "/zekun-cloud/api/inner/hostapp-manager/v1/updateHost";

    /**
     * 管理员查询宿主应用
     */
    public static final String MANAGER_QUERY_HOSTAPP_PATH = "/zekun-cloud/api/inner/hostapp-manager/v1/queryHost";

    /**
     * 开发者查询所有宿主应用
     */
    public static final String MANAGER_QUERY_ALL_HOSTAPP_PATH
            = "/zekun-cloud/api/inner/hostapp-manager/v1/queryHostList";

    /**
     * 创建宿主app的bundle信息
     */
    public static final String CREATE_HOSTAPP_BUNDLE_PATH
            = "/zekun-cloud/api/inner/hostapp-manager/v1/registerHostBundle";

    /**
     * 更新宿主app的bundle信息
     */
    public static final String UPDATE_HOSTAPP_BUNDLE_PATH
            = "/zekun-cloud/api/inner/hostapp-manager/v1/updateHostBundle";

    /**
     * 管理员查询所有账号信息
     */
    public static final String MANAGER_QUERY_ACCOUNT_LIST_PATH
            = "/zekun-cloud/api/inner/account-manager/v1/manager/queryAccountList";

    /**
     * 管理员审核结果
     */
    public static final String MANAGER_QUERY_AUDIT_RESULT_PATH
            = "/zekun-cloud/api/inner/audit-management/v1/audit/result";

    /**
     * 管理员查询所有待审核小程序
     */
    public static final String MANAGER_QUERY_AUDITAPP_LIST_PATH
            = "/zekun-cloud/api/inner/audit-management/v1/audit/list";

    /**
     * 查询帐号信息
     */
    public static final String ACCOUNT_CURRENT_QUERY_PATH = "/zekun-cloud/api/inner/account-manager/v1/account/current";

    /**
     * 管理员查询所有审核记录
     */
    public static final String MANAGER_QUERY_RECORD_LIST_PATH
            = "/zekun-cloud/api/inner/audit-management/v1/audit/recordList";

    /**
     * 开发者查询小程序
     */
    public static final String DEVELOPER_QUERY_APP_LIST_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/queryAppList";

    /**
     * 开发者创建小程序
     */
    public static final String DEVELOPER_CREATE_MINIAPP_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/create";

    /**
     * 开发者查询某个小程序信息
     */
    public static final String DEVELOPER_QUERY_APP_DETAIL_URL
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/query";

    /**
     * 开发者更新小程序信息
     */
    public static final String DEVELOPER_UPDATE_APP_URL
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/update";

    /**
     * 管理者基于宿主列表查询上线或曾上线的小程序列表
     */
    public static final String QUERY_ONLINED_APP_LIST_PATH
        = "/zekun-cloud/api/inner/management-server/v1/appcenter/onlinedApp/query";

    /**
     * 开发者查询小程序版本信息
     */
    public static final String DEVELOPER_QUERY_VERSIONS_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/query";

    /**
     * 开发者提交审核版本
     */
    public static final String DEVELOPER_AUDIT_VERSION_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/audit";

    /**
     * 开发者发布小程序版本
     */
    public static final String DEVELOPER_PUBLISH_VERSIONS_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/publish";

    /**
     * 开发者回退审核未通过的版本
     */
    public static final String DEVELOPER_RETURN_VERSIONS_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/return";

    /**
     * 开发者撤回审核版本
     */
    public static final String DEVELOPER_CANCEL_AUDIT_VERSIONS_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/cancel";

    /**
     * 开发者删除小程序开发版本
     */
    public static final String DEVELOPER_DELETE_DEVELOP_VERSION_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/deleteDevelopVersion";

    /**
     * 开发者下架版本
     */
    public static final String DEVELOPER_OFFLINE_VERSIONS_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/offline";

    /**
     * 开发者设置体验版本
     */
    public static final String DEVELOPER_SET_TRIAL_VERSION_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/setTrial";

    /**
     * 开发者取消体验版本
     */
    public static final String DEVELOPER_CANCEL_TRIAL_VERSION_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/cancelTrial";

    /**
     * 开发者设置测试版本
     */
    public static final String DEVELOPER_SET_TEST_VERSION_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/setTest";

    /**
     * 开发者取消测试版本
     */
    public static final String DEVELOPER_CANCEL_TEST_VERSION_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/cancelTest";

    /**
     * 开发者回退上一发布版本
     */
    public static final String DEVELOPER_ROLLBACK_VERSIONS_PATH
            = "/zekun-cloud/api/inner/version-management/v1/version/backToPre";

    /**
     * 开发者保存版本启动参数
     */
    public static final String SAVE_VERSION_CONFIG_PATH = "/zekun-cloud/api/inner/version-management/v1/config/save";

    /**
     * 开发者查询版本启动参数
     */
    public static final String QUERY_VERSION_CONFIG_PATH = "/zekun-cloud/api/inner/version-management/v1/config/query";

    /**
     * 开发者删除小程序
     */
    public static final String DEVELOPER_DELETE_APP = "/zekun-cloud/api/inner/management-server/v1/appcenter/delete";

    /**
     * 开发者暂停小程序服务
     */
    public static final String DEVELOPER_SUSPEND_APP_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/changeSuspendStatus";

    /**
     * 开发者上传小程序包
     */
    public static final String DEVELOPER_UPLOAD_PKG = "/zekun-cloud/api/inner/management-server/v1/package/upload";

    /**
     * 查询当前用户是否是小程序成员
     */
    public static final String IS_APP_MEMBER = "/zekun-cloud/api/inner/version-management/v1/version/isAppMember";

    /**
     * 获取配置信息
     */
    public static final String GET_CONFIG_INFO_PATH = "/zekun-cloud/api/inner/config-management/v1/getConfigInfo";

    /**
     * 查询某小程序所有评分反馈的列表
     */
    public static final String QUERY_FEEDBACK_LIST_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/queryFeedbackList";

    /**
     * 查询某小程序白名单列表
     */
    public static final String QUERY_WHITE_LIST_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/getWhiteList";

    /**
     * 更新某小程序白名单列表
     */
    public static final String UPDATE_WHITE_LIST_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/updateWhiteList";

    /**
     * 新增某小程序白名单列表
     */
    public static final String INSERT_WHITE_LIST_PATH
            = "/zekun-cloud/api/inner/management-server/v1/appcenter/insertWhiteList";

    /**
     * 更新签名秘钥信息
     */
    public static final String UPDATE_SIGNATURE_KEYS = "/zekun-cloud/api/inner/config-management/v1/updateKeyInfo";

}
