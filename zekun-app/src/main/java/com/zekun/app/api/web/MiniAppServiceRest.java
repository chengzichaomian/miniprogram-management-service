/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.web;

import com.zekun.app.bean.MiniAppInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.appcenter.AppListRequest;
import com.zekun.app.bean.appcenter.ChangeSuspendStatusRequest;
import com.zekun.app.bean.appcenter.MappIdInfo;
import com.zekun.app.bean.appcenter.OnlinedAppListRequest;
import com.zekun.app.bean.appcenter.QueryAppDetailRequest;
import com.zekun.app.bean.appcenter.WhiteListInfo;
import com.zekun.app.bean.versionmanagement.AuditActionRequest;
import com.zekun.app.bean.versionmanagement.BackToPreVersionRequest;
import com.zekun.app.bean.versionmanagement.DeleteDevelopVersionRequest;
import com.zekun.app.bean.versionmanagement.OfflineVersionRequest;
import com.zekun.app.bean.versionmanagement.QrCodeRequest;
import com.zekun.app.bean.versionmanagement.ReturnVersionRequest;
import com.zekun.app.bean.versionmanagement.SpecialVersionRequest;
import com.zekun.app.bean.versionmanagement.VersionRequest;
import com.zekun.app.bean.versionmanagement.VersionResponse;
import com.zekun.app.bean.versionmanagement.config.SaveVersionConfigRequest;
import com.zekun.app.bean.versionmanagement.config.QueryVersionConfigRequest;
import com.zekun.app.constants.WebRestConstants;
import com.zekun.app.service.AppCenterService;
import com.zekun.app.service.VersionManagementService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.audit.AuditLog;

import com.alibaba.fastjson.util.IOUtils;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.OutputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 小程序自服务相关接口
 *
 * @since 2022-3-1
 */
@Slf4j
@RestController
@RequestMapping(WebRestConstants.MINIAPP_SERVICE_V1)
public class MiniAppServiceRest {
    private static final String CONTENT_TYPE_IMAGE = "image/jpeg;charset=GB2312";

    private static final int NORMAL_STATUS = 200;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private VersionManagementService versionManagementService;

