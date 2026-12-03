/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.PageHelp;
import com.zekun.common.pagedata.Pagination;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.server.bean.AppMemberExtendInfo;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.appmanage.AppManageRequest;
import com.zekun.server.bean.appmanage.QueryAppDetailWithPaginationRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.AppStatus;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.mapper.AppManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.AppManagementService;

import org.apache.commons.lang3.StringUtils;
import org.owasp.esapi.ESAPI;
import org.owasp.esapi.codecs.MySQLCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 应用管理相关业务
 *
 * @since 2022-3-4
 */
@Service
@ProcessLog
public class AppManagementServiceImpl implements AppManagementService {
    /**
     * 日志管理
     */
    private static final Logger LOG = LoggerFactory.getLogger(AppManagementServiceImpl.class);

    /**
     * 管理员模式：central一个管理员跨租户集中管理；dispersal各个租户管理员自己管理，默认为非central
     */
    @Value("${zekun.adminMode:dispersal}")
    private String adminMode;

    @Autowired
    private AppManagementMapper appManagementMapper;

    @Autowired
    private AppDao appDao;

    @Autowired
    private AppCenterService appCenterService;

    /**
     * 管理员查询小程序列表
     *
     * @param appListRequest 请求体
     * @param isHostAppScope 是否按宿主应用粒度查询，是则查询当前租户下所有宿主APP绑定的小程序列表，否则查询当前租户下创建的小程序列表
     * @return 分页的应用信息
     * @since 2022-3-4
     */
    @Override
    public MiniAppResponse<MiniAppInfo> queryAppList(AppManageRequest appListRequest, boolean isHostAppScope) {
        List<String> statusList = new ArrayList<>();
        try {
            if (StringUtils.isNotEmpty(appListRequest.getStatus())) {
                String status = URLDecoder.decode(appListRequest.getStatus(), StandardCharsets.UTF_8.toString());
                statusList.addAll(Arrays.asList(status.split(ZekunConst.COMMA)));
            }
            MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
            appListRequest.setSearchValue(ESAPI.encoder().encodeForSQL(codec, appListRequest.getSearchValue()));
            appListRequest.setMappName(ESAPI.encoder().encodeForSQL(codec, appListRequest.getMappName()));
            // 查询当前租户站点下所有宿主APP绑定的小程序，分页前查询
            List<String> mappIdList = appManagementMapper.queryMappIdsOnAllHostApps(ZekunContext.getTenantId(),
                    ZekunContext.getSiteId());
            List<MiniAppInfo> miniAppInfos = new ArrayList<>();
            // 超管查询当前租户下所有宿主APP绑定的小程序
            if (isHostAppScope) {
                if (mappIdList != null && mappIdList.size() > 0) {
                    miniAppInfos = appManagementMapper.queryAppList(appListRequest, statusList, mappIdList, null);
                }
            } else { // 超管查询当前租户所创建的小程序
                miniAppInfos = appManagementMapper.queryAppList(appListRequest, statusList, null,
                        ZekunContext.getTenantId());
            }
            appCenterService.addHostAppInfoForMiniApps(miniAppInfos);
            Pagination pagination = new Pagination(appListRequest.getPage(), appListRequest.getPageSize(),
                    miniAppInfos.size());
            PageHelp pageHelp = new PageHelp();
            List<MiniAppInfo> info = pageHelp.interceptPageListData(miniAppInfos, pagination);
            return new MiniAppResponse<>(info, pagination);
        } catch (UnsupportedEncodingException e) {
            LOG.error("Invalid method params for AppManagementServiceImpl.queryAppList.");
            PrintStackTrace.printCallList(e);
            return null;
        }
    }

