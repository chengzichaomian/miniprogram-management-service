/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import com.zekun.app.bean.versionmanagement.SpecialVersionRequest;
import com.zekun.app.bean.versionmanagement.config.SaveVersionConfigRequest;
import com.zekun.app.bean.versionmanagement.config.QueryVersionConfigRequest;
import com.zekun.app.bean.versionmanagement.config.VersionConfigResponse;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.redis.RedisCacheEnum;
import com.zekun.common.redis.RedisCacheManager;
import com.zekun.common.rest.service.ZekunRestService;
import com.zekun.common.utils.FileByteArrayResource;
import com.zekun.common.utils.PrintStackTrace;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.zekun.app.bean.appcenter.QueryAppDetailRequest;
import com.zekun.app.bean.versionmanagement.BackToPreVersionRequest;
import com.zekun.app.bean.versionmanagement.OfflineVersionRequest;
import com.zekun.app.bean.versionmanagement.AuditActionRequest;
import com.zekun.app.bean.versionmanagement.QrCodeRequest;
import com.zekun.app.bean.versionmanagement.ReturnVersionRequest;
import com.zekun.app.bean.versionmanagement.VersionRequest;
import com.zekun.app.bean.versionmanagement.VersionResponse;
import com.zekun.common.utils.qrcode.QrCodeUtil;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.utils.crypto.tool.CryptoTool;
import com.zekun.common.utils.json.JsonUtil;
import com.zekun.app.service.VersionManagementService;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;

import static com.zekun.app.constants.RestConstants.DEVELOPER_AUDIT_VERSION_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_CANCEL_AUDIT_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_CANCEL_TEST_VERSION_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_CANCEL_TRIAL_VERSION_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_OFFLINE_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_PUBLISH_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_QUERY_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_RETURN_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_ROLLBACK_VERSIONS_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_SET_TEST_VERSION_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_SET_TRIAL_VERSION_PATH;
import static com.zekun.app.constants.RestConstants.DEVELOPER_UPLOAD_PKG;
import static com.zekun.app.constants.RestConstants.QUERY_VERSION_CONFIG_PATH;
import static com.zekun.app.constants.RestConstants.IS_APP_MEMBER;
import static com.zekun.app.constants.RestConstants.SAVE_VERSION_CONFIG_PATH;

/**
 * 版本管理相关实现
 *
 * @since 2022-3-14
 */
@Service
@Slf4j
public class VersionManagementServiceImpl implements VersionManagementService {
    private static final String QR_CONTENT_METHOD = "method";

    private static final String QR_CONTENT_METHOD_VALUE = "get_experience";

    private static final String QR_CONTENT_APP_ID = "app_id";

    private static final String QR_CONTENT_VERSION = "version";

    private static final String QR_CONTENT_SIGN = "sign";

    private static final String QR_CONTENT_DATA = "data";

    // 二维码尺寸
    private static final int QR_CODE_SIZE = 186;

    private static final int BLACK = 0xFF000000;

    @Value("${zekun.service.zekunServiceName}")
    private String zekunServiceName;

    @Value("${zekun.trialExpires:600}")
    private long trialExpires;

    @Autowired
    private ZekunRestService zekunRestService;

    @Autowired
    private RedisCacheManager redisCacheManager;

    private static class ZekunVersionResultReference extends ParameterizedTypeReference<ZekunResult<VersionResponse>> {
    }

    private static class ZekunVersionConfigResultReference
            extends ParameterizedTypeReference<ZekunResult<VersionConfigResponse>> {
    }

    private static class ZekunResultReference extends ParameterizedTypeReference<ZekunResult> {
    }

    private static class ZekunMemberReference extends ParameterizedTypeReference<ZekunResult> {
    }

