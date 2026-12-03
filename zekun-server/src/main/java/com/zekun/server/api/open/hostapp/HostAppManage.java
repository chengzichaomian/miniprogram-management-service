/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.open.hostapp;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.hostapp.AssociateHostAppRequest;
import com.zekun.server.bean.hostapp.DeleteHostAppRequest;
import com.zekun.server.bean.hostapp.HostAppInfo;
import com.zekun.server.bean.hostapp.QueryHostAppRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.HostAppManagementService;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;

/**
 * 宿主应用开放管理
 *
 * @since 2023-06-16
 */
@RestController
@RequestMapping(value = RestConstants.OPEN_HOST_APP_PATH, produces = "application/json")
@Slf4j
public class HostAppManage {
    @Autowired
    private HostAppManagementService hostAppManagementService;

    /**
     * 查询所有宿主应用列表
     *
     * @param request 请求体
     * @return 宿主应用信息
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.QUERY_ALL_HOSTS,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_ALL_HOSTS, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult<MiniAppResponse<HostAppInfo>> queryAllHosts(@RequestBody QueryHostAppRequest request) {
        ZekunResult<MiniAppResponse<HostAppInfo>> result = this.hostAppManagementService.getHostAppList(request);
        List<HostAppInfo> hostAppInfoList = result.getData().getEntries();
        hostAppInfoList.forEach(a -> a.setBundles(null));  // 不暴露bundle信息
        return result;
    }

    /**
     * 租户关联绑定宿主应用
     *
     * @param request 请求体
     * @return 租户关联绑定宿主应用成功或失败
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.ASSOCIATE_HOSTS,
            operationName = LogData.OperateType.ADD, paramSpel = "#request.hostAppIds",
            resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.ASSOCIATE_HOSTS, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult associateHosts(@RequestBody AssociateHostAppRequest request) {
        return this.hostAppManagementService.associateHosts(request);
    }

    /**
     * 租户解除与宿主应用的关联关系
     *
     * @param request 请求体
     * @return 租户解除与宿主应用成功或失败
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.DISSOCIATE_HOSTS,
            operationName = LogData.OperateType.DELETE, paramSpel = "#request.hostAppIds",
            resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.DISSOCIATE_HOSTS, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult dissociateHosts(@RequestBody AssociateHostAppRequest request) {
        return this.hostAppManagementService.dissociateHosts(request);
    }

    /**
     * 获取当前租户关联绑定的宿主应用
     *
     * @param request 请求体
     * @return 获取当前租户关联绑定的宿主应用
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.QUERY_ASSOCIATED_HOSTS,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.QUERY_ASSOCIATED_HOSTS, method = RequestMethod.POST)
    @ApiPermission(RoleType.ALL)
    public ZekunResult queryAssociatedHosts(@RequestBody QueryHostAppRequest request) {
        return this.hostAppManagementService.queryAssociatedHosts(request);
    }

    /**
     * 创建宿主应用
     *
     * @param request 创建宿主应用请求
     * @return 创建处理结果
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.REGISTER_HOSTAPP,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.REGISTER_HOSTAPP, method = RequestMethod.POST)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult registerHostApp(HttpServletRequest request) {
        return this.hostAppManagementService.createHostApp(request);
    }

    /**
     * 更新宿主应用
     *
     * @param request 请求体
     * @return 更新处理结果
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
            objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.UPDATE_HOSTAPP,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.UPDATE_HOSTAPP, method = RequestMethod.POST)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult updateHostApp(HttpServletRequest request) {
        return this.hostAppManagementService.updateHostApp(request);
    }

    /**
     * 删除宿主应用
     *
     * @param request 请求体
     * @return 删除处理结果
     */
    @AuditLog(moduleName = RestConstants.HOSTAPP_MODULE,
        objectType = RestConstants.OPEN_HOST_APP_PATH + RestConstants.DELETE_HOSTAPP,
        operationName = LogData.OperateType.DELETE, resultChecker = ResultChecker.class)
    @RequestMapping(value = RestConstants.DELETE_HOSTAPP, method = RequestMethod.POST)
    @ApiPermission(RoleType.ADMIN)
    public ZekunResult deleteHostApp(@RequestBody DeleteHostAppRequest request) {
        hostAppManagementService.deleteHostAppById(request);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }
}
