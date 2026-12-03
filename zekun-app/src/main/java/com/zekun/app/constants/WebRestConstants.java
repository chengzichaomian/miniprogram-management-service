/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.constants;

/**
 * web接口定义
 *
 * @since 2022-05-23
 */
public class WebRestConstants {
    /**
     * 帐号管理模块
     */
    public static final String ACCOUNT_MODULE = "account-management";

    /**
     * 小程序管理模块
     */
    public static final String MINIAPP_MANAGE_MODULE = "miniapp-manager";

    /**
     * 小程序自服务模块
     */
    public static final String MINIAPP_SERVICE_MODULE = "miniapp-service";

    /**
     * 配置管理模块
     */
    public static final String CONFIG_MANAGEMENT = "config-management";

    /**
     * 通知中心模块
     */

    /**
     * 宿主应用管理模块
     */
    public static final String HOSTAPP_MANAGE_MODULE = "hostapp-manager";

    /**
     * 健康检查接口
     */
    public static final String HEALTH_CHECK = "/zekun-cloud/api/healthcheck";

    /**
     * 帐号管理服务
     */
    public static final String ACCOUNT_MANAGEMENT_V1 = "/zekun-cloud/api/web/account-management/v1";

    /**
     * 小程序管理服务
     */
    public static final String MINIAPP_MANAGEMENT_V1 = "/zekun-cloud/api/web/miniapp-manager/v1";

    /**
     * 宿主应用管理服务
     */
    public static final String HOSTAPP_MANAGEMENT_V1 = "/zekun-cloud/api/web/hostapp-manager/v1";

    /**
     * 小程序自服务
     */
    public static final String MINIAPP_SERVICE_V1 = "/zekun-cloud/api/web/miniapp-service/v1";

    /**
     * 小程序配置管理
     */
    public static final String CONFIG_MANAGEMENT_V1 = "/zekun-cloud/api/web/config-management/v1";

    /**
     * 消息通知服务
     */

    /**
     * 第三方服务
     */
    public static final String THIRD_PART_MODULE = "/zekun-cloud/api/web/thirds/v1";

    /**
     * 查询登录的帐户
     */
    public static final String QUERY_LOGIN_ACCOUNT = "/account/current";

    /**
     * 查询所有帐户
     */
    public static final String QUERY_ALL_ACCOUNT = "/accounts/list";

    /**
     * 根据帐号id查询帐户信息
     */
    public static final String QUERY_ACCOUNTS_BY_ID = "/accounts/queryByAccountId";

    /**
     * 所有小程序列表
     */
    public static final String QUERY_APPLIST = "/miniapps/list";

    /**
     * 查询小程序基本信息
     */
    public static final String QUERY_APP_BASE_INFO = "/miniapps/queryBase";

    /**
     * 查询小程序版本信息
     */
    public static final String QUERY_APP_VERSION_INFO = "/miniapps/queryVersions";

    /**
     * 查询小程序成员信息
     */
    public static final String QUERY_APP_MEMBER_INFO = "/miniapps/queryMembers";

    /**
     * 查询所有待审核小程序
     */
    public static final String QUERY_AUDIT_APPLIST = "/audit/list";

    /**
     * 小程序审核结果
     */
    public static final String QUERY_AUDIT_RESULT = "/audit/result";

    /**
     * 查询所有审核记录
     */
    public static final String QUERY_AUDIT_RECORD_LIST = "/record/list";

    /**
     * 管理员解禁应用
     */
    public static final String ACTIVE_MINIAPP = "/miniapps/active";

    /**
     * 管理员禁用应用
     */
    public static final String INACTIVE_MINIAPP = "/miniapps/inactive";

    /**
     * 管理员废弃小程序
     */
    public static final String DEPRECATE_MINIAPP = "/miniapps/deprecate";

    /**
     * 创建小程序
     */
    public static final String CREATE_MINIAPP = "/miniapps/create";

    /**
     * 查询某个小程序详情
     */
    public static final String QUERY_MINIAPP = "/miniapps/query";

