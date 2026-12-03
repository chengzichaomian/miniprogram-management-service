/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.impl;

import javax.servlet.http.HttpServletRequest;

import com.zekun.app.bean.MiniAppResponse;
import com.zekun.app.bean.hostapp.HostAppInfo;
import com.zekun.app.bean.hostapp.QueryHostAppRequest;

import com.zekun.app.service.HostAppManageService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunException;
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

import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_ALL_HOSTAPP_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_QUERY_HOSTAPP_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_REGISTER_HOSTAPP_PATH;
import static com.zekun.app.constants.RestConstants.MANAGER_UPDATE_HOSTAPP_PATH;

/**
 * 宿主应用管理相关业务实现
 *
 * @since 2023-06-09
 */

@Service
public class HostAppManageServiceImpl implements HostAppManageService {
    @Value("${zekun.service.zekunServiceName}")
    private String zekunServiceName;

    @Autowired
    private ZekunRestService zekunRestService;

    private static class ZekunResultHostAppInfoReference
            extends ParameterizedTypeReference<ZekunResult<MiniAppResponse<HostAppInfo>>> {
    }

    private static class ZekunResultAuditReference extends ParameterizedTypeReference<ZekunResult> {
    }

    @Override
    public ZekunResult registerHostApp(HttpServletRequest request) throws ZekunException {
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.INVALID.ACCESS");
        }
        if (srcReq.getMultipartFiles() == null || srcReq.getMultipartFiles().length == 0) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.HOST_APP.LOGO.EMPTY");
        }
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        UploadedFile file = srcReq.getMultipartFiles()[0];
        ByteArrayResource contentsAsResource = new FileByteArrayResource(file);
        formData.add("file", contentsAsResource);
        formData.add("hostAppName", srcReq.getParameter("hostAppName"));
        formData.add("enterpriseName", srcReq.getParameter("enterpriseName"));
        formData.add("hostAppType", srcReq.getParameter("hostAppType"));
        formData.add("hostAppDesc", srcReq.getParameter("hostAppDesc"));
        formData.add("iosBundleId", srcReq.getParameter("iosBundleId"));
        formData.add("androidBundleId", srcReq.getParameter("androidBundleId"));
        return zekunRestService.doPost(zekunServiceName, MANAGER_REGISTER_HOSTAPP_PATH, formData,
                new ZekunResultAuditReference(), MediaType.MULTIPART_FORM_DATA);
    }

    @Override
    public ZekunResult updateHostApp(HttpServletRequest request) throws ZekunException {
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.INVALID.ACCESS");
        }
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        if (srcReq.getMultipartFiles() != null && srcReq.getMultipartFiles().length > 0) {
            UploadedFile file = srcReq.getMultipartFiles()[0];
            ByteArrayResource contentsAsResource = new FileByteArrayResource(file);
            formData.add("file", contentsAsResource);
        }
        formData.add("hostAppId", srcReq.getParameter("hostAppId"));
        formData.add("hostAppName", srcReq.getParameter("hostAppName"));
        formData.add("enterpriseName", srcReq.getParameter("enterpriseName"));
        formData.add("hostAppType", srcReq.getParameter("hostAppType"));
        formData.add("hostAppDesc", srcReq.getParameter("hostAppDesc"));
        formData.add("iosBundleId", srcReq.getParameter("iosBundleId"));
        formData.add("androidBundleId", srcReq.getParameter("androidBundleId"));
        return zekunRestService.doPost(zekunServiceName, MANAGER_UPDATE_HOSTAPP_PATH, formData,
                new ZekunResultAuditReference(), MediaType.MULTIPART_FORM_DATA);
    }

    @Override
    public ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppByName(QueryHostAppRequest request)
            throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_HOSTAPP_PATH, request,
                new ZekunResultHostAppInfoReference());
    }

    @Override
    public ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppList(QueryHostAppRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, MANAGER_QUERY_ALL_HOSTAPP_PATH, request,
                new ZekunResultHostAppInfoReference());
    }
}
