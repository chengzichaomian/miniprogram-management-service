/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.constants;

/**
 * 功能描述
 *
 * @since 2022-05-23
 */
public class RestConstants {
    /**
     * 服务模块
     */
    public static final String APP_MODULE = "app-module";

    /**
     * 服务模块
     */
    public static final String ACCOUNT_MODULE = "account-manager";

    /**
     * 小程序管理模块
     */
    public static final String MINIAPP_MODULE = "miniapp-manager";

    /**
     * 宿主应用管理模块
     */
    public static final String HOSTAPP_MODULE = "hostapp-manager";

    /**
     * 站点管理模块
     */
    public static final String SITE_MODULE = "site-management";

    /**
     * 小程序管理模块
     */
    public static final String MANAGEMENT_MODULE = "management-server";

    /**
     * 小程序审核模块
     */
    public static final String AUDIT_MANAGEMENT_MODULE = "audit-management";

    /**
     * 小程序版本管理模块
     */
    public static final String VERSION_MANAGEMENT_MODULE = "version-management";

    /**
     * 配置管理模块
     */
    public static final String CONFIG_MANAGEMENT_MODULE = "config-management";

    /**
     * 设备管理模块
     */
    public static final String DEVICE_MANAGEMENT_MODULE = "device-management";

    /**
     * 二维码管理模块
     */
    public static final String QR_CODE_MODULE = "qr-code-management";

    /**
     * 健康检查接口
     */
    public static final String HEALTH_CHECK = "/zekun-cloud/api/healthcheck";

    /**
     * 宿主app调用小程序模块
     */
    public static final String APP_MANAGE_PATH = "/zekun-cloud/api/app/miniapp-management/v1";

    /**
     * 宿主app调用版本模块
     */
    public static final String VERSION_MANAGE_PATH = "/zekun-cloud/api/app/version-management/v1";

    /**
     * INNER账户服务
     */
    public static final String INNER_ACCOUNT_PATH = "/zekun-cloud/api/inner/account-manager/v1";

    /**
     * INNER配置管理服务
     */
    public static final String INNER_CONFIG_MANAGEMENT_PATH = "/zekun-cloud/api/inner/config-management/v1";

    /**
     * INNER小程序服务
     */
    public static final String INNER_APP_CENTER_PATH = "/zekun-cloud/api/inner/management-server/v1/appcenter";

    /**
     * INNER小程序管理服务
     */
    public static final String INNER_APP_MANAGEMENT_PATH = "/zekun-cloud/api/inner/management-server/v1/appmanagement";

    /**
     * INNER小程序管理服务
     */
    public static final String INNER_PKG_MANAGEMENT_PATH = "/zekun-cloud/api/inner/management-server/v1/package";

    /**
     * INNER小程序审核管理服务
     */
    public static final String INNER_APP_AUDIT_PATH = "/zekun-cloud/api/inner/audit-management/v1/audit";

    /**
     * INNER小程序版本管理服务
     */
    public static final String INNER_VERSION_MANAGEMENT_PATH = "/zekun-cloud/api/inner/version-management/v1/version";

    /**
     * INNER版本启动参数管理服务
     */
    public static final String INNER_VERSION_CONFIG_PATH = "/zekun-cloud/api/inner/version-management/v1/config";

    /**
     * INNER宿主服务
     */
    public static final String INNER_HOST_APP_PATH = "/zekun-cloud/api/inner/hostapp-manager/v1";

    /**
     * OPEN小程序服务
     */
    public static final String OPEN_MINIAPP_PATH = "/zekun-cloud/api/open/miniapp-manager/v1/miniapp";

    /**
     * OPEN帐户服务
     */
    public static final String OPEN_ACCOUNT_PATH = "/zekun-cloud/api/open/account-manager/v1";

    /**
     * OPEN宿主应用服务
     */
    public static final String OPEN_HOST_APP_PATH = "/zekun-cloud/api/open/hostapp-manager/v1";

    /**
     * OPEN小程序审核
     */
    public static final String OPEN_AUDIT_MANAGER_PATH = "/zekun-cloud/api/open/audit-management/v1/audit";

    /**
     * OPEN站点服务
     */
    public static final String OPEN_SITE_PATH = "/zekun-cloud/api/open/site-management/v1/site";

    /**
     * OPEN设备管理
     */
    public static final String OPEN_DEVICE_MANAGER_PATH = "/zekun-cloud/api/open/device-management/v1";

