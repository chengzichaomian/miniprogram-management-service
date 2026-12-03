/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.open.miniapp;

import java.util.List;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.hostapp.UpdateHostAppRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.mapper.AppCenterMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.AuditManagementService;
import com.zekun.server.service.VersionUploadService;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 小程序管理开放管理
 *
 * @author Zekun
 * @since 2022-03-11
 */
@RestController
@RequestMapping(value = RestConstants.OPEN_MINIAPP_PATH, produces = "application/json")
@Slf4j
public class MiniAppManage {
    @Autowired
    private VersionUploadService versionUploadService;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private AuditManagementService auditManagementService;

    @Autowired
    private AppCenterMapper appCenterMapper;

    /**
     * 上传开发版本,增加多包场景
     *
     * @param request HttpServletRequest
     * @param resp HttpServletResponse
     * @return ZekunResult 上传结果
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.UPLOAD_PACKAGE,
            operationName = LogData.OperateType.ADD, paramSpel = "#request.getParameter(\"mappId\")",
            resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.UPLOAD_PACKAGE, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult uploadVersion(HttpServletRequest request, HttpServletResponse resp) {
        String mappId = request.getParameter("mappId");
        appCenterService.checkMappUnderSite(mappId);
        appCenterService.checkMiniAppStatus(mappId);
        return this.versionUploadService.uploadVersion(request, resp);
    }

    /**
     * 创建app
     *
     * @param request HttpServletRequest
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.CREATE,
            operationName = LogData.OperateType.ADD,
            resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.CREATE, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult createMiniApp(HttpServletRequest request) {
        return appCenterService.createMiniApp(request);
    }

    /**
     * 更新指定小程序
     *
     * @param request 请求体
     * @return 更新处理结果
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.UPDATE,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.getParameter(\"mappId\")",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE)
    @ApiPermission(RoleType.ALL)
    public ZekunResult updateApp(HttpServletRequest request) {
        return this.appCenterService.updateApp(request);
    }

    /**
     * 更新小程序关联的宿主应用
     *
     * @param request 请求体
     * @return 更新处理结果
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.UPDATE_HOST_APP,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE_HOST_APP)
    @ApiPermission(RoleType.ALL)
    public ZekunResult updateHostAppofMiniApp(@RequestBody UpdateHostAppRequest request) {
        return this.appCenterService.updateHostAppofMiniApp(request);
    }

    /**
     * 查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.QUERY_MINIAPP_INFO,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_MINIAPP_INFO)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<MiniAppInfo> queryAppBaseInfo(@RequestBody QueryAppDetailRequest request) {
        return this.appCenterService.queryAppDetail(request);
    }

    /**
     * 查询当前租户下所有宿主应用中审核通过数量
     *
     * @return 数量
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.QUERY_APPROVED_COUNT,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.QUERY_APPROVED_COUNT)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<Integer> queryApprovedCount() {
        int approvedCount = this.auditManagementService.queryApprovedMappIds().size();
        return ZekunResultBuilder.successWithData(approvedCount, ZekunResultType.SUCCESS);
    }

    /**
     * 查询自研小程序列表
     *
     * @return 自研小程序列表
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.QUERY_SELFDEV_APPLIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.QUERY_SELFDEV_APPLIST)
    @ApiPermission({RoleType.ADMIN, RoleType.DEVELOPER})
    public ZekunResult<List<MiniAppInfo>> querySelfDevAppList() {
        boolean isSelf = true;
        List<MiniAppInfo> selfDevAppList = this.appCenterService.querySelfOrThirdAppList(isSelf);
        return ZekunResultBuilder.successWithData(selfDevAppList, ZekunResultType.SUCCESS);
    }

    /**
     * 查询第三方小程序列表
     *
     * @return 第三方小程序列表
     */
    @AuditLog(moduleName = RestConstants.MINIAPP_MODULE,
            objectType = RestConstants.OPEN_MINIAPP_PATH + RestConstants.QUERY_THIRD_PARTY_APPLIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @GetMapping(value = RestConstants.QUERY_THIRD_PARTY_APPLIST)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult<List<MiniAppInfo>> queryThirdPartyAppList() {
        String siteId = ZekunContext.getSiteId();
        String siteTenantId = appCenterMapper.querySiteInfoBySiteId(siteId).getTenantId();
        if (!siteTenantId.equals(ZekunContext.getTenantId())) {
            log.error("queryThirdPartyAppList auth failed.");
            // 当前用户无查询第三方小程序权限，鉴权失败
            return ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED");
        }
        boolean isSelf = false;
        List<MiniAppInfo> thirdPartyAppList = this.appCenterService.querySelfOrThirdAppList(isSelf);
        return ZekunResultBuilder.successWithData(thirdPartyAppList, ZekunResultType.SUCCESS);
    }
}