    /**
     * 管理员查询某个小程序的基本信息
     *
     * @param request 请求体
     * @return 小程序基本信息
     * @since 2022-3-23
     */
    @Override
    public ZekunResult<MiniAppInfo> queryAppBaseInfo(QueryAppDetailRequest request) {
        String mappId = request.getMappId();

        if (!hasOperationRight(mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HAS_NO_RIGHT_VALIDATOR");
        }
        appCenterService.checkMappUnderSite(mappId);
        // 一定不能携带当前租户的tenantId过滤
        MiniAppInfo miniAppBean = appDao.queryAppDetail(mappId, null);
        List<MiniAppInfo> miniAppInfoList = new ArrayList<>();
        miniAppInfoList.add(miniAppBean);
        appCenterService.addHostAppInfoForMiniApps(miniAppInfoList);

        // 没有查询到小程序信息
        if (miniAppBean == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.FAIL");
        }
        return ZekunResultBuilder.successWithData(miniAppBean, ZekunResultType.SUCCESS);
    }

    /**
     * 管理员查询某个小程序的版本信息
     *
     * @param request 请求体
     * @return 小程序版本信息
     * @since 2022-3-23
     */
    @Override
    public ZekunResult<MiniAppResponse<VersionInfo>> queryAppVersions(QueryAppDetailWithPaginationRequest request) {
        String mappId = request.getMappId();
        int page = request.getPage();
        int pageSize = request.getPageSize();

        if (!hasOperationRight(mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HAS_NO_RIGHT_VALIDATOR");
        }
        appCenterService.checkMappUnderSite(mappId);
        // 一定不能携带当前租户的tenantId过滤
        List<VersionInfo> miniAppInfos = appManagementMapper.queryAppVersions(mappId, null);
        Pagination pagination = new Pagination(page, pageSize, miniAppInfos.size());
        PageHelp pageHelp = new PageHelp();
        List<VersionInfo> info = pageHelp.interceptPageListData(miniAppInfos, pagination);
        MiniAppResponse<VersionInfo> versionInfo = new MiniAppResponse<>(info, pagination);
        return ZekunResultBuilder.successWithData(versionInfo, ZekunResultType.SUCCESS);
    }

    /**
     * 管理员查询某个小程序的成员信息
     *
     * @param request 请求体
     * @return 小程序成员信息
     * @since 2022-3-23
     */
    @Override
    public ZekunResult<MiniAppResponse<AppMemberExtendInfo>> queryAppMembers(
            QueryAppDetailWithPaginationRequest request) {
        String mappId = request.getMappId();
        int page = request.getPage();
        int pageSize = request.getPageSize();

        if (!hasOperationRight(mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HAS_NO_RIGHT_VALIDATOR");
        }
        appCenterService.checkMappUnderSite(mappId);
        // 一定不能携带当前租户的tenantId过滤
        List<AppMemberExtendInfo> appMemberInfos = appManagementMapper.queryAppMembers(mappId, null);
        Pagination pagination = new Pagination(page, pageSize, appMemberInfos.size());
        PageHelp pageHelp = new PageHelp();
        List<AppMemberExtendInfo> info = pageHelp.interceptPageListData(appMemberInfos, pagination);
        MiniAppResponse<AppMemberExtendInfo> memberInfo = new MiniAppResponse<>(info, pagination);
        return ZekunResultBuilder.successWithData(memberInfo, ZekunResultType.SUCCESS);
    }

    /**
     * 禁用或解禁或废弃应用
     *
     * @param request 请求体
     * @param status 状态
     * @return 成功或失败
     * @since 2022-4-1
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult updateAppStatus(QueryAppDetailRequest request, AppStatus status) {
        String mappId = request.getMappId();
        if (!hasOperationRight(mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HAS_NO_RIGHT_VALIDATOR");
        }
        appCenterService.checkMappUnderSite(mappId);
        // 一定不能携带当前租户的tenantId过滤
        MiniAppInfo miniAppInfo = appDao.queryAppDetail(mappId, null);
        if (miniAppInfo == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NOT.EXIST");
        }

        // 如果已禁用，则不允许操作禁用
        if (status == AppStatus.INACTIVE && miniAppInfo.getStatus() == AppStatus.INACTIVE) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.INACTIVE");
        }

        // 如果已解禁，则不允许操作解禁
        if (status == AppStatus.ACTIVE && miniAppInfo.getStatus() == AppStatus.ACTIVE) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.ACTIVE");
        }

        // 如果已废弃，则不允许操作禁用、解禁、废弃
        if (miniAppInfo.getStatus() == AppStatus.DEPRECATED) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.DEPRECATED");
        }

        // 如果有审批和体验和测试版本的版本，不允许小程序禁用和废弃
        if (checkAppVersion(status, mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.CANNOT_INACTIVE_OR_DEPRECATED");
        }

        // 一定不能携带当前租户的tenantId过滤
        appDao.updateMiniappStatus(mappId, Instant.now(), null, status.toString());
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private boolean checkAppVersion(AppStatus status, String mappId) {
        if (status == AppStatus.INACTIVE || status == AppStatus.DEPRECATED) {
            int versionCount = appManagementMapper.getCountByVersionStatus(mappId);
            return versionCount > 0;
        }
        return false;
    }

    /**
     * 是否有操作该小程序的权限
     *
     * @param mappId 小程序ID
     * @return 是否有操作权限
     */
    private Boolean hasOperationRight(String mappId) {
        // 获取当前租户管理的站点下所有宿主应用绑定的小程序ID列表
        List<String> manageMappIdList = appManagementMapper.queryMappIdsOnAllHostApps(ZekunContext.getTenantId(),
                ZekunContext.getSiteId());
        // 获取当前租户创建的小程序Id为mappId的小程序
        MiniAppInfo miniAppInfo = appDao.queryAppDetail(mappId, ZekunContext.getTenantId());
        return manageMappIdList.contains(mappId) || miniAppInfo != null;
    }
}