    /**
     * 二维码管理
     */
    public static final String QR_CODE_PATH = "/zekun-cloud/api/open/miniapp-manager/v1/qr_code";

    /**
     * IDE小程序服务
     */
    public static final String IDE_MINIAPP_PATH = "/zekun-cloud/api/ide/miniapp-manager/v1/miniapp";

    /**
     * 查询已上线小程序
     */
    public static final String QUERY_RELEASE_APP = "/releaseApp/query";

    /**
     * 查询最新版本
     */
    public static final String QUERY_LATEST_VERSION = "/latestVersion/query";

    /**
     * 获取体验版本
     */
    public static final String QUERY_TRIAL_VERSION = "/trialApp/query";

    /**
     * 查询子包
     */
    public static final String QUERY_SUB_PACKAGE = "/subPkg/query";

    /**
     * 获取用于对象存储直传的临时 URL
     */
    public static final String QUERY_UPLOAD_STORAGE_URL = "/tempUploadUrl/query";

    /**
     * 创建小程序评分意见反馈
     */
    public static final String UPLOAD_APP_FEEDBACK = "/feedback/upload";

    /**
     * 查询当前用户信息
     */
    public static final String QUERY_CURRENT_ACCOUNT = "/account/current";

    /**
     * 管理员查询所有账号信息
     */
    public static final String QUERY_ACCOUNT_LIST = "/manager/queryAccountList";

    /**
     * 查询小程序列表
     */
    public static final String QUERY_APPLIST = "/queryAppList";

    /**
     * 开发者暂停小程序
     */
    public static final String CHANGE_APP_STATUS = "/changeSuspendStatus";

    /**
     * 管理员基于宿主列表查询上线或者曾上线的小程序列表
     */
    public static final String QUERY_ONLINED_APPS = "/onlinedApp/query";

    /**
     * 管理员查询某个小程序的版本信息
     */
    public static final String ADMIN_QUERY_APP_VERSIONS = "/queryAppVersions";

    /**
     * 管理员查询某个小程序的成员信息
     */
    public static final String ADMIN_QUERY_APP_MEMBERS = "/queryAppMembers";

    /**
     * 管理员解禁应用
     */
    public static final String ADMIN_ACTIVE_APP = "/active";

    /**
     * 管理员禁用应用
     */
    public static final String ADMIN_INACTIVE_APP = "/inactive";

    /**
     * 管理员禁用应用
     */
    public static final String ADMIN_DEPRECATE_APP = "/deprecate";

    /**
     * 待审核列表
     */
    public static final String TO_BE_AUDIT_APP_LIST = "/list";

    /**
     * 管理员查审核小程序结果
     */
    public static final String QUERY_AUDIT_RESULT = "/result";

    /**
     * 管理员查审核记录
     */
    public static final String QUERY_AUDIT_RECORD_LIST = "/recordList";

    /**
     * inner上传开发版本
     */
    public static final String INNER_UPLOAD_PACKAGE = "/upload";

    /**
     * inner开发者发布小程序版本
     */
    public static final String PUBLISH_APP_VERSION = "/publish";

    /**
     * inner回退审核未通过版本
     */
    public static final String ROLLBACK_APP_VERSION = "/return";

    /**
     * inner开发者撤回审核版本
     */
    public static final String CANCEL_AUDIT_VERSION = "/cancel";

    /**
     * inner开发者提交审核版本
     */
    public static final String SUBMIT_AUDIT_VERSION = "/audit";

    /**
     * inner开发者删除小程序发布版本
     */
    public static final String DELETE_VERSION = "/deleteDevelopVersion";

    /**
     * inner开发者下架版本
     */
    public static final String OFFLINE_VERSION = "/offline";

    /**
     * inner开发者回退上一发布版本
     */
    public static final String BACK_TO_PRE_VERSION = "/backToPre";

    /**
     * inner开发者设置体验版本
     */
    public static final String SET_TRIAL_VERSION = "/setTrial";

    /**
     * inner开发者取消体验版本
     */
    public static final String CANCLE_TRIAL_VERSION = "/cancelTrial";

    /**
     * inner开发者设置测试版本
     */
    public static final String SET_TEST_VERSION = "/setTest";

    /**
     * inner开发者取消测试版本
     */
    public static final String CANCEL_TEST_VERSION = "/cancelTest";

    /**
     * OPEN上传开发版本
     */
    public static final String UPLOAD_PACKAGE = "/package/upload";

    /**
     * ide开发者查询小程序版本信息
     */
    public static final String QUERY_VERSION = "version/query";

