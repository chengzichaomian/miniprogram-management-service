/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.service;

import java.io.OutputStream;

import com.zekun.app.bean.appcenter.QueryAppDetailRequest;
import com.zekun.app.bean.versionmanagement.AuditActionRequest;
import com.zekun.app.bean.versionmanagement.BackToPreVersionRequest;
import com.zekun.app.bean.versionmanagement.OfflineVersionRequest;
import com.zekun.app.bean.versionmanagement.QrCodeRequest;
import com.zekun.app.bean.versionmanagement.ReturnVersionRequest;
import com.zekun.app.bean.versionmanagement.SpecialVersionRequest;
import com.zekun.app.bean.versionmanagement.VersionRequest;
import com.zekun.app.bean.versionmanagement.VersionResponse;
import com.zekun.app.bean.versionmanagement.config.SaveVersionConfigRequest;
import com.zekun.app.bean.versionmanagement.config.QueryVersionConfigRequest;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.exception.ZekunException;

import javax.servlet.http.HttpServletRequest;

/**
 * 版本管理相关实现
 *
 * @since 2022-3-14
 */
public interface VersionManagementService {
    /**
     * 开发者查询小程序版本信息
     *
     * @param versionRequest 请求参数
     * @return 小程序版本信息
     * @throws ZekunException 异常
     * @since 2022-3-10
     */
    ZekunResult<VersionResponse> queryVersions(VersionRequest versionRequest) throws ZekunException;

    /**
     * 开发者提交审核
     *
     * @param auditVersionRequest 请求体
     * @return 提交审核失败或成功
     * @throws ZekunException 异常处理
     * @since 2022-3-29
     */
    ZekunResult auditVersion(HttpServletRequest auditVersionRequest) throws ZekunException;

    /**
     * 开发者发布小程序版本
     *
     * @param auditActionRequest 请求参数
     * @return 发布结果
     * @throws ZekunException 异常处理
     * @since 2022-3-16
     */
    ZekunResult publishAppVersion(AuditActionRequest auditActionRequest) throws ZekunException;

    /**
     * 开发者回退审核未通过的版本
     *
     * @param returnVersionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常处理
     * @since 2022-3-22
     */
    ZekunResult rollbackAppVersion(ReturnVersionRequest returnVersionRequest) throws ZekunException;

    /**
     * 取消审核
     *
     * @param auditActionRequest 撤销审核请求体
     * @return 撤销成功或失败
     * @throws ZekunException 异常
     * @since 2022-3-30
     */
    ZekunResult cancelAuditVersion(AuditActionRequest auditActionRequest) throws ZekunException;

    /**
     * 开发者下架版本
     *
     * @param offlineVersionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-23
     */
    ZekunResult offlineAppVersion(OfflineVersionRequest offlineVersionRequest) throws ZekunException;

    /**
     * 开发者回退上一发布版本
     *
     * @param backToPreVersionRequest 请求参数
     * @return ZekunResult
     * @throws ZekunException 异常
     * @since 2022-3-25
     */
    ZekunResult backToPreAppVersion(BackToPreVersionRequest backToPreVersionRequest) throws ZekunException;

    /**
     * 开发者设置体验版本
     *
     * @param request 请求体
     * @return 设置体验版本成功或失败
     * @throws ZekunException 异常
     * @since 2022-4-6
     */
    ZekunResult setTrialVersion(SpecialVersionRequest request) throws ZekunException;

    /**
     * 开发者取消体验版本
     *
     * @param request 请求体
     * @return 取消体验版本成功或失败
     * @throws ZekunException 异常
     * @since 2022-4-6
     */
    ZekunResult cancelTrialVersion(AuditActionRequest request) throws ZekunException;

    /**
     * 开发者查询体验版二维码图片
     *
     * @param request 请求体
     * @param output 输出流
     * @throws ZekunException 异常处理
     * @since 2022-4-7
     */
    void queryTrialQrCodeImg(QrCodeRequest request, OutputStream output) throws ZekunException;

    /**
     * 上传小程序包
     *
     * @param request 小程序名
     * @return 上传结果
     * @throws ZekunException 异常
     */
    ZekunResult uploadPkg(HttpServletRequest request) throws ZekunException;

    /**
     * 查询当前用户是否是小程序成员
     *
     * @param request 请求体
     * @return 是或否
     * @throws ZekunException 异常处理
     * @since 2022-5-25
     */
    boolean isAppMember(QueryAppDetailRequest request) throws ZekunException;

    /**
     * 开发者设置测试版本
     *
     * @param request 请求体
     * @return 设置成功或失败
     * @throws ZekunException 异常
     * @since 2023-10-16
     */
    ZekunResult setTestVersion(SpecialVersionRequest request) throws ZekunException;

    /**
     * 开发者取消测试版本
     *
     * @param request 请求体
     * @return 取消成功或失败
     * @throws ZekunException 异常
     * @since 2023-10-16
     */
    ZekunResult cancelTestVersion(AuditActionRequest request) throws ZekunException;

    /**
     * 保存版本启动参数
     *
     * @param request 请求体
     * @return 取消成功或失败
     * @throws ZekunException 异常
     */
    ZekunResult saveVersionConfig(SaveVersionConfigRequest request) throws ZekunException;

    /**
     * 查询版本启动参数
     *
     * @param request 请求体
     * @return 取消成功或失败
     * @throws ZekunException 异常
     */
    ZekunResult queryVersionConfig(QueryVersionConfigRequest request) throws ZekunException;
}
