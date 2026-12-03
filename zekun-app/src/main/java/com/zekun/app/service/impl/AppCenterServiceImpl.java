/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.impl;

import static com.zekun.app.constants.RestConstants.DEVELOPER_CREATE_MINIAPP_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_DELETE_APP;
import static com.zekun.app.constants.RestConstants.DEVELOPER_DELETE_DEVELOP_VERSION_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_QUERY_APP_DETAIL_URL;
import static com.zekun.app.constants.RestConstants.DEVELOPER_QUERY_APP_LIST_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_SUSPEND_APP_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_UPDATE_APP_URL;
import static com.zekun.app.constants.RestConstants.QUERY_ONLINED_APP_LIST_PATH;
import static com.zekun.app.constants.RestConstants.QUERY_WHITE_LIST_PATH;
import static com.zekun.app.constants.RestConstants.INSERT_WHITE_LIST_PATH;
import static com.zekun.app.constants.RestConstants.UPDATE_WHITE_LIST_PATH;

import com.zekun.app.bean.MiniAppInfoWithOnlineVersion;
import com.zekun.app.bean.appcenter.*;
import com.zekun.app.bean.MiniAppInfo;
import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.versionmanagement.DeleteDevelopVersionRequest;
import com.zekun.app.service.AppCenterService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunException;

import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.rest.service.ZekunRestService;
import com.zekun.common.utils.FileByteArrayResource;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

/**
 * 应用中心相关业务
 *
 * @since 2022-3-4
 */
@Service
@ProcessLog
public class AppCenterServiceImpl implements AppCenterService {
    @Value("${zekun.service.zekunServiceName}")
    private String zekunServiceName;

    @Autowired
    private ZekunRestService zekunRestService;

    private static class ZekunResultTypeReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<MiniAppInfo>>> {
    }

    private static class ZekunResultReference extends ParameterizedTypeReference<ZekunResult> {
    }

    private static class ZekunQueryResultReference extends ParameterizedTypeReference<ZekunResult<MiniAppInfo>> {
    }

    private static class ZekunQueryWhiteListReference
            extends ParameterizedTypeReference<ZekunResult<String>> {
    }

    private static class ZekunQueryOnlinedAppsReference
        extends ParameterizedTypeReference<ZekunResult<List<MiniAppInfoWithOnlineVersion>>> {
    }

    /**
     * 获取某一个账号下的所有应用信息和分页信息
     *
     * @param appListRequest 请求参数
     * @return 获取某一个账号下的所有应用信息和分页信息
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult<MiniAppResponse<MiniAppInfo>> queryAppList(AppListRequest appListRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_QUERY_APP_LIST_PATH, appListRequest,
                new ZekunResultTypeReference());
    }

    /**
     * 创建APP
     *
     * @param request 创建小程序请求
     * @return ZekunResult
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult createMiniApp(HttpServletRequest request) throws ZekunException {
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.INVALID.ACCESS");
        }
        if (srcReq.getMultipartFiles() == null || srcReq.getMultipartFiles().length == 0) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.FILE.EMPTY");
        }

        String mappName = srcReq.getParameter("mappName");
        String mappDesc = srcReq.getParameter("mappDesc");
        String endPoint = srcReq.getParameter("endPoint") == null ? "0" : srcReq.getParameter("endPoint");
        String hostAppId = srcReq.getParameter("hostAppId");

        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        UploadedFile file = srcReq.getMultipartFiles()[0];
        ByteArrayResource contentsAsResource = new FileByteArrayResource(file);
        formData.add("file", contentsAsResource);
        formData.add("mappName", mappName);
        formData.add("mappDesc", mappDesc);
        formData.add("endPoint", endPoint);
        formData.add("hostAppId", hostAppId);

        return zekunRestService.doPost(zekunServiceName, DEVELOPER_CREATE_MINIAPP_PATH, formData,
                new ZekunResultReference(), MediaType.MULTIPART_FORM_DATA);
    }

    /**
     * 查询某个小程序的详情
     *
     * @param queryAppDetailRequest 请求体
     * @return 小程序详情
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult queryAppDetail(QueryAppDetailRequest queryAppDetailRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_QUERY_APP_DETAIL_URL, queryAppDetailRequest,
                new ZekunQueryResultReference());
    }

    /**
     * 更新小程序应用信息
     *
     * @param request 更新app请求体
     * @return 更新处理结果
     * @throws ZekunException 异常
     */
    @Override
    public ZekunResult updateApp(HttpServletRequest request) throws ZekunException {
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.INVALID.ACCESS");
        }
        String mappId = srcReq.getParameter("mappId");
        String mappName = srcReq.getParameter("mappName");
        String mappDesc = srcReq.getParameter("mappDesc");
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        if (srcReq.getMultipartFiles() != null && srcReq.getMultipartFiles().length > 0) {
            UploadedFile file = srcReq.getMultipartFiles()[0];
            ByteArrayResource contentsAsResource = new FileByteArrayResource(file);
            formData.add("file", contentsAsResource);
        }
        formData.add("mappId", mappId);
        formData.add("mappName", mappName);
        formData.add("mappDesc", mappDesc);

        return zekunRestService.doPost(zekunServiceName, DEVELOPER_UPDATE_APP_URL, formData, new ZekunResultReference(),
                MediaType.MULTIPART_FORM_DATA);
    }

    @Override
    public ZekunResult queryOnlinedAppList(OnlinedAppListRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, QUERY_ONLINED_APP_LIST_PATH, request,
            new ZekunQueryOnlinedAppsReference());
    }

    /**
     * 开发者删除小程序发布版本
     *
     * @param request 请求体
     * @return 删除结果
     * @throws ZekunException 异常
     * @since 2022-3-22
     */
    @Override
    public ZekunResult deleteDevelopVersion(DeleteDevelopVersionRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_DELETE_DEVELOP_VERSION_PATH, request,
                new ZekunResultReference());
    }

    /**
     * 开发者删除小程序
     *
     * @param request 请求体
     * @return 删除成功或失败
     * @throws ZekunException 异常处理
     * @since 2022-3-26
     */
    @Override
    public ZekunResult deleteAppById(QueryAppDetailRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_DELETE_APP, request, new ZekunResultReference());
    }

    /**
     * 开发者暂停小程序服务
     *
     * @param request 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2022-3-28
     */
    @Override
    public ZekunResult changeSuspendStatus(ChangeSuspendStatusRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_SUSPEND_APP_PATH, request,
                new ZekunResultReference());
    }

    /**
     * 查询某小程序白名单列表
     *
     * @param whiteListRequest 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2023-1-5
     */
    @Override
    public ZekunResult<String> getAppWhiteList(MappIdInfo whiteListRequest)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, QUERY_WHITE_LIST_PATH, whiteListRequest,
                new AppCenterServiceImpl.ZekunQueryWhiteListReference());
    }

    /**
     * 新增某小程序白名单列表
     *
     * @param whiteListRequest 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2023-1-5
     */
    @Override
    public ZekunResult<String> insertAppWhiteList(WhiteListInfo whiteListRequest)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, INSERT_WHITE_LIST_PATH, whiteListRequest,
                new AppCenterServiceImpl.ZekunQueryWhiteListReference());
    }

    /**
     * 更新某小程序白名单列表
     *
     * @param whiteListRequest 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2023-1-5
     */
    @Override
    public ZekunResult<String> updateAppWhiteList(WhiteListInfo whiteListRequest)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, UPDATE_WHITE_LIST_PATH, whiteListRequest,
                new AppCenterServiceImpl.ZekunQueryWhiteListReference());
    }
}
