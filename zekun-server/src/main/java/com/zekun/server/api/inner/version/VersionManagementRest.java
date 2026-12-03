/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner.version;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.file.SecurityUtil;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.utils.ConvertUtils;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.hostapp.HostAppBean;
import com.zekun.server.bean.versionmanagement.AuditActionRequest;
import com.zekun.server.bean.versionmanagement.BackToPreVersionRequest;
import com.zekun.server.bean.versionmanagement.DeleteDevelopVersionRequest;
import com.zekun.server.bean.versionmanagement.OfflineVersionRequest;
import com.zekun.server.bean.versionmanagement.ReturnVersionRequest;
import com.zekun.server.bean.versionmanagement.SpecialVersionRequest;
import com.zekun.server.bean.versionmanagement.VersionRequest;
import com.zekun.server.bean.versionmanagement.VersionResponse;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.service.versionmanagement.AuditVersionService;
import com.zekun.server.service.versionmanagement.DevelopVersionService;
import com.zekun.server.service.versionmanagement.ReleaseVersionService;
import com.zekun.server.service.versionmanagement.VersionManagementService;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 版本管理接口
 *
 * @since 2022-3-10
 */
@RestController
@RequestMapping(RestConstants.INNER_VERSION_MANAGEMENT_PATH)
@Slf4j
public class VersionManagementRest {
    @Autowired
    private VersionManagementService versionManagementService;

    @Autowired
    private ReleaseVersionService releaseVersionService;

    @Autowired
    private AuditVersionService auditVersionService;

    @Autowired
    private DevelopVersionService developVersionService;

    @Autowired
    private StorageService storageService;

    @Autowired
    private AppCenterService appCenterService;