    /**
     * 开发者查询小程序版本信息
     *
     * @param versionRequest 请求参数
     * @return 小程序版本信息
     * @throws ZekunException 异常
     * @since 2022-3-10
     */
    @Override
    public ZekunResult<VersionResponse> queryVersions(VersionRequest versionRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_QUERY_VERSIONS_PATH, versionRequest,
                new ZekunVersionResultReference());
    }

    /**
     * 开发者提交审核版本
     *
     * @param request 待审核版本信息
     * @return 审核结果
     * @throws ZekunException 统一异常
     * @since 2022-3-14
     */
    @Override
    public ZekunResult auditVersion(HttpServletRequest request) throws ZekunException {
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.INVALID.ACCESS");
        }
        String mappVersionId = srcReq.getParameter("mappVersionId");
        String mappId = srcReq.getParameter("mappId");
        String approveVersionDesc = srcReq.getParameter("approveVersionDesc");
        String changeLog = srcReq.getParameter("changeLog");
        String autoReleaseFlag = srcReq.getParameter("autoReleaseFlag");

        UploadedFile[] files = srcReq.getMultipartFiles();
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        for (UploadedFile commonsMultipartFile : files) {
            formData.add("file", new FileByteArrayResource(commonsMultipartFile));
        }
        formData.add("mappVersionId", mappVersionId);
        formData.add("mappId", mappId);
        formData.add("approveVersionDesc", approveVersionDesc);
        formData.add("changeLog", changeLog);
        formData.add("autoRelease", autoReleaseFlag);

        return zekunRestService.doPost(zekunServiceName, DEVELOPER_AUDIT_VERSION_PATH, formData,
                new ZekunResultReference(), MediaType.MULTIPART_FORM_DATA);
    }

    /**
     * 开发者发布小程序版本
     *
     * @param auditActionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-16
     */
    @Override
    public ZekunResult publishAppVersion(AuditActionRequest auditActionRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_PUBLISH_VERSIONS_PATH, auditActionRequest,
                new ZekunResultReference());
    }

    /**
     * 开发者回退审核未通过版本
     *
     * @param returnVersionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-22
     */
    @Override
    public ZekunResult rollbackAppVersion(ReturnVersionRequest returnVersionRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_RETURN_VERSIONS_PATH, returnVersionRequest,
                new ZekunResultReference());
    }

    /**
     * 开发者撤回审核
     *
     * @param auditActionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常处理
     * @since 2022-3-30
     */
    @Override
    public ZekunResult cancelAuditVersion(AuditActionRequest auditActionRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_CANCEL_AUDIT_VERSIONS_PATH, auditActionRequest,
                new ZekunResultReference());
    }

    /**
     * 开发者下架版本
     *
     * @param offlineVersionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    @Override
    public ZekunResult offlineAppVersion(OfflineVersionRequest offlineVersionRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_OFFLINE_VERSIONS_PATH, offlineVersionRequest,
                new ZekunResultReference());
    }

    /**
     * 开发者回退上一发布版本
     *
     * @param backToPreVersionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-25
     */
    @Override
    public ZekunResult backToPreAppVersion(BackToPreVersionRequest backToPreVersionRequest) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_ROLLBACK_VERSIONS_PATH, backToPreVersionRequest,
                new ZekunResultReference());
    }

    /**
     * 开发者设置体验版本
     *
     * @param request 请求体
     * @return 设置成功或失败
     * @throws ZekunException 异常
     * @since 2022-4-6
     */
    @Override
    public ZekunResult setTrialVersion(SpecialVersionRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_SET_TRIAL_VERSION_PATH, request,
                new ZekunResultReference());
    }

    /**
     * 开发者取消体验版本
     *
     * @param request 请求体
     * @return 取消成功或失败
     * @throws ZekunException 异常
     * @since 2022-4-6
     */
    @Override
    public ZekunResult cancelTrialVersion(AuditActionRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_CANCEL_TRIAL_VERSION_PATH, request,
                new ZekunResultReference());
    }

    /**
     * 开发者查询体验版本二维码
     *
     * @param request 请求体
     * @param output 输出流
     * @throws ZekunException 异常
     * @since 2022-4-7
     */
    @Override
    public void queryTrialQrCodeImg(QrCodeRequest request, OutputStream output) throws ZekunException {
        Map<String, Object> qrMap = new HashMap<>();
        qrMap.put(QR_CONTENT_METHOD, QR_CONTENT_METHOD_VALUE);
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put(QR_CONTENT_APP_ID, request.getMappId());
        dataMap.put(QR_CONTENT_VERSION, request.getVersion());

        String timeStamp = String.valueOf(System.currentTimeMillis());
        String info = String.join(ZekunConst.COMMA, request.getMappId(), request.getVersion(), timeStamp);
        String sign = CryptoTool.encryptWithoutPrefix(info);
        dataMap.put(QR_CONTENT_SIGN, sign);

        qrMap.put(QR_CONTENT_DATA, dataMap);
        String content;
        try {
            content = JsonUtil.obj2json(qrMap);
            QrCodeUtil.encode(content, output, QR_CODE_SIZE, BLACK);
            String key = String.join(ZekunConst.COLON, request.getMappId(), request.getVersion());
            redisCacheManager.set(RedisCacheEnum.TRIAL_VALID_TIMESTAMP, key, timeStamp, trialExpires);
        } catch (IOException e) {
            log.error("Failed to generate the QR code.");
            PrintStackTrace.printCallList(e);
            throw new ZekunException("ZEKUN.FAIL");
        }
    }

    /**
     * 开发者上传小程序包
     *
     * @param request 请求体
     * @return 处理结果
     * @throws ZekunException 异常
     * @since 2022-3-28
     */
    @Override
    public ZekunResult uploadPkg(HttpServletRequest request) throws ZekunException {
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.INVALID.ACCESS");
        }

        String mappId = srcReq.getParameter("mappId");
        String version = srcReq.getParameter("version");
        String versionDesc = srcReq.getParameter("versionDesc");

        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        if (srcReq.getMultipartFiles() != null && srcReq.getMultipartFiles().length > 0) {
            UploadedFile file = srcReq.getMultipartFiles()[0];
            ByteArrayResource contentsAsResource = new FileByteArrayResource(file);
            formData.add("file", contentsAsResource);
        } else {
            return ZekunResultBuilder.failed(ZekunResultType.PARAM_INVALID, "ZEKUN.FILE.EMPTY");
        }
        formData.add("mappId", mappId);
        formData.add("version", version);
        formData.add("versionDesc", versionDesc);

        return zekunRestService.doPost(zekunServiceName, DEVELOPER_UPLOAD_PKG, formData, new ZekunResultReference(),
                MediaType.MULTIPART_FORM_DATA);
    }

    /**
     * 查询当前用户是否是小程序成员
     *
     * @param request 请求体
     * @return boolean
     * @throws ZekunException 异常处理
     * @since 2022-5-25
     */
    @Override
    public boolean isAppMember(QueryAppDetailRequest request) throws ZekunException {
        ZekunResult result = zekunRestService.doPost(zekunServiceName, IS_APP_MEMBER, request,
                new ZekunMemberReference());
        return result.getType() == ZekunResultType.SUCCESS;
    }

    /**
     * 开发者设置测试版本
     *
     * @param request 请求体
     * @return 设置成功或失败
     * @throws ZekunException 异常
     * @since 2023-10-16
     */
    @Override
    public ZekunResult setTestVersion(SpecialVersionRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_SET_TEST_VERSION_PATH, request,
                new ZekunResultReference());
    }

    /**
     * 开发者取消测试版本
     *
     * @param request 请求体
     * @return 取消成功或失败
     * @throws ZekunException 异常
     * @since 2023-10-16
     */
    @Override
    public ZekunResult cancelTestVersion(AuditActionRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, DEVELOPER_CANCEL_TEST_VERSION_PATH, request,
                new ZekunResultReference());
    }

    @Override
    public ZekunResult saveVersionConfig(SaveVersionConfigRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, SAVE_VERSION_CONFIG_PATH, request, new ZekunResultReference());
    }

    @Override
    public ZekunResult queryVersionConfig(QueryVersionConfigRequest request) throws ZekunException {
        return zekunRestService.doPost(zekunServiceName, QUERY_VERSION_CONFIG_PATH, request,
                new ZekunVersionConfigResultReference());
    }
}
