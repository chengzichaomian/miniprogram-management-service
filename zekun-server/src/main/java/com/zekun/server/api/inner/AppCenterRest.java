/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.inner;

import static com.zekun.common.utils.ConvertUtils.objectToList;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.AppListRequest;
import com.zekun.server.bean.appcenter.AppWhiteListInfo;
import com.zekun.server.bean.appcenter.ChangeSuspendStatusRequest;
import com.zekun.server.bean.appcenter.OnlinedAppListRequest;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.AppCenterService;
import com.zekun.common.audit.AuditLog;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

/**
 * 应用中心rest接口
 *
 * @since 2022-3-1
 */
@RestController
@RequestMapping(RestConstants.INNER_APP_CENTER_PATH)
@Slf4j
public class AppCenterRest {
    @Autowired
    private AppCenterService appCenterService;

    /**
     * 开发者查询所有小程序信息
     *
     * @param appListRequest AppListRequest
     * @return 小程序列表
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.QUERY_APPLIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_APPLIST)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(@RequestBody AppListRequest appListRequest) {
        MiniAppResponse<MiniAppInfo> data = this.appCenterService.queryAppList(appListRequest);
        ZekunResult<MiniAppResponse<MiniAppInfo>> result = new ZekunResult<>();
        result.setType(ZekunResultType.SUCCESS);
        result.setData(data);
        return result;
    }

    /**
     * rest接口，创建app
     *
     * @param request HttpServletRequest
     * @return ZekunResult
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.CREATE,
            operationName = LogData.OperateType.ADD,
            resultChecker = ResultChecker.class)
    @PostMapping(RestConstants.CREATE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult createMiniApp(HttpServletRequest request) {
        return appCenterService.createMiniApp(request);
    }

    /**
     * 开发者查询某个小程序的详情
     *
     * @param queryAppDetailRequest 请求体
     * @return 小程序详情
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.QUERY,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<MiniAppInfo> queryAppDetail(@RequestBody QueryAppDetailRequest queryAppDetailRequest) {
        return this.appCenterService.queryAppDetail(queryAppDetailRequest);
    }

    /**
     * 更新指定小程序
     *
     * @param request HttpServletRequest
     * @return 更新处理结果
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.UPDATE,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.getParameter(\"mappId\")",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult updateApp(HttpServletRequest request) {
        return this.appCenterService.updateApp(request);
    }

    /**
     * 开发者删除小程序
     *
     * @param request 请求体
     * @return 删除成功或失败
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.DELETE,
            operationName = LogData.OperateType.DELETE, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.DELETE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult deleteApp(@RequestBody QueryAppDetailRequest request) {
        ZekunResult result = this.appCenterService.deleteApp(request);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        // 删除存储资源
        this.appCenterService.deleteStorageFiles(objectToList(result.getData(), String.class));
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 开发者暂停/恢复小程序服务
     *
     * @param request 请求体
     * @return 处理结果
     * @since 2022-3-28
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.CHANGE_APP_STATUS,
            operationName = LogData.OperateType.MODIFY, paramSpel = "#request.mappId",
            resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.CHANGE_APP_STATUS)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult changeSuspendStatus(@RequestBody ChangeSuspendStatusRequest request) {
        return this.appCenterService.changeSuspendStatus(request);
    }

    /**
     * 获取白名单列表
     *
     * @param request 请求
     * @return 白名单列表
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.QUERY_WHITE_LIST,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_WHITE_LIST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<String> queryWhiteList(@RequestBody QueryAppDetailRequest request) {
        String mappId = request.getMappId();
        appCenterService.checkMappUnderSite(mappId);
        String appWhiteList = this.appCenterService.queryAppWhiteList(mappId);
        if (appWhiteList == null) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NO.WHITELIST"));
        }
        return ZekunResultBuilder.successWithData(appWhiteList, ZekunResultType.SUCCESS);
    }

    /**
     * 新增白名单列表
     *
     * @param request 请求
     * @return 白名单列表
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.INSERT_WHITE_LIST,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.INSERT_WHITE_LIST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<String> insertWhiteList(@RequestBody AppWhiteListInfo request) {
        request.checkWhiteList();
        this.appCenterService.insertAppWhiteList(request.getMappId(), request.getWhiteList());
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 更新白名单列表
     *
     * @param request 请求
     * @return 白名单列表
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
            objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.UPDATE_WHITE_LIST,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE_WHITE_LIST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<String> updateWhiteList(@RequestBody AppWhiteListInfo request) {
        request.checkWhiteList();
        this.appCenterService.updateAppWhiteList(request.getMappId(), request.getWhiteList());
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 管理者基于宿主列表查询上线或曾上线的小程序列表
     *
     * @param request onlinedAppListRequest
     * @return 小程序列表
     */
    @AuditLog(moduleName = RestConstants.MANAGEMENT_MODULE,
        objectType = RestConstants.INNER_APP_CENTER_PATH + RestConstants.QUERY_ONLINED_APPS,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY_ONLINED_APPS)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult<List<MiniAppInfo>> queryOnlinedAppList(@RequestBody
        OnlinedAppListRequest request) {
        List<MiniAppInfo> data = this.appCenterService.queryOnlinedAppList(request);
        ZekunResult<List<MiniAppInfo>> result = new ZekunResult<>();
        result.setType(ZekunResultType.SUCCESS);
        result.setData(data);
        return result;
    }
}