    /**
     * 更新指定小程序
     */
    public static final String UPDATE_MINIAPP = "/miniapps/update";

    /**
     * 查询上线或曾上线的小程序
     */
    public static final String QUERY_ONLINED_MINIAPP = "/miniapps/onlinedApp/query";

    /**
     * 查询小程序评分反馈记录列表
     */
    public static final String QUERY_FEEDBACK_LIST = "/feedback/queryFeedbackList";

    /**
     * 查询小程序白名单列表
     */
    public static final String QUERY_WHITE_LIST = "/miniapps/getWhiteList";

    /**
     * 更新小程序白名单列表
     */
    public static final String UPDATE_WHITE_LIST = "/miniapps/updateWhiteList";

    /**
     * 插入小程序白名单列表
     */
    public static final String INSERT_WHITE_LIST = "/miniapps/insertWhiteList";

    /**
     * 开发者查询小程序版本信息
     */
    public static final String QUERY_VERSION = "/version-management/queryVersions";

    /**
     * 开发者提交审核
     */
    public static final String SUBMIT_AUDIT_VERSION = "/version-management/auditVersion";

    /**
     * 发布小程序
     */
    public static final String RELEASE_VERSION = "/version-management/releaseVersion";

    /**
     * 回退未通过版本
     */
    public static final String ROLLBACK_VERSION = "/version-management/rollbackVersion";

    /**
     * 取消审核版本
     */
    public static final String CANCEL_AUDIT_VERSION = "/version-management/cancelAuditVersion";

    /**
     * 删除小程序发布版本
     */
    public static final String DELETE_VERSION = "/version-management/deleteDevelopVersion";

    /**
     * 下架版本
     */
    public static final String OFFLINE_VERSION = "/version-management/offlineVersion";

    /**
     * 回滚到上个发布版本
     */
    public static final String ROLLBACK_PRE_VERSION = "/version-management/backToPreVersion";

    /**
     * 删除小程序
     */
    public static final String DELETE_MINIAPP = "/miniapps/delete";

    /**
     * 修改小程序状态服务
     */
    public static final String CHANGE_MINIAPP_STATUS = "/miniapps/changeSuspendStatus";

    /**
     * 设置体验版本
     */
    public static final String SET_TRIAL_VERSION = "/version-management/setTrialVersion";

    /**
     * 取消体验版本
     */
    public static final String CANCEL_TRIAL_VERSION = "/version-management/cancelTrialVersion";

    /**
     * 设置测试版本
     */
    public static final String SET_TEST_VERSION = "/version-management/setTestVersion";

    /**
     * 取消测试版本
     */
    public static final String CANCEL_TEST_VERSION = "/version-management/cancelTestVersion";

    /**
     * 查询体验版本二维码
     */
    public static final String QUERY_TRIAL_VERSION_QRCODE = "/version-management/queryTrialQrCode";

    /**
     * 上传小程序包
     */
    public static final String UPLOAD_MINIAPP_PACKAGE = "/version-management/package/upload";

    /**
     * 保存版本启动参数
     */
    public static final String SAVE_VERSION_CONFIG = "/version-management/saveVersionConfig";

    /**
     * 获取版本启动参数
     */
    public static final String QUERY_VERSION_CONFIG = "/version-management/getVersionConfig";

    /**
     * 获取csrf token
     */
    public static final String FETCH_CSRF_TOKEN = "/csrf/fetch";

    /**
     * 获取配置信息
     */
    public static final String GET_CONFIG_INTO = "/miniapps/getConfigInfo";

    /**
     * 更新秘钥配置
     */
    public static final String UPDATE_KEY_CONFIG = "/updateKeyInfo";

    /**
     * 注册宿主应用
     */
    public static final String REGISTER_HOSTAPP = "/registerHost";

    /**
     * 修改宿主应用
     */
    public static final String UPDATE_HOSTAPP = "/updateHost";

    /**
     * 查询宿主应用
     */
    public static final String QUERY_HOSTAPP = "/queryHost";

    /**
     * 查询所有宿主应用
     */
    public static final String QUERY_ALL_HOSTAPP = "/queryHostList";
}
