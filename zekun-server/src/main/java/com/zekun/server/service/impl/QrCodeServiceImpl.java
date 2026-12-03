/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.locale.MessageUtils;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.PageHelp;
import com.zekun.common.pagedata.Pagination;
import com.zekun.common.redis.RedisCacheEnum;
import com.zekun.common.redis.RedisCacheManager;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.common.utils.crypto.tool.CryptoTool;
import com.zekun.common.utils.json.JsonUtil;
import com.zekun.common.utils.qrcode.QrCodeUtil;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.qrcode.CreateQrCodeRequest;
import com.zekun.server.bean.qrcode.GenerateQrCodeRequest;
import com.zekun.server.bean.qrcode.QrCodeBean;
import com.zekun.server.bean.qrcode.QrCodeQuery;
import com.zekun.server.bean.qrcode.QrCodeResponse;
import com.zekun.server.bean.qrcode.QueryQrCodeRequest;
import com.zekun.server.bean.qrcode.UpdateQrCodeRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.QrCodeType;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.mapper.QrCodeMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.qrcode.QrCodeService;
import com.zekun.server.service.versionmanagement.VersionManagementService;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.OutputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 二维码管理相关实现
 *
 * @since 2024-01-11
 */
@Slf4j
@Service
@ProcessLog
public class QrCodeServiceImpl implements QrCodeService {
    private static final String IS_zekun_QR_CODE = "is_zekun_qr_code";

    private static final String APP_ID = "app_id";

    private static final String APP_NAME = "app_name";

    private static final String QR_CODE_TYPE = "qr_code_type";

    private static final String VERSION = "version";

    private static final String VERSION_ID = "version_id";

    private static final String LAUNCH_PAGE = "launch_page";

    private static final String LAUNCH_PARAMS = "launch_params";

    private static final String SIGN = "sign";

    private static final String DATA = "data";

    private static final int BLUE = 0xFF0094FF;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private VersionManagementService versionManagementService;

    @Autowired
    private QrCodeMapper qrCodeMapper;

    @Autowired
    private RedisCacheManager redisCacheManager;

    @Value("${zekun.trialExpires:600}")
    private long trialExpires;

    @Override
    @Transactional(timeout = 10)
    public String saveQrCode(CreateQrCodeRequest request) {
        String mappId = request.getMappId();
        String version = request.getVersion();
        appCenterService.checkMappUnderSite(mappId);
        checkQrCodeConflict(request);
        VersionInfo versionInfo = getVersionInfo(request.getMappId(), version);
        checkVersionStatusMatchCodeType(versionInfo.getVersionStatus(), request.getQrCodeType());
        QrCodeBean qrCodeBean = new QrCodeBean();
        BeanUtils.copyProperties(request, qrCodeBean);
        qrCodeBean.setQrCodeType(request.getQrCodeType().getCode());
        // expireTime以分钟为单位
        qrCodeBean.setExpireTime((request.getExpireTime() == 0) ? (trialExpires / 60) : request.getExpireTime());
        String id = MiniAppUtils.getUUID();
        qrCodeBean.setId(id);
        qrCodeBean.setMappVersionId(versionInfo.getMappVersionId());
        qrCodeBean.setCreateTime(Instant.now());
        qrCodeMapper.insertQrCode(qrCodeBean);
        return id;
    }

    private VersionInfo getVersionInfo(String mappId, String version) {
        VersionInfo versionInfo = versionManagementService.getMappVersion(mappId, version);
        if (versionInfo == null) {
            log.error("The miniapp version {} is not exist in db.", version);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.NOTXIST.VERSION"));
        }
        return versionInfo;
    }

