/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.web;

import javax.servlet.http.HttpServletRequest;

import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.hostapp.HostAppInfo;
import com.zekun.app.bean.hostapp.QueryHostAppRequest;
import com.zekun.app.constants.WebRestConstants;
import com.zekun.app.service.HostAppManageService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.log.data.LogData;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.audit.AuditLog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序运营管理相关接口
 *
 * @since 2022-3-1
 */
@RestController
@RequestMapping(WebRestConstants.HOSTAPP_MANAGEMENT_V1)
public class HostAppManagerRest {
    @Autowired
    private HostAppManageService hostAppManageService;

    /**
     * 创建宿主应用
     *
     * @param request 请求体
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.HOSTAPP_MANAGE_MODULE,
            objectType = WebRestConstants.HOSTAPP_MANAGEMENT_V1 + WebRestConstants.REGISTER_HOSTAPP,
            operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.REGISTER_HOSTAPP)
    public ZekunResult registerHostApp(HttpServletRequest request) throws ZekunException {
        return this.hostAppManageService.registerHostApp(request);
    }

    /**
     * 更新指定宿主应用
     *
     * @param request 请求体
     * @return 更新处理结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.HOSTAPP_MANAGE_MODULE,
            objectType = WebRestConstants.HOSTAPP_MANAGEMENT_V1 + WebRestConstants.UPDATE_HOSTAPP,
            operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.UPDATE_HOSTAPP)
    public ZekunResult updateHostApp(HttpServletRequest request) throws ZekunException {
        return this.hostAppManageService.updateHostApp(request);
    }

    /**
     * 按名称查询本租间下宿主应用的基本信息
     *
     * @param request 请求体
     * @return 更新处理结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.HOSTAPP_MANAGE_MODULE,
            objectType = WebRestConstants.HOSTAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_HOSTAPP,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_HOSTAPP)
    public ZekunResult<MiniAppResponse<HostAppInfo>> queryHostAppByName(@RequestBody QueryHostAppRequest request)
            throws ZekunException {
        return this.hostAppManageService.getHostAppByName(request);
    }

    /**
     * 查询所有宿主应用列表
     *
     * @param request 请求体
     * @return 更新处理结果
     * @throws ZekunException 异常
     */
    @AuditLog(moduleName = WebRestConstants.HOSTAPP_MANAGE_MODULE,
            objectType = WebRestConstants.HOSTAPP_MANAGEMENT_V1 + WebRestConstants.QUERY_ALL_HOSTAPP,
            operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = WebRestConstants.QUERY_ALL_HOSTAPP)
    public ZekunResult<MiniAppResponse<HostAppInfo>> queryHostList(@RequestBody QueryHostAppRequest request)
            throws ZekunException {
        return this.hostAppManageService.getHostAppList(request);
    }
}
