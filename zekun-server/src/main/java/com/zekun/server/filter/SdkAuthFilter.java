/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.filter;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.exception.ZekunReturn;
import com.zekun.server.bean.hostapp.HostAppWithPlatform;
import com.zekun.server.constants.Constants;
import com.zekun.server.enums.HostAppStatus;
import com.zekun.server.mapper.HostAppMapper;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * sdk接口校验合法性
 *
 * @since 2023-06-09
 */
@Slf4j
public class SdkAuthFilter extends OncePerRequestFilter {

    @Autowired
    private HostAppMapper hostAppMapper;

    /**
     * SDK接口过滤器实现
     *
     * @param request ServletRequest
     * @param response ServletResponse
     * @param filterChain FilterChain
     * @throws IOException 异常
     * @throws ServletException 异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.info("Enter interfaceAuthFilter.");

        // 校验三方ID是否有效
        String thirdPartyId = request.getHeader(Constants.THIRD_PARTY_ID);
        HostAppWithPlatform hostAppWithPlatform = hostAppMapper.queryHostAppBundleByThirdPartyId(thirdPartyId);
        if (hostAppWithPlatform == null) {
            log.error("The third-party ID is invalid.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.THIRD_PARTY_ID.INVALID");
            return;
        }

        // 校验bundleId、platformId和三方ID关系
        String bundleId = request.getHeader(Constants.BUNDLE_ID);
        String platformId = request.getHeader(Constants.PLATFORM_ID);
        if (bundleId == null && platformId != null) {
            log.error("The bundle-id is required.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.BUNDLE_ID.REQUIRED");
            return;
        }
        if (bundleId != null && platformId == null) {
            log.error("The plarform-id is required.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.PLATFORM_ID.REQUIRED");
            return;
        }
        if (bundleId != null && !bundleId.equals(hostAppWithPlatform.getBundleId())) {
            log.error("The bundle-id does not correspond to the third-party-id.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.BUNDLE_ID.INVALID");
            return;
        }
        if (platformId != null && !platformId.equals(hostAppWithPlatform.getPlatform())) {
            log.error("The platform-id does not correspond to the third-party-id.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.PLATFORM_ID.INVALID");
            return;
        }

        //如果设备控制开关开启，校验是否有传了deviceId但没传platform的情况
        String deviceId = request.getHeader(Constants.DEVICE_ID);
        if (ZekunConfigContext.get().getEnableDeviceLicense() && !StringUtils.isEmpty(deviceId) && StringUtils.isEmpty(
                platformId)) {
            log.error("The device-id is not null, the plarform-id is required.");
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.PLATFORM_ID.REQUIRED");
            return;
        }

        if (StringUtils.equals(hostAppWithPlatform.getHostAppStatus().toString(), HostAppStatus.INACTIVE.toString())) {
            log.error("There exists inactive host app: {}", hostAppWithPlatform.getHostAppName());
            ZekunReturn.response(ZekunResultBuilder.failedRaw(ZekunResultType.FAIL), "ZEKUN.HOST_APP.INACTIVE");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