    private void checkQrCodeConflict(CreateQrCodeRequest request) {
        QrCodeQuery qrCodeQuery = new QrCodeQuery();
        BeanUtils.copyProperties(request, qrCodeQuery);
        List<QrCodeBean> qrCodeBeans = qrCodeMapper.queryQrCodeByParams(qrCodeQuery);
        if (CollectionUtils.isNotEmpty(qrCodeBeans)) {
            log.error("The QR code info is conflict.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.QR_CODE.CONFLICT"));
        }
    }

    @Override
    public void checkVersionStatusMatchCodeType(String versionStatus, QrCodeType qrCodeType) {
        check(versionStatus, qrCodeType, QrCodeType.TEST_CODE, VersionStatus.TEST);
        check(versionStatus, qrCodeType, QrCodeType.TRIAL_CODE, VersionStatus.TRIAL);
        check(versionStatus, qrCodeType, QrCodeType.PROMOTION_CODE, VersionStatus.RELEASE);
    }

    private void check(String versionStatus, QrCodeType qrCodeType, QrCodeType type, VersionStatus status) {
        if (qrCodeType.equals(type) && !versionStatus.equals(status.toString())) {
            log.error("The miniapp version status {} does not match the QR code type {}.", versionStatus, qrCodeType);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                MessageUtils.message("ZEKUN.VERSION.QR_CODE.NOT_MATCH", versionStatus)));
        }
    }

    @Override
    @Transactional(timeout = 10)
    public void deleteQrCode(String id) {
        QrCodeBean existQrCodeBean = checkQrCodeExist(id);
        appCenterService.checkMappUnderSite(existQrCodeBean.getMappId());
        qrCodeMapper.deleteQrCodeById(id);
    }

    @Override
    @Transactional(timeout = 10)
    public void updateQrCode(UpdateQrCodeRequest request) {
        QrCodeBean existQrCodeBean = checkQrCodeExist(request.getId());
        VersionInfo versionInfo = getVersionInfo(existQrCodeBean.getMappId(), existQrCodeBean.getVersion());
        if (request.getQrCodeType() != null) {
            checkVersionStatusMatchCodeType(versionInfo.getVersionStatus(), request.getQrCodeType());
        }
        appCenterService.checkMappUnderSite(existQrCodeBean.getMappId());
        Optional.ofNullable(request.getLabel()).ifPresent(existQrCodeBean::setLabel);
        Optional.ofNullable(request.getQrCodeType()).ifPresent(type -> existQrCodeBean.setQrCodeType(type.getCode()));
        Optional.ofNullable(request.getLaunchPage()).ifPresent(existQrCodeBean::setLaunchPage);
        Optional.ofNullable(request.getLaunchParams()).ifPresent(existQrCodeBean::setLaunchParams);
        existQrCodeBean.setExpireTime(request.getExpireTime() == 0 ? existQrCodeBean.getExpireTime() : request.getExpireTime());
        existQrCodeBean.setModifyTime(Instant.now());
        qrCodeMapper.updateQrCode(existQrCodeBean);
        redisCacheManager.evict(RedisCacheEnum.QR_CODE_VALID_TIMESTAMP, existQrCodeBean.getId());
    }

    private QrCodeBean checkQrCodeExist(String id) {
        QrCodeBean qrCodeBean = qrCodeMapper.queryQrCodeById(id);
        if (qrCodeBean == null) {
            log.error("The QR code info is not exist.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.QR_CODE.NOT.EXIST"));
        }
        return qrCodeBean;
    }

    @Override
    public MiniAppResponse<QrCodeResponse> queryQrCodes(QueryQrCodeRequest request) {
        String mappId = request.getMappId();
        if (StringUtils.isNotEmpty(mappId)) {
            appCenterService.checkMappUnderSite(mappId);
        }
        List<QrCodeBean> qrCodeBeans = qrCodeMapper.queryQrCodeByMappIdAndLabel(request.getMappId(), request.getLabel());
        List<QrCodeResponse> qrCodeResponses = qrCodeBeans.stream().map(qrCodeBean -> {
            QrCodeResponse qrCodeResponse = new QrCodeResponse();
            BeanUtils.copyProperties(qrCodeBean, qrCodeResponse);
            qrCodeResponse.setQrCodeType(QrCodeType.getQrCodeType(qrCodeBean.getQrCodeType()));
            return qrCodeResponse;
        }).collect(Collectors.toList());
        Pagination pagination = new Pagination(request.getPage(), request.getPageSize(), qrCodeResponses.size());
        List<QrCodeResponse> info = PageHelp.interceptPageListData(qrCodeResponses, pagination);
        return new MiniAppResponse<>(info, pagination);
    }

    @Override
    public void generateQrCode(GenerateQrCodeRequest request, QrCodeBean qrCodeBean, OutputStream output) {
        try {
            queryQrCodeImg(request, qrCodeBean, output);
        } catch (ZekunException e) {
            log.error("Failed to generate the QR code, caused by {}", e.getMessage());
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.QR_CODE.GENERATE.FAILED"));
        }
    }

    private void queryQrCodeImg(GenerateQrCodeRequest request, QrCodeBean qrCodeBean, OutputStream output)
        throws ZekunException {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put(APP_ID, request.getMappId());
        dataMap.put(APP_NAME, appCenterService.queryMappNameById(request.getMappId()));
        dataMap.put(QR_CODE_TYPE, request.getQrCodeType());
        String version = "";
        String id = "";
        String expireTime = "";
        if (!QrCodeType.MAPP_CODE.equals(request.getQrCodeType())) {
            version = qrCodeBean.getVersion();
            dataMap.put(VERSION, version);
            dataMap.put(VERSION_ID, qrCodeBean.getMappVersionId());
            if (StringUtils.isNotEmpty(qrCodeBean.getLaunchPage())) {
                dataMap.put(LAUNCH_PAGE, qrCodeBean.getLaunchPage());
            }
            if (StringUtils.isNotEmpty(qrCodeBean.getLaunchParams())) {
                dataMap.put(LAUNCH_PARAMS, qrCodeBean.getLaunchParams());
            }
            dataMap.put(LAUNCH_PAGE, qrCodeBean.getLaunchPage());
            id = qrCodeBean.getId();
            expireTime = String.valueOf(qrCodeBean.getExpireTime());
        }
        String timeStamp = String.valueOf(System.currentTimeMillis());
        String info = String.join(ZekunConst.COMMA, request.getMappId(), version, timeStamp, id, expireTime);
        String sign = CryptoTool.encryptWithoutPrefix(info);
        dataMap.put(SIGN, sign);
        Map<String, Object> qrMap = new HashMap<>();
        qrMap.put(IS_zekun_QR_CODE, true);
        qrMap.put(DATA, dataMap);
        try {
            String content = JsonUtil.obj2json(qrMap);
            QrCodeUtil.encode(content, output, request.getSize(), BLUE);
        } catch (IOException e) {
            log.error("Failed to generate the QR code, caused by {}.", e.getMessage());
            throw new ZekunException("ZEKUN.FAIL");
        }

        if (!request.getQrCodeType().equals(QrCodeType.MAPP_CODE)) {
            redisCacheManager.set(RedisCacheEnum.QR_CODE_VALID_TIMESTAMP, qrCodeBean.getId(), timeStamp,
                qrCodeBean.getExpireTime() * 60);
        }
    }

    @Override
    public QrCodeBean checkRequestParams(GenerateQrCodeRequest request) {
        String mappId = request.getMappId();
        appCenterService.checkMappUnderSite(mappId);
        if (request.getQrCodeType().equals(QrCodeType.MAPP_CODE)) {
            return new QrCodeBean();
        }

        if (StringUtils.isEmpty(request.getId())) {
            log.error("The ID of the QR code cannot be empty when the type is not MAPP_CODE.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.QR_CODE.ID.EMPTY"));
        }

        QrCodeBean existQrCodeBean = checkQrCodeMatchRequestType(request.getId(), request.getQrCodeType().getCode());
        VersionInfo versionInfo = getVersionInfo(mappId, existQrCodeBean.getVersion());
        checkQrCodeIdMatchMappId(existQrCodeBean.getMappVersionId(), versionInfo.getMappVersionId());
        checkVersionStatusMatchCodeType(versionInfo.getVersionStatus(), request.getQrCodeType());
        return existQrCodeBean;
    }

    private void checkQrCodeIdMatchMappId(String qrCodeVersionId, String versionId) {
        if (!StringUtils.equals(qrCodeVersionId, versionId)) {
            log.error("The QR code id does not correspond to the mini program.");
            throw new ZekunRuntimeException(
                ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.QR_CODE.APP.NOT_MATCH"));
        }
    }

    @Override
    public QrCodeBean checkQrCodeMatchRequestType(String id, int code) {
        QrCodeBean existQrCodeBean = checkQrCodeExist(id);
        if (existQrCodeBean.getQrCodeType() != code) {
            log.error("The QR code type in the database does not match that in the request body.");
            throw new ZekunRuntimeException(
                ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.QR_CODE.TYPE.NOT_MATCH"));
        }
        return existQrCodeBean;
    }
}
