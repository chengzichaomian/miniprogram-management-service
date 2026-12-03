/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.pagedata.StringUtil;
import com.zekun.common.redis.RedisCacheEnum;
import com.zekun.common.redis.RedisCacheManager;
import com.zekun.common.utils.crypto.tool.CryptoTool;
import com.zekun.server.enums.QrCodeType;

import lombok.Getter;
import lombok.Setter;

import org.apache.commons.lang3.StringUtils;

/**
 * 二维码签名信息
 *
 * @since 2024-01-16
 */
@Setter
@Getter
public class SignInfo {
    private static final String ZEKUN_TRIAL_SIGN_INVALID = "ZEKUN.TRIAL_SIGN.INVALID";

    private static final String ZEKUN_TRIAL_SIGN_ERROR = "ZEKUN.TRIAL_SIGN.ERROR";

    private static final String ZEKUN_TRIAL_SIGN_EXPIRED = "ZEKUN.TRIAL_SIGN.EXPIRED";

    private static final String ZEKUN_QR_CODE_SIGN_EXPIRED = "ZEKUN.QR_CODE.SIGN.EXPIRED";

    private String mappId;

    private String version;

    private String timestamp;

    private String id;

    private long expireTime;

    /**
     * Instantiates a new Sign info.
     *
     * @param params the params
     */
    public SignInfo(String params) {
        String[] strs = getParams(params);
        mappId = strs[0];
        version = strs[1];
        timestamp = strs[2];
        id = strs.length == 5 ? strs[3] : "";
        expireTime = strs.length == 5 ? Long.parseLong(strs[4]) : 0L;
    }

    private String[] getParams(String params) {
        // 1. 签名信息空，无效
        if (StringUtil.isEmpty(params)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_INVALID));
        }

        // 2. 签名解密
        String info = CryptoTool.decrypt(params);
        if (StringUtil.isEmpty(info)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_INVALID));
        }

        // 小程序码和旧的体验码长度为3，其它码长度为5
        String[] strs = info.split(ZekunConst.COMMA);
        if (strs.length != 3 && strs.length != 5) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_ERROR));
        }
        return strs;
    }

    /**
     * Check params.
     *
     * @param request the request
     * @param redisCacheManager the redis cache manager
     * @param trialExpires the trial expires
     */
    public void checkParams(TrialAppRequest request, RedisCacheManager redisCacheManager, long trialExpires) {
        String requestMappId = request.getMappId();
        String requestVersion = request.getVersion();
        // 校验签名信息中携带的小程序信息是否正确
        if (!StringUtils.equals(mappId, requestMappId) || !StringUtils.equals(version, requestVersion)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_ERROR));
        }

        String key = String.join(ZekunConst.COLON, requestMappId, requestVersion);
        String latestTimestampStr = redisCacheManager.get(RedisCacheEnum.TRIAL_VALID_TIMESTAMP, key, 0);
        if (!StringUtils.equals(timestamp, latestTimestampStr)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_EXPIRED));
        }

        long timeStamp = Long.parseLong(timestamp);
        if (System.currentTimeMillis() - timeStamp > trialExpires * 1000) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_EXPIRED));
        }
    }

    /**
     * Check params.
     *
     * @param request the request
     * @param redisCacheManager the redis cache manager
     */
    public void checkParams(VersionAppRequest request, RedisCacheManager redisCacheManager) {
        String requestMappId = request.getMappId();
        String requestVersion = request.getVersion();
        QrCodeType qrCodeType = request.getQrCodeType();
        if (!QrCodeType.MAPP_CODE.equals(qrCodeType) && StringUtils.isEmpty(requestVersion)) {
            throw new ZekunRuntimeException(
                ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VERSION.EMPTY"));
        }
        // 校验签名信息中携带的小程序信息是否正确
        if (!StringUtils.equals(mappId, requestMappId)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_ERROR));
        }

        if (QrCodeType.MAPP_CODE.equals(qrCodeType)) {
            return;
        }

        if (!StringUtils.equals(version, requestVersion)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_TRIAL_SIGN_ERROR));
        }

        String latestTimestampStr = redisCacheManager.get(RedisCacheEnum.QR_CODE_VALID_TIMESTAMP, id, 0);
        if (!StringUtils.equals(timestamp, latestTimestampStr)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_QR_CODE_SIGN_EXPIRED));
        }

        long timeStamp = Long.parseLong(timestamp);
        if (System.currentTimeMillis() - timeStamp > expireTime * 60 * 1000) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, ZEKUN_QR_CODE_SIGN_EXPIRED));
        }
    }
}