    /**
     * 创建操作
     */
    public static final String CREATE = "/create";

    /**
     * 更新操作
     */
    public static final String UPDATE = "/update";

    /**
     * 查询操作
     */
    public static final String QUERY = "/query";

    /**
     * 删除操作
     */
    public static final String DELETE = "/delete";

    /**
     * 保存操作
     */
    public static final String SAVE = "/save";

    /**
     * 查询小程序基本信息
     */
    public static final String QUERY_MINIAPP_INFO = "/queryAppBaseInfo";

    /**
     * 查询当前租户下所有宿主应用中审核通过数量
     */
    public static final String QUERY_APPROVED_COUNT = "/queryApprovedCount";

    /**
     * 查询自研小程序列表
     */
    public static final String QUERY_SELFDEV_APPLIST = "/querySelfDevAppList";

    /**
     * 查询第三方小程序列表
     */
    public static final String QUERY_THIRD_PARTY_APPLIST = "/queryThirdPartyAppList";

    /**
     * INNER注册宿主应用
     */
    public static final String REGISTER_HOSTAPP = "/registerHost";

    /**
     * INNER修改宿主应用
     */
    public static final String UPDATE_HOSTAPP = "/updateHost";

    /**
     * 删除宿主应用
     */
    public static final String DELETE_HOSTAPP = "/deleteHost";

    /**
     * INNER按名称查询宿主应用
     */
    public static final String QUERY_HOSTAPP = "/queryHost";

    /**
     * INNER查询所有宿主应用
     */
    public static final String QUERY_HOSTAPP_LIST = "/queryHostList";

    /**
     * Open查询所有宿主应用
     */
    public static final String QUERY_ALL_HOSTS = "/queryAllHosts";

    /**
     * 租户关联宿主应用
     */
    public static final String ASSOCIATE_HOSTS = "/associateHosts";

    /**
     * 租户解除与宿主应用的关联关系
     */
    public static final String DISSOCIATE_HOSTS = "/dissociateHosts";

    /**
     * 查询租户关联的宿主应用
     */
    public static final String QUERY_ASSOCIATED_HOSTS = "/queryAssociatedHosts";

    /**
     * 查询当前用户是否是小程序成员
     */
    public static final String IS_APP_MEMBER = "/isAppMember";

    /**
     * 删除帐户信息
     */
    public static final String DELETE_ACCOUNT = "/deleteAccount";

    /**
     * 获取配置信息
     */
    public static final String GET_CONFIG_INTO = "/getConfigInfo";

    /**
     * 查询小程序评分反馈
     */
    public static final String QUERY_FEEDBACK_LIST = "/queryFeedbackList";

    /**
     * 更新秘钥配置
     */
    public static final String UPDATE_KEY_CONFIG = "/updateKeyInfo";

    /**
     * 查询小程序白名单
     */
    public static final String QUERY_WHITE_LIST = "/getWhiteList";

    /**
     * 查询版本启动参数
     */
    public static final String QUERY_VERSION_CONFIG = "/getVersionConfig";

    /**
     * 新增小程序白名单
     */
    public static final String INSERT_WHITE_LIST = "/insertWhiteList";

    /**
     * 更新小程序白名单
     */
    public static final String UPDATE_WHITE_LIST = "/updateWhiteList";

    /**
     * 查询未读消息
     */
    public static final String QUERY_UNREAD_MESSAGE = "/queryUnreadMessage";

    /**
     * 查询所有消息
     */
    public static final String QUERY_ALL_MESSAGE = "/queryAllMessage";

    /**
     * 查询所有消息
     */
    public static final String SET_READ_MESSAGE = "/setMessageAsRead";

    /**
     * 加盟站点
     */
    public static final String JOIN_SITE = "/join";

    /**
     * 解除站点加盟
     */
    public static final String QUIT_SITE = "/quit";

    /**
     * 更新站点加盟状态
     */
    public static final String CHANGE_SITE_JOIN_STATUS = "/joinStatus";

    /**
     * 查询租户下设备数量
     */
    public static final String QUERY_TENANT_DEVICE = "/queryTenantDevice";

    /**
     * 更新小程序宿主信息
     */
    public static final String UPDATE_HOST_APP = "/updateHostAppofMiniApp";

    /**
     * 生成二维码
     */
    public static final String CREATE_QR_CODE = "/createQrCode";

    /**
     * 根据二维码信息获取版本
     */
    public static final String SDK_QUERY_VERSION = "/queryByVersion";
}