    /**
     * 开发者查询小程序版本信息
     *
     * @param versionRequest VersionRequest
     * @return 小程序版本信息
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.QUERY,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<VersionResponse> queryVersions(@RequestBody VersionRequest versionRequest) {
        String accountId = ZekunContext.getAccountId();
        String mappId = versionRequest.getMappId();
        List<String> members = this.versionManagementService.getMembersByMappId(mappId);
        if (members.indexOf(accountId) == -1) {
            log.error("queryVersions auth failed.");
            // 当前用户非dev或者owner，鉴权失败
            return ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED");
        }
        appCenterService.checkMappUnderSite(mappId);
        VersionResponse data = this.versionManagementService.queryVersions(versionRequest, members);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }

    /**
     * 开发者提交审核版本
     *
     * @param request HttpServletRequest
     * @param resp HttpServletResponse
     * @return 提交结果
     * @since 2022-3-15
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.SUBMIT_AUDIT_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.getParameter(\"mappId\")",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.SUBMIT_AUDIT_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult submitAuditVersion(HttpServletRequest request, HttpServletResponse resp) {
        if (request == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 文件处理
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        SecurityUtil.setSecurityResponseHeader(resp);
        String mappId = srcReq.getParameter("mappId");
        versionManagementService.checkDevOrOwner(mappId);
        appCenterService.checkMappUnderSite(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        appCenterService.checkHostAppStatus(mappId);
        UploadedFile[] files = srcReq.getMultipartFiles();
        // 校验审核资源数量
        int legalMaxAuditResourceQuantity = ZekunConfigContext.get().getMaxResourceQuantity();
        if (files.length > legalMaxAuditResourceQuantity) {
            log.error("The number of audit files exceeds the max quantity.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXCEED.QUANTITY");
        }
        // 上传审核文件
        ZekunResult result = this.developVersionService.uploadAuditFiles(files, mappId);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        List<StorageInfo> storageInfos = ConvertUtils.objectToList(result.getData(), StorageInfo.class);

        // 记录审核信息
        return this.developVersionService.recordAuditInfo(srcReq, storageInfos);
    }

    /**
     * 开发者发布小程序版本
     *
     * @param auditActionRequest AuditActionRequest
     * @return 发布结果
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.PUBLISH_APP_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#auditActionRequest.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.PUBLISH_APP_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult publishAppVersion(@RequestBody AuditActionRequest auditActionRequest) {
        String mappId = auditActionRequest.getMappId();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, auditActionRequest.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        String accountId = ZekunContext.getAccountId();
        return this.auditVersionService.publishAppVersion(auditActionRequest, accountId);
    }

    /**
     * 开发者回退审核未通过版本
     *
     * @param returnVersionRequest ReturnVersionRequest
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.ROLLBACK_APP_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#returnVersionRequest.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.ROLLBACK_APP_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult rollbackAppVersion(@RequestBody ReturnVersionRequest returnVersionRequest) {
        String mappId = returnVersionRequest.getMappId();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, returnVersionRequest.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        return this.auditVersionService.rollbackAppVersion(returnVersionRequest);
    }

    /**
     * 开发者撤回审核版本
     *
     * @param auditActionRequest auditActionRequest
     * @return ZekunResult
     * @since 2022-3-30
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.CANCEL_AUDIT_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#auditActionRequest.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.CANCEL_AUDIT_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult cancelAuditVersion(@RequestBody AuditActionRequest auditActionRequest) {
        String mappId = auditActionRequest.getMappId();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, auditActionRequest.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        ZekunResult result = this.auditVersionService.cancelAuditVersion(auditActionRequest);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        // 文件删除
        List<StorageInfo> storageInfos = ConvertUtils.objectToList(result.getData(), StorageInfo.class);
        this.auditVersionService.deleteAuditFiles(storageInfos, 0);

        // 删除发送撤回审核消息给管理员

        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者删除小程序开发版本
     *
     * @param request 请求体
     * @return 删除结果
     * @since 2022-3-22
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.DELETE_VERSION,
            operationName = LogData.OperateType.DELETE, paramSpel = "#request.mappVersionId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.DELETE_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult deleteDevelopVersion(@RequestBody DeleteDevelopVersionRequest request) {
        ZekunResult result = this.developVersionService.deleteDevelopVersion(request);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        List<String> objectKeys = ConvertUtils.objectToList(result.getData(), String.class);
        // 删除obs上的资源
        this.storageService.deleteFilesByKeys(objectKeys, 0);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者下架版本
     *
     * @param offlineVersionRequest OfflineVersionRequest
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.OFFLINE_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#offlineVersionRequest.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.OFFLINE_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult offlineAppVersion(@RequestBody OfflineVersionRequest offlineVersionRequest) {
        String mappId = offlineVersionRequest.getMappId();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, offlineVersionRequest.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        return this.releaseVersionService.offlineAppVersion(offlineVersionRequest);
    }

    /**
     * 开发者回退上一发布版本
     *
     * @param backToPreVersionRequest BackToPreVersionRequest
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.BACK_TO_PRE_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#backToPreVersionRequest.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.BACK_TO_PRE_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult backToPreAppVersion(@RequestBody BackToPreVersionRequest backToPreVersionRequest) {
        String mappId = backToPreVersionRequest.getMappId();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, backToPreVersionRequest.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        return this.releaseVersionService.backToPreAppVersion(backToPreVersionRequest);
    }

    /**
     * 开发者设置体验版本
     *
     * @param request 请求体
     * @return ZekunResult 成功或失败
     * @since 2022-4-6
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.SET_TRIAL_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.SET_TRIAL_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult setTrialVersion(@RequestBody SpecialVersionRequest request) {
        String mappId = request.getMappId();
        List<String> hostAppId = request.getHostAppIds();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, request.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        List<HostAppBean> hostAppBeans = appCenterService.checkHostUnderSite(hostAppId);
        appCenterService.checkHostAppStatus(hostAppBeans);
        appCenterService.checkHostAppType(hostAppId);
        return this.developVersionService.setTrialVersion(request);
    }

    /**
     * 开发者取消体验版本
     *
     * @param request 请求体
     * @return ZekunResult 成功或失败
     * @since 2022-4-6
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.CANCLE_TRIAL_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.CANCLE_TRIAL_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult cancelTrialVersion(@RequestBody AuditActionRequest request) {
        String mappId = request.getMappId();
        versionManagementService.checkMappAndVersionExcludeStatus(mappId, request.getMappVersionId());
        appCenterService.checkMiniAppStatus(mappId);
        return this.developVersionService.cancelTrialVersion(request);
    }

    /**
     * 判断当前用户是否是小程序成员
     *
     * @param request 请求体
     * @return 是或否
     * @since 2022-5-25
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.IS_APP_MEMBER,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.IS_APP_MEMBER)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult isAppMember(@RequestBody QueryAppDetailRequest request) {
        String mappId = request.getMappId();
        appCenterService.checkMappUnderSite(mappId);
        versionManagementService.checkDevOrOwner(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者设置测试版本
     *
     * @param request 请求体
     * @return ZekunResult 成功或失败
     * @since 2023-10-16
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.SET_TEST_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.SET_TEST_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult setTestVersion(@RequestBody SpecialVersionRequest request) {
        String mappId = request.getMappId();
        versionManagementService.checkDevOrOwner(mappId);
        appCenterService.checkMappUnderSite(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        List<HostAppBean> hostAppBeans = appCenterService.checkHostUnderSite(request.getHostAppIds());
        appCenterService.checkHostAppStatus(hostAppBeans);
        return this.developVersionService.setTestVersion(request);
    }

    /**
     * 开发者取消测试版本
     *
     * @param request 请求体
     * @return ZekunResult 成功或失败
     * @since 2023-10-16
     */
    @AuditLog(moduleName = RestConstants.VERSION_MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_VERSION_MANAGEMENT_PATH + RestConstants.CANCEL_TEST_VERSION,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.CANCEL_TEST_VERSION)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult cancelTestVersion(@RequestBody AuditActionRequest request) {
        String mappId = request.getMappId();
        versionManagementService.checkDevOrOwner(mappId);
        appCenterService.checkMappUnderSite(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        return this.developVersionService.cancelTestVersion(request);
    }
}