    /**
     * 查询当前用户下所有小程序列表
     *
     * @param appListRequest 请求体
     * @return 查询当前用户下所有小程序列表
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_APPLIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_APPLIST)
    public ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(@RequestBody AppListRequest appListRequest)
            throws ZekunException {
        return this.appCenterService.queryAppList(appListRequest);
    }

    /**
     * 创建小程序
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.CREATE_MINIAPP,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.CREATE_MINIAPP)
    public ZekunResult createMiniApp(HttpServletRequest request) throws ZekunException {
        return this.appCenterService.createMiniApp(request);
    }

    /**
     * 开发者查询某个小程序的详情
     *
     * @param queryAppDetailRequest 请求体
     * @return 小程序详情
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_MINIAPP,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_MINIAPP)
    public ZekunResult<MiniAppInfo> queryAppDetail(@RequestBody QueryAppDetailRequest queryAppDetailRequest)
            throws ZekunException {
        return this.appCenterService.queryAppDetail(queryAppDetailRequest);
    }

    /**
     * 更新指定小程序
     *
     * @param request 请求体
     * @return 更新处理结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.UPDATE_MINIAPP,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.UPDATE_MINIAPP)
    public ZekunResult updateApp(HttpServletRequest request) throws ZekunException {
        return this.appCenterService.updateApp(request);
    }

    /**
     * 基于宿主列表查询上线或曾上线的小程序列表
     *
     * @param request 请求体
     * @return 查询结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
        objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_ONLINED_MINIAPP,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_ONLINED_MINIAPP)
    public ZekunResult queryOnlinedAppList(@RequestBody OnlinedAppListRequest request) throws ZekunException {
        return this.appCenterService.queryOnlinedAppList(request);
    }

    /**
     * 开发者查询小程序版本信息
     *
     * @param versionRequest 请求体
     * @return 小程序版本信息
     * @throws ZekunException 统一异常
     * @since 2022-3-10
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_VERSION,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_VERSION)
    public ZekunResult<VersionResponse> queryVersions(@RequestBody VersionRequest versionRequest)
            throws ZekunException {
        return this.versionManagementService.queryVersions(versionRequest);
    }

    /**
     * 开发者提交审核
     *
     * @param request 请求
     * @return 提交审核成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-3-29
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.SUBMIT_AUDIT_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.SUBMIT_AUDIT_VERSION)
    public ZekunResult auditVersion(HttpServletRequest request) throws ZekunException {
        return this.versionManagementService.auditVersion(request);
    }

    /**
     * 开发者发布小程序
     *
     * @param auditActionRequest 请求体
     * @return ZekunResult 发布结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.RELEASE_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.RELEASE_VERSION)
    public ZekunResult publishAppVersion(@RequestBody AuditActionRequest auditActionRequest) throws ZekunException {
        return this.versionManagementService.publishAppVersion(auditActionRequest);
    }

    /**
     * 开发者回退未通过版本
     *
     * @param returnVersionRequest 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.ROLLBACK_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.ROLLBACK_VERSION)
    public ZekunResult rollbackAppVersion(@RequestBody ReturnVersionRequest returnVersionRequest)
            throws ZekunException {
        return this.versionManagementService.rollbackAppVersion(returnVersionRequest);
    }

    /**
     * 开发者撤回审核版本
     *
     * @param auditActionRequest 请求体
     * @return ZekunResult
     * @throws ZekunException 异常处理
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.CANCEL_AUDIT_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.CANCEL_AUDIT_VERSION)
    public ZekunResult cancelAuditVersion(@RequestBody AuditActionRequest auditActionRequest) throws ZekunException {
        return this.versionManagementService.cancelAuditVersion(auditActionRequest);
    }

    /**
     * 开发者删除小程序发布版本
     *
     * @param request 请求体
     * @return 删除结果
     * @throws ZekunException 异常
     * @since 2022-3-22
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.DELETE_VERSION,
            operationName = LogData.OperateType.DELETE, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.DELETE_VERSION)
    public ZekunResult deleteDevelopVersion(@RequestBody DeleteDevelopVersionRequest request) throws ZekunException {
        return this.appCenterService.deleteDevelopVersion(request);
    }

    /**
     * 开发者下架版本
     *
     * @param offlineVersionRequest 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-22
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.OFFLINE_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.OFFLINE_VERSION)
    public ZekunResult offlineAppVersion(@RequestBody OfflineVersionRequest offlineVersionRequest)
            throws ZekunException {
        return this.versionManagementService.offlineAppVersion(offlineVersionRequest);
    }

    /**
     * 开发者回滚到上一发布版本
     *
     * @param backToPreVersionRequest BackToPreVersionRequest
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-25
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.ROLLBACK_PRE_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.ROLLBACK_PRE_VERSION)
    public ZekunResult backToPreAppVersion(@RequestBody BackToPreVersionRequest backToPreVersionRequest)
            throws ZekunException {
        return this.versionManagementService.backToPreAppVersion(backToPreVersionRequest);
    }

    /**
     * 开发者删除小程序
     *
     * @param request 请求体
     * @return 删除成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-3-26
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.DELETE_MINIAPP,
            operationName = LogData.OperateType.DELETE, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.DELETE_MINIAPP)
    public ZekunResult deleteApp(@RequestBody QueryAppDetailRequest request) throws ZekunException {
        return this.appCenterService.deleteAppById(request);
    }

    /**
     * 开发者暂停小程序服务
     *
     * @param request 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2022-3-28
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.CHANGE_MINIAPP_STATUS,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.CHANGE_MINIAPP_STATUS)
    public ZekunResult changeSuspendStatus(@RequestBody ChangeSuspendStatusRequest request) throws ZekunException {
        return this.appCenterService.changeSuspendStatus(request);
    }

    /**
     * 开发者设置体验版本
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-4-6
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.SET_TRIAL_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.SET_TRIAL_VERSION)
    public ZekunResult setTrialVersion(@RequestBody SpecialVersionRequest request) throws ZekunException {
        return this.versionManagementService.setTrialVersion(request);
    }

    /**
     * 开发者取消体验版本
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-4-6
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.CANCEL_TRIAL_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.CANCEL_TRIAL_VERSION)
    public ZekunResult cancelTrialVersion(@RequestBody AuditActionRequest request) throws ZekunException {
        return this.versionManagementService.cancelTrialVersion(request);
    }

    /**
     * 开发者查询体验版本二维码
     *
     * @param request 请求体
     * @param response response
     * @return ZekunResult
     * @throws ZekunException 异常处理
     * @since 2022-4-7
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_TRIAL_VERSION_QRCODE,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_TRIAL_VERSION_QRCODE)
    public ZekunResult queryTrialQrCodeImg(@RequestBody QrCodeRequest request, HttpServletResponse response)
            throws ZekunException {
        QueryAppDetailRequest restRequest = new QueryAppDetailRequest();
        restRequest.setMappId(request.getMappId());
        OutputStream output = null; // 得到输出流
        ZekunResult result = new ZekunResult<>(ZekunResultType.SUCCESS, null, null);
        try {
            output = response.getOutputStream();
            response.setContentType(CONTENT_TYPE_IMAGE); // 设定输出的类型
            response.setStatus(NORMAL_STATUS);
            this.versionManagementService.queryTrialQrCodeImg(request, output);
        } catch (IOException e) {
            log.error("System error");
            PrintStackTrace.printCallList(e);
            result.setType(ZekunResultType.FAIL);
        } finally {
            IOUtils.close(output);
        }
        return result;
    }

    /**
     * 上传小程序包
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.UPLOAD_MINIAPP_PACKAGE,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.UPLOAD_MINIAPP_PACKAGE)
    public ZekunResult uploadPkg(HttpServletRequest request) throws ZekunException {
        return this.versionManagementService.uploadPkg(request);
    }

    /**
     * 查询小程序白名单
     *
     * @param whiteListRequest 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_WHITE_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_WHITE_LIST)
    public ZekunResult<String> getAppWhiteList(@RequestBody MappIdInfo whiteListRequest) throws ZekunException {
        return this.appCenterService.getAppWhiteList(whiteListRequest);
    }

    /**
     * 新增小程序白名单
     *
     * @param whiteListRequest 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.INSERT_WHITE_LIST,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.INSERT_WHITE_LIST)
    public ZekunResult<String> insertAppWhiteList(@RequestBody WhiteListInfo whiteListRequest) throws ZekunException {
        return this.appCenterService.insertAppWhiteList(whiteListRequest);
    }

    /**
     * 更新小程序白名单
     *
     * @param whiteListRequest 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.UPDATE_WHITE_LIST,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.UPDATE_WHITE_LIST)
    public ZekunResult<String> updateAppWhiteList(@RequestBody WhiteListInfo whiteListRequest) throws ZekunException {
        return this.appCenterService.updateAppWhiteList(whiteListRequest);
    }

    /**
     * 开发者设置测试版本
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2023-10-16
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.SET_TEST_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.SET_TEST_VERSION)
    public ZekunResult setTestVersion(@RequestBody SpecialVersionRequest request) throws ZekunException {
        return this.versionManagementService.setTestVersion(request);
    }

    /**
     * 开发者取消测试版本
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2023-10-16
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
            objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.CANCEL_TEST_VERSION,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.CANCEL_TEST_VERSION)
    public ZekunResult cancelTestVersion(@RequestBody AuditActionRequest request) throws ZekunException {
        return this.versionManagementService.cancelTestVersion(request);
    }

    /**
     * 保存版本启动参数
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
        objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.SAVE_VERSION_CONFIG,
        operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.SAVE_VERSION_CONFIG)
    public ZekunResult saveVersionConfig(@RequestBody SaveVersionConfigRequest request) throws ZekunException {
        return this.versionManagementService.saveVersionConfig(request);
    }

    /**
     * 获取版本启动参数
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.MINIAPP_SERVICE_MODULE,
        objectType = WebRestConstants.MINIAPP_SERVICE_V1 + WebRestConstants.QUERY_VERSION_CONFIG,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_VERSION_CONFIG)
    public ZekunResult queryVersionConfig(@RequestBody QueryVersionConfigRequest request) throws ZekunException {
        return this.versionManagementService.queryVersionConfig(request);
    }
}
