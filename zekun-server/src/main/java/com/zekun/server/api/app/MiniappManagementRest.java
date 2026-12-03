/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.app;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.ConfigInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.PreSignedUploadInfo;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryLatestVersionRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryReleaseAppsRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryTempUploadUrlRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.ReleaseAppInfo;
import com.zekun.server.bean.hostapp.miniappmanagement.MiniAppInfoWithoutHost;
import com.zekun.server.bean.hostapp.miniappmanagement.SdkHeaderRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.SubPackageRequest;
import com.zekun.server.bean.versionmanagement.TrialAppRequest;
import com.zekun.server.bean.versionmanagement.VersionAppRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.constants.Constants;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.ConfigManagementService;
import com.zekun.server.service.MiniappManagementService;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.service.versionmanagement.VersionManagementService;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 宿主 app 调用小程序相关接口
 *
 * @since 2022-03-15
 */
@RestController
@RequestMapping(value = RestConstants.APP_MANAGE_PATH, produces = "application/json")
public class MiniappManagementRest {
    @Autowired
    private MiniappManagementService miniappManagementService;

    @Autowired
    private ConfigManagementService configManagementService;

    @Autowired
    private StorageService storageService;

    @Autowired
    private VersionManagementService versionManagementService;

    /**
     * 条件查询已上线的小程序
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param request QueryReleaseAppsRequest
     * @return ZekunResult 已上线小程序信息
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.QUERY_RELEASE_APP,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_RELEASE_APP, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<MiniAppResponse<ReleaseAppInfo>> queryReleaseApps(
            @RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId,
            @RequestBody QueryReleaseAppsRequest request) {
        MiniAppResponse<ReleaseAppInfo> data = this.miniappManagementService.queryReleaseApps(request, thirdPartyId);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }

    /**
     * 查询小程序最新版本
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param deviceId 设备ID
     * @param platformId 平台ID
     * @param request QueryLatestVersionRequest
     * @return ZekunResult 小程序最新版本信息
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.QUERY_LATEST_VERSION,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_LATEST_VERSION, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<MiniAppInfoWithoutHost> queryLatestVersion(@RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId,
            @RequestHeader(value = Constants.DEVICE_ID, required = false) String deviceId,
            @RequestHeader(value = Constants.PLATFORM_ID, required = false) String platformId,
            @RequestBody QueryLatestVersionRequest request) {
        // 先校验三方ID是否有权操作请求体中mappId对应的小程序
        miniappManagementService.checkThirdPartyIdValid(request.getMappId(), thirdPartyId);
        SdkHeaderRequest sdkHeaderRequest = new SdkHeaderRequest(thirdPartyId, deviceId, platformId);
        MiniAppInfoWithoutHost latestApp = this.miniappManagementService.queryLatestVersion(request, sdkHeaderRequest);
        return ZekunResultBuilder.successWithData(latestApp, ZekunResultType.SUCCESS);
    }

    /**
     * 扫描二维码获取体验版本
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param request 请求体
     * @return ZekunResult 体验版本
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.QUERY_TRIAL_VERSION,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_TRIAL_VERSION, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<ReleaseAppInfo> queryTrialApp(@RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId,
            @RequestBody TrialAppRequest request) {
        // 先校验三方ID是否有权操作请求体中mappId对应的小程序
        miniappManagementService.checkThirdPartyIdForTrial(request.getMappId(), thirdPartyId, request.getVersion());
        // 校验签名
        this.miniappManagementService.checkTrialSign(request);
        return ZekunResultBuilder.successWithData(miniappManagementService.queryTrialApp(request),
                ZekunResultType.SUCCESS);
    }

    /**
     * 端侧查询子包
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param request 请求体
     * @return ZekunResult 子包信息
     * @since 2022-4-13
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.QUERY_SUB_PACKAGE,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_SUB_PACKAGE, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<ReleaseAppInfo> querySubPkg(@RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId,
            @RequestBody SubPackageRequest request) {
        // 先校验三方ID是否有权操作请求体中指定版本对应的小程序，如果是无效版本还是按正常逻辑走
        VersionInfo versionInfo = versionManagementService.checkMappVersionId(null, request.getMappVersionId());
        this.miniappManagementService.checkThirdPartyIdValid(versionInfo.getMappId(), thirdPartyId);
        return ZekunResultBuilder.successWithData(miniappManagementService.querySubPkg(request),
                ZekunResultType.SUCCESS);
    }

    /**
     * 获取用于对象存储直传的临时 URL
     *
     * @param request 请求体
     * @return ZekunResult 用于临时上传的数据
     * @since 2022-11-14
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.QUERY_UPLOAD_STORAGE_URL,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_UPLOAD_STORAGE_URL, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<PreSignedUploadInfo> queryTempUploadUrl(@RequestBody QueryTempUploadUrlRequest request) {
        PreSignedUploadInfo preSignedUploadInfo = this.storageService.getTempUploadUrl(request.getFileName());
        return ZekunResultBuilder.successWithData(preSignedUploadInfo, ZekunResultType.SUCCESS);
    }

    /**
     * 获取配置信息
     *
     * @return 配置信息
     * @since 2022-11-22
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.GET_CONFIG_INTO,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.GET_CONFIG_INTO)
    @ApiPermission({RoleType.ALL})
    public ZekunResult<ConfigInfo> getConfigInfo() {
        return this.configManagementService.getConfigInfo();
    }

    /**
     * 获取白名单列表
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param request 请求
     * @return 白名单列表
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
            objectType = RestConstants.APP_MANAGE_PATH + RestConstants.QUERY_WHITE_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_WHITE_LIST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<String> queryWhiteList(@RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId,
            @RequestBody QueryAppDetailRequest request) {
        // 先校验三方ID是否有权操作请求体中mappId对应的小程序
        this.miniappManagementService.checkThirdPartyIdValid(request.getMappId(), thirdPartyId);
        String appWhiteList = this.miniappManagementService.queryAppWhiteList(request.getMappId());
        return ZekunResultBuilder.successWithData(appWhiteList, ZekunResultType.SUCCESS);
    }

    /**
     * 根据二维码sign查看小程序信息.
     *
     * @param thirdPartyId 请求头中的三方ID
     * @param deviceId 设备ID
     * @param platformId 平台ID
     * @param request 请求
     * @return 小程序信息
     */
    @AuditLog(moduleName = RestConstants.APP_MODULE,
        objectType = RestConstants.APP_MANAGE_PATH + RestConstants.SDK_QUERY_VERSION,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.SDK_QUERY_VERSION, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<MiniAppInfoWithoutHost> queryByVersion(@RequestHeader(Constants.THIRD_PARTY_ID) String thirdPartyId,
        @RequestHeader(value = Constants.DEVICE_ID, required = false) String deviceId,
        @RequestHeader(value = Constants.PLATFORM_ID, required = false) String platformId,
        @RequestBody VersionAppRequest request) {
        miniappManagementService.checkThirdPartyIdValid(request.getMappId(), thirdPartyId);
        // 校验签名
        miniappManagementService.checkVersionAppRequest(request);
        SdkHeaderRequest sdkHeaderRequest = new SdkHeaderRequest(thirdPartyId, deviceId, platformId);
        return ZekunResultBuilder.successWithData(miniappManagementService.queryAppVersion(request, sdkHeaderRequest),
            ZekunResultType.SUCCESS);
    }
}
