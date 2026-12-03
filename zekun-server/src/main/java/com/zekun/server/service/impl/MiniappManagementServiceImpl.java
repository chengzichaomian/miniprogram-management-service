/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.PageHelp;
import com.zekun.common.pagedata.Pagination;
import com.zekun.common.redis.RedisCacheManager;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.account.Account;
import com.zekun.server.bean.device.MappDeviceInfo;
import com.zekun.server.bean.device.TenantDeviceInfo;
import com.zekun.server.bean.hostapp.HostAppBean;
import com.zekun.server.bean.hostapp.HostAppWithPlatform;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryLatestVersionRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.QueryReleaseAppsRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.ReleaseAppInfo;
import com.zekun.server.bean.hostapp.miniappmanagement.MiniAppInfoWithoutHost;
import com.zekun.server.bean.hostapp.miniappmanagement.SdkHeaderRequest;
import com.zekun.server.bean.hostapp.miniappmanagement.SubPackageRequest;
import com.zekun.server.bean.versionmanagement.SignInfo;
import com.zekun.server.bean.versionmanagement.TrialAppRequest;
import com.zekun.server.bean.versionmanagement.Version;
import com.zekun.server.bean.versionmanagement.VersionAppRequest;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.AppStatus;
import com.zekun.server.enums.HostAppType;
import com.zekun.server.enums.QrCodeType;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.mapper.AccountDao;
import com.zekun.server.mapper.AppCenterMapper;
import com.zekun.server.mapper.DeviceManagementMapper;
import com.zekun.server.mapper.HostAppMapper;
import com.zekun.server.mapper.PackageDao;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.MiniappManagementService;
import com.zekun.server.service.qrcode.QrCodeService;
import com.zekun.server.service.storage.StorageService;

import com.google.common.collect.Maps;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.owasp.esapi.ESAPI;
import org.owasp.esapi.codecs.MySQLCodec;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 宿主 app 对应的小程序管理相关实现
 *
 * @since 2022/3/16
 */
@Slf4j
@Service
@ProcessLog
public class MiniappManagementServiceImpl implements MiniappManagementService {
    @Value("${zekun.trialExpires:600}")
    private long trialExpires;

    /**
     * 单个租户下允许接入的设备上限。原实现通过外部授权中心下发，
     * 精简工程改为本地配置，默认 10000。
     */
    @Value("${zekun.deviceLimit:10000}")
    private long deviceLimit;

    @Autowired
    private AppCenterService appCenterService;

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private PackageDao packageDao;

    @Autowired
    private AppCenterMapper appCenterMapper;

    @Autowired
    private HostAppMapper hostAppMapper;

    @Autowired
    private StorageService storageService;

    @Autowired
    private RedisCacheManager redisCacheManager;

    @Autowired
    private DeviceManagementMapper deviceManagementMapper;

    @Autowired
    private QrCodeService qrCodeService;

    @Autowired
    private AccountDao accountDao;

    /**
     * 查询已上线的小程序
     * 或有与该宿主关联的测试版的小程序
     *
     * @param request 线上小程序包请求体
     * @param thirdPartyId 三方ID
     * @return 线上小程序包信息
     * @since 2022-3-16
     */
    @Override
    public MiniAppResponse<ReleaseAppInfo> queryReleaseApps(QueryReleaseAppsRequest request, String thirdPartyId) {
        int page = request.getPage();
        int pageSize = request.getPageSize();
        MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
        request.setMappName(ESAPI.encoder().encodeForSQL(codec, request.getMappName()));
        // 先根据搜索的小程序名过滤出满足条件的小程序id
        List<MiniAppInfo> mappList = appCenterService.queryAppListWithGettingUrl(null, request);

        // 如果没有找到满足条件的小程序直接返回
        if (CollectionUtils.isEmpty(mappList) || CollectionUtils.isEmpty(filterDeprecatedApp(mappList))) {
            return new MiniAppResponse<>(new ArrayList<>(), new Pagination(page, pageSize, 0));
        }
        List<String> mappIds = filterDeprecatedApp(mappList).stream()
                .map(MiniAppInfo::getMappId)
                .collect(Collectors.toList());
        // 根据三方ID进行过滤
        mappIds = appCenterMapper.filterByThirdPartyId(mappIds, thirdPartyId);
        if (CollectionUtils.isEmpty(mappIds)) {
            return new MiniAppResponse<>(new ArrayList<>(), new Pagination(page, pageSize, 0));
        }

        // 查询出满足条件的已上线版本或测试版本
        List<VersionInfo> mappVersions;
        if (isTestHostApp(thirdPartyId)) {
            mappVersions = queryTestOrOnline(mappIds, thirdPartyId);
        } else {
            mappVersions = versionManagementMapper.queryReleaseVersions(mappIds);
        }

        // 分页
        Pagination pagination = new Pagination(page, pageSize, mappVersions.size());
        PageHelp pageHelp = new PageHelp();
        List<VersionInfo> info = pageHelp.interceptPageListData(mappVersions, pagination);

        ZekunResult queryPackagesRes = queryPackages(info);
        if (queryPackagesRes.getType() != ZekunResultType.SUCCESS) {
            return new MiniAppResponse<>(new ArrayList<>(), new Pagination(page, pageSize, 0));
        }
        List<MiniAppPackage> mainPackageInfoList = (List<MiniAppPackage>) queryPackagesRes.getData();

        // 创建映射，便于组装响应数据
        Map<String, VersionInfo> mappVersionMap = mappVersions.stream()
                .collect(Collectors.toMap(VersionInfo::getMappId, a -> a, (v1, v2) -> v2));
        Map<String, MiniAppPackage> packageMap = mainPackageInfoList.stream()
                .collect(Collectors.toMap(MiniAppPackage::getMappVersionId, a -> a, (v1, v2) -> v2));

        List<MiniAppInfo> mappInfoListByPage = getAppInfosByPage(mappList, info);
        // 组装响应数据
        List<ReleaseAppInfo> releaseAppList = new ArrayList<>();
        for (MiniAppInfo mapp : mappInfoListByPage) {
            ReleaseAppInfo releaseApp = new ReleaseAppInfo();
            releaseApp.fillMiniAppInfo(mapp);
            VersionInfo mappVersion = mappVersionMap.get(mapp.getMappId());
            // 当前小程序不存在线上版本或已关联的测试版本
            if (mappVersion == null) {
                continue;
            }
            releaseApp.setVersion(mappVersion.getVersion());
            releaseApp.setPackageInfo(packageMap.get(mappVersion.getMappVersionId()));
            releaseAppList.add(releaseApp);
        }

        return new MiniAppResponse<>(releaseAppList, pagination);
    }

    private List<MiniAppInfo> getAppInfosByPage(List<MiniAppInfo> mappList, List<VersionInfo> info) {
        Map<String, MiniAppInfo> mappInfosMap = Maps.newHashMapWithExpectedSize(mappList.size());
        for (MiniAppInfo miniAppInfo : mappList) {
            mappInfosMap.put(miniAppInfo.getMappId(), miniAppInfo);
        }
        List<String> mappIdsByPage = info.stream().map(Version::getMappId).collect(Collectors.toList());
        List<MiniAppInfo> mappInfoListByPage = new ArrayList<>(mappIdsByPage.size());
        for (String mappId : mappIdsByPage) {
            mappInfoListByPage.add(mappInfosMap.get(mappId));
        }
        return mappInfoListByPage;
    }

    private ZekunResult<List<MiniAppPackage>> queryPackages(List<VersionInfo> info) {
        // 根据已获取的版本查询其对应的包信息
        List<String> mappVersionIds = info.stream().map(VersionInfo::getMappVersionId).collect(Collectors.toList());
        List<MiniAppPackage> packageList = packageDao.queryPackages(mappVersionIds);
        // 筛选主包
        if (CollectionUtils.isEmpty(packageList)) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 删选主包
        List<MiniAppPackage> mainPackageInfoList = packageList.stream()
                .filter(item -> item.getFileType() == ZekunConst.FILE_TYPE_PRIMARY)
                .map(this::assemblyPackageUrl)
                .collect(Collectors.toList());
        return ZekunResultBuilder.successWithData(mainPackageInfoList, ZekunResultType.SUCCESS);
    }

    private List<VersionInfo> queryTestOrOnline(List<String> mappIds, String thirdPartyId) {
        List<VersionInfo> mappVersions = new ArrayList<>();
        for (String mappId : mappIds) {
            ZekunResult queryTestRes = queryTestVersion(mappId, thirdPartyId);
            // 有测试版本
            if (queryTestRes.getType() == ZekunResultType.SUCCESS) {
                mappVersions.add((VersionInfo) queryTestRes.getData());
            } else {
                // 没有测试版本则返回线上版本
                ZekunResult queryOnlineRes = queryOnlineVersion((mappId));
                if (queryOnlineRes.getType() == ZekunResultType.SUCCESS) {
                    mappVersions.add((VersionInfo) queryOnlineRes.getData());
                }
            }
        }
        return mappVersions;
    }

    /**
     * 查询小程序最新版本
     *
     * @param request QueryLatestVersionRequest
     * @param sdkHeaderRequest 请求头中的信息
     * @return ZekunResult 小程序最新版本信息
     * @since 2022-3-17
     */
    @Override
    @Transactional(timeout = 10)
    public MiniAppInfoWithoutHost queryLatestVersion(QueryLatestVersionRequest request,
            SdkHeaderRequest sdkHeaderRequest) {
        String mappId = request.getMappId();
        List<String> mappIds = new ArrayList<>();
        mappIds.add(mappId);
        MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
        request.setMappName(ESAPI.encoder().encodeForSQL(codec, request.getMappName()));
        // 获取小程序基本信息
        List<MiniAppInfo> mappList = appCenterService.queryAppListWithGettingUrl(mappIds, request);
        if (mappList.size() == 0) {
            log.info("The miniapp does not exist!");
            return null;
        }
        MiniAppInfoWithoutHost latestVersionApp = new MiniAppInfoWithoutHost();
        BeanUtils.copyProperties(mappList.get(0), latestVersionApp);
        VersionInfo versionInfo = getVersionInfo(mappId, sdkHeaderRequest.getThirdPartyId());
        if (versionInfo == null) {
            return latestVersionApp;
        }

        return getMiniAppInfoWithoutHost(mappId, sdkHeaderRequest, versionInfo, latestVersionApp);
    }

    private MiniAppInfoWithoutHost getMiniAppInfoWithoutHost(String mappId, SdkHeaderRequest sdkHeaderRequest,
        VersionInfo versionInfo, MiniAppInfoWithoutHost miniAppInfoWithoutHost) {
        // 线上版本需处理设备信息(测试版本不处理)
        boolean enableDeviceLicense = ZekunConfigContext.get().getEnableDeviceLicense();
        if (VersionStatus.RELEASE.toString().equals(versionInfo.getVersionStatus())) {
            // 已打开设备数量控制开关并且传了设备ID
            if (enableDeviceLicense && !StringUtils.isEmpty(sdkHeaderRequest.getDeviceId())) {
                handleDeviceInfo(mappId, sdkHeaderRequest);
            }
        }
        miniAppInfoWithoutHost.setVersion(versionInfo.getVersion());
        // 查询小程序版本包信息（复用查询所有已上线小程序版本包的接口）
        ZekunResult queryPackageRes = queryPackage(versionInfo.getMappVersionId());
        if (queryPackageRes.getType() != ZekunResultType.SUCCESS) {
            return miniAppInfoWithoutHost;
        }
        List<MiniAppPackage> mainPackageInfoList = (List<MiniAppPackage>) queryPackageRes.getData();
        miniAppInfoWithoutHost.setPackageInfo(mainPackageInfoList.get(0));
        Account ownerAccount = new Account();
        String ownerAccountId = miniAppInfoWithoutHost.getOwnerAccountId();
        if (StringUtils.isNotEmpty(ownerAccountId)) {
            ownerAccount = accountDao.queryAccountByAccountId(ownerAccountId);
        }
        if (ownerAccount != null && StringUtils.isNotEmpty(ownerAccount.getUserName())) {
            miniAppInfoWithoutHost.setOwnerName(ownerAccount.getUserName());
        }
        return miniAppInfoWithoutHost;
    }

    private void handleDeviceInfo(String mappId, SdkHeaderRequest sdkHeaderRequest) {
        String thirdPartyId = sdkHeaderRequest.getThirdPartyId();
        String deviceId = sdkHeaderRequest.getDeviceId();
        String platformId = sdkHeaderRequest.getPlatformId();
        HostAppBean hostAppBean = queryHostAppByThirdPartyId(thirdPartyId);
        if (hostAppBean == null) {
            log.error("The host app is not exist in db.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.HOST_APP.NOT.EXIST"));
        }
        String tenantId = hostAppBean.getTenantId();
        checkDeviceCountExceed(tenantId, deviceId, platformId);
        List<MappDeviceInfo> mappDeviceInfos = deviceManagementMapper.queryDeviceInfoByMappId(mappId, deviceId, platformId);
        try {
            if (CollectionUtils.isEmpty(mappDeviceInfos)) {
                insertDeviceInfo(tenantId, platformId, mappId, deviceId);
            } else {
                deviceManagementMapper.updateDeviceLastTime(mappDeviceInfos.get(0).getId());
            }
        } catch (Exception e) {
            log.warn("Repeated insertion of data!");
        }
    }

    private void insertDeviceInfo(String tenantId, String platformId, String mappId, String deviceId) {
        if (deviceId.length() > ZekunConst.DEVICE_ID_MAX_LENGTH
                || platformId.length() > ZekunConst.PLATFORM_ID_MAX_LENGTH) {
            log.error("device id or platform id is too long.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.INSERT.DEVICE.FAIL"));
        }
        MappDeviceInfo mappDeviceBean = new MappDeviceInfo();
        mappDeviceBean.setId(MiniAppUtils.getUUID());
        mappDeviceBean.setTenantId(tenantId);
        mappDeviceBean.setMappId(mappId);
        mappDeviceBean.setDeviceId(deviceId);
        mappDeviceBean.setPlatform(platformId);
        mappDeviceBean.setLastTime(Instant.now());
        deviceManagementMapper.insertDeviceInfo(mappDeviceBean);
    }

    /**
     * 控制点 -- 租户下所有小程序（包含自研+第三方）的设备数量控制
     *
     * @param tenantId 宿主应用的Id
     * @param deviceId 设备Id
     * @param platformId 平台
     */
    private void checkDeviceCountExceed(String tenantId, String deviceId, String platformId) {
        List<TenantDeviceInfo> tenantDeviceInfos = deviceManagementMapper.queryDeviceList(tenantId, null, null);
        long usedCount = tenantDeviceInfos.stream()
                .map(item -> item.getDeviceId() + item.getPlatform())
                .distinct()
                .count();
        long countLimit = deviceLimit;
        if (usedCount > countLimit) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.DEVICE_CONTROL, "ZEKUN.DEVICE.EXCEED"));
        }
        List<TenantDeviceInfo> tenantDeviceInfoList = deviceManagementMapper.queryDeviceList(tenantId, deviceId, platformId);
        if (usedCount == countLimit && CollectionUtils.isEmpty(tenantDeviceInfoList)) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.DEVICE_CONTROL, "ZEKUN.DEVICE.EXCEED"));
        }
    }

    /**
     * 查询小程序版本包信息（复用查询所有已上线小程序版本包的接口）
     *
     * @param mappVersionId 小程序版本id
     * @return ZekunResult 线上版本信息
     * @since 2023-10-17
     */
    private ZekunResult<List<MiniAppPackage>> queryPackage(String mappVersionId) {
        log.debug("Start to query packages, mappVersionIds: {}", mappVersionId);
        List<MiniAppPackage> packageList = packageDao.queryPkgByVersionId(mappVersionId);
        // 不存在包信息
        if (packageList == null || packageList.size() == 0) {
            log.error("The miniapp has no package!");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 筛选主包
        List<MiniAppPackage> mainPackageInfoList = packageList.stream()
                .filter(item -> item.getFileType() == ZekunConst.FILE_TYPE_PRIMARY)
                .map(this::assemblyPackageUrl)
                .collect(Collectors.toList());
        // 同一版本存在多个主包，数据库脏了
        if (mainPackageInfoList.size() > 1) {
            log.error("The miniapp has more than one packages!");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        return ZekunResultBuilder.successWithData(mainPackageInfoList, ZekunResultType.SUCCESS);
    }

    /**
     * 宿主应用为商用类型，查询小程序线上版本
     *
     * @param mappId 小程序id
     * @return ZekunResult 线上版本信息
     * @since 2023-10-17
     */
    private ZekunResult<VersionInfo> queryOnlineVersion(String mappId) {
        log.debug("Start to query online version, mappId {}", mappId);
        List<String> mappIds = new ArrayList<>();
        mappIds.add(mappId);
        // 查询小程序线上版本信息（复用查询所有已上线小程序版本的接口）
        List<VersionInfo> releaseVersions = versionManagementMapper.queryReleaseVersions(mappIds);
        // 小程序已下线
        if (releaseVersions == null || releaseVersions.size() == 0) {
            log.error("The miniapp {} has been offline!", mappId);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 存在多个线上版本，数据库脏了
        if (releaseVersions.size() > 1) {
            log.error("There are more than one released versions!");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        VersionInfo latestVersion = releaseVersions.get(0);
        return ZekunResultBuilder.successWithData(latestVersion, ZekunResultType.SUCCESS);
    }

    /**
     * 宿主应用为测试类型，查询小程序测试版本，如果没有测试版本则返回线上版本
     *
     * @param mappId 小程序id
     * @param thirdPartyId 三方id
     * @return ZekunResult 线上版本信息
     * @since 2023-10-17
     */
    private ZekunResult<VersionInfo> queryTestVersion(String mappId, String thirdPartyId) {
        log.debug("Start to query test version, mappId {},thirdPartyId {}", mappId, thirdPartyId);
        HostAppWithPlatform hostAppWithPlatform = hostAppMapper.queryHostAppBundleByThirdPartyId(thirdPartyId);
        String hostAppId = "";
        if (hostAppWithPlatform != null) {
            hostAppId = hostAppWithPlatform.getHostAppId();
        }
        List<String> mappIds = new ArrayList<>();
        mappIds.add(mappId);
        List<String> testVersionIds = hostAppMapper.queryTestVersionByHost(hostAppId, mappIds);
        // 存在已关联的测试版本
        if (!CollectionUtils.isEmpty(testVersionIds)) {
            VersionInfo versionInfo = versionManagementMapper.queryVersionByVersionIdList(testVersionIds).get(0);
            return ZekunResultBuilder.successWithData(versionInfo, ZekunResultType.SUCCESS);
        }
        return ZekunResultBuilder.failed(ZekunResultType.FAIL);
    }

    /**
     * 查询宿主应用是否为测试类型
     *
     * @param thirdPartyId 三方id
     * @return boolean 测试类型宿主应用返回true
     * @since 2023-10-17
     */
    private boolean isTestHostApp(String thirdPartyId) {
        HostAppBean hostAppBean = queryHostAppByThirdPartyId(thirdPartyId);
        if (hostAppBean != null) {
            return hostAppBean.getHostAppType().equals(HostAppType.TEST.toString());
        }
        return false;
    }

    private HostAppBean queryHostAppByThirdPartyId(String thirdPartyId) {
        log.debug("Start to check host app type, thirdPartyId: {}", thirdPartyId);
        HostAppWithPlatform hostAppWithPlatform = hostAppMapper.queryHostAppBundleByThirdPartyId(thirdPartyId);
        List<HostAppBean> hostAppBeans = new ArrayList<>();
        if (hostAppWithPlatform != null) {
            String hostAppId = hostAppWithPlatform.getHostAppId();
            List<String> hostAppIds = new ArrayList<>();
            hostAppIds.add(hostAppId);
            hostAppBeans = hostAppMapper.findById(hostAppIds, null);
        }
        if (!CollectionUtils.isEmpty(hostAppBeans)) {
            return hostAppBeans.get(0);
        }
        log.error("This hostApp does not exist!");
        return null;
    }

    /**
     * 过滤废弃的小程序
     *
     * @param miniAppInfo 小程序列表
     * @return 有效及禁用的小程序
     */
    List<MiniAppInfo> filterDeprecatedApp(List<MiniAppInfo> miniAppInfo) {
        return miniAppInfo.stream()
                .filter(item -> !AppStatus.DEPRECATED.equals(item.getStatus()))
                .collect(Collectors.toList());
    }

    /**
     * 扫描二维码获取体验版本
     *
     * @param request 请求体
     * @return 体验版本
     * @since 2022-4-8
     */
    @Override
    public ReleaseAppInfo queryTrialApp(TrialAppRequest request) {
        ReleaseAppInfo trialVersionApp = new ReleaseAppInfo();
        List<String> mappIds = new ArrayList<>();
        mappIds.add(request.getMappId());
        MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
        request.setMappName(ESAPI.encoder().encodeForSQL(codec, request.getMappName()));

        // 1、获取小程序基本信息
        List<MiniAppInfo> mappList = appCenterService.queryAppListWithGettingUrl(mappIds, request);
        // 小程序不存在
        if (CollectionUtils.isEmpty(mappList)) {
            log.info("The miniapp does not exist!");
            return trialVersionApp;
        }

        trialVersionApp.fillMiniAppInfo(mappList.get(0));
        // 2、查询小程序体验版本
        List<String> mappVersionIds = versionManagementMapper.queryTrialVersionById(request.getMappId(),
                request.getVersion());
        // 小程序无体验版本
        if (CollectionUtils.isEmpty(mappVersionIds)) {
            log.info("This version is not a trial version");
            return trialVersionApp;
        }
        // 存在多个体验版本，数据库脏了
        if (mappVersionIds.size() > 1) {
            log.error("More than one trial version");
            return trialVersionApp;
        }
        trialVersionApp.setVersion(request.getVersion());
        // 3、查询小程序线上版本包信息（复用查询所有已上线小程序版本包的接口）
        List<MiniAppPackage> packageList = packageDao.queryPackages(mappVersionIds);
        // 不存在包信息
        if (packageList == null || packageList.size() == 0) {
            log.error("The miniapp has no package!");
            return trialVersionApp;
        }
        // 筛选主包
        List<MiniAppPackage> mainPackageInfoList = packageList.stream()
                .filter(item -> item.getFileType() == ZekunConst.FILE_TYPE_PRIMARY)
                .map(this::assemblyPackageUrl)
                .collect(Collectors.toList());
        // 同一版本存在多个包，数据库脏了
        if (mainPackageInfoList.size() > 1) {
            log.error("The miniapp has more than one package!");
            return trialVersionApp;
        }
        trialVersionApp.setPackageInfo(mainPackageInfoList.get(0));
        return trialVersionApp;
    }

    /**
     * 查询小程序子包信息
     *
     * @param request 请求体
     * @return 小程序子包信息
     * @since 2022-4-13
     */
    @Override
    public ReleaseAppInfo querySubPkg(SubPackageRequest request) {
        ReleaseAppInfo subPackageInfo = new ReleaseAppInfo();
        // 查包
        MiniAppPackage miniAppPackage = packageDao.querySubPkgByVersionId(request.getMappVersionId(),
                request.getRoot());
        if (miniAppPackage == null) {
            log.info("The miniapp has no subPackage");
            return subPackageInfo;
        }
        // 查小程序
        List<String> mappIds = new ArrayList<>();
        mappIds.add(miniAppPackage.getMappId());
        List<MiniAppInfo> miniAppInfos = appCenterService.queryAppListWithGettingUrl(mappIds, null);
        if (CollectionUtils.isEmpty(miniAppInfos)) {
            log.error("The miniapp does not exist!");
            return subPackageInfo;
        }
        subPackageInfo.fillMiniAppInfo(miniAppInfos.get(0));
        subPackageInfo.setPackageInfo(this.assemblyPackageUrl(miniAppPackage));
        return subPackageInfo;
    }

    /**
     * 查询小程序的白名单列表
     *
     * @param appId 小程序id
     * @return 小程序白名单
     */
    @Override
    public String queryAppWhiteList(String appId) {
        return appCenterService.queryAppWhiteList(appId);
    }

    /**
     * 拼接小程序包中的URL
     *
     * @param appPackage 小程序包
     * @return 小程序包
     */
    @Override
    public MiniAppPackage assemblyPackageUrl(MiniAppPackage appPackage) {
        String objectUrl = storageService.assemblyAddress(appPackage.getStorageInfo().getMappObjectKey());
        appPackage.setFilePath(objectUrl);
        appPackage.getStorageInfo().setObjectUrl(objectUrl);
        return appPackage;
    }

    /**
     * 对于需要操作的体验版小程序，检查是否为非法三方ID
     *
     * @param mappId 小程序ID
     * @param thirdPartyId 三方ID
     * @param version 版本
     */
    @Override
    public void checkThirdPartyIdForTrial(String mappId, String thirdPartyId, String version) {
        String hostAppId = hostAppMapper.queryHostAppBundleByThirdPartyId(thirdPartyId).getHostAppId();
        String mappVersionId = versionManagementMapper.queryTrialByMappAndHostApp(mappId, hostAppId, version);
        if (StringUtils.isEmpty(mappVersionId)) {
            log.error("The third-party id has no permission to operate the trial mini program.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.THIRD_PARTY_ID.ILLEGAL"));
        }
    }

    /**
     * 对于需要操作的小程序，检查是否为非法三方ID
     *
     * @param mappId 小程序ID
     * @param thirdPartyId 三方ID
     */
    @Override
    public void checkThirdPartyIdValid(String mappId, String thirdPartyId) {
        List<String> mappIds = new ArrayList<>();
        if (mappId != null) {
            mappIds.add(mappId);
        }
        List<String> filteredMappIds = appCenterMapper.filterByThirdPartyId(mappIds, thirdPartyId);
        if (CollectionUtils.isEmpty(filteredMappIds)) {
            log.error("The third-party id has no permission to operate the specified mini program.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.THIRD_PARTY_ID.ILLEGAL"));
        }
    }

    /**
     * 校验签名信息，包括小程序版本信息正确，以及有效期
     *
     * @param request 体验版本请求
     * @return 签名信息校验结果，null表校验通过
     */
    @Override
    public void checkTrialSign(TrialAppRequest request) {
        SignInfo signInfo = new SignInfo(request.getSign());
        signInfo.checkParams(request, redisCacheManager, trialExpires);
    }

    @Override
    public VersionInfo getVersionInfo(String mappId, String thirdPartyId) {
        ZekunResult queryOnlineVersionRes = queryOnlineVersion(mappId);
        ZekunResult queryTestVersionRes = queryTestVersion(mappId, thirdPartyId);
        VersionInfo versionInfo;

        // 宿主应用为测试类型且小程序有与之关联的测试版本
        if (isTestHostApp(thirdPartyId) && queryTestVersionRes.getType() == ZekunResultType.SUCCESS) {
            // 返回测试版本
            versionInfo = (VersionInfo) queryTestVersionRes.getData();
        } else {
            // 返回线上版本
            if (queryOnlineVersionRes.getType() != ZekunResultType.SUCCESS) {
                return null;
            }
            versionInfo = (VersionInfo) queryOnlineVersionRes.getData();
        }
        return versionInfo;
    }

    @Override
    public void checkVersionAppRequest(VersionAppRequest request) {
        SignInfo signInfo = new SignInfo(request.getSign());
        signInfo.checkParams(request, redisCacheManager);
        if (StringUtils.isNotEmpty(signInfo.getId())) {
            qrCodeService.checkQrCodeMatchRequestType(signInfo.getId(), request.getQrCodeType().getCode());
        }
    }

    @Override
    public MiniAppInfoWithoutHost queryAppVersion(VersionAppRequest request, SdkHeaderRequest sdkHeaderRequest) {
        String mappId = request.getMappId();
        String version = request.getVersion();
        List<MiniAppInfo> miniAppInfos = appCenterService.getMiniAppInfos(Collections.singletonList(mappId));
        if (CollectionUtils.isEmpty(miniAppInfos)) {
            return null;
        }

        MiniAppInfoWithoutHost miniAppInfoWithoutHost = new MiniAppInfoWithoutHost();
        BeanUtils.copyProperties(miniAppInfos.get(0), miniAppInfoWithoutHost);
        VersionInfo versionInfo;
        if (QrCodeType.MAPP_CODE.equals(request.getQrCodeType())) {
            versionInfo = getVersionInfo(mappId, sdkHeaderRequest.getThirdPartyId());
        } else if (QrCodeType.TRIAL_CODE.equals(request.getQrCodeType())) {
            this.checkThirdPartyIdForTrial(request.getMappId(), sdkHeaderRequest.getThirdPartyId(), request.getVersion());
            versionInfo = versionManagementMapper.queryVersion(ZekunContext.getTenantId(), mappId, version);
        } else {
            versionInfo = versionManagementMapper.queryVersion(ZekunContext.getTenantId(), mappId, version);
            if (versionInfo != null) {
                qrCodeService.checkVersionStatusMatchCodeType(versionInfo.getVersionStatus(), request.getQrCodeType());
            }
        }

        if (versionInfo == null) {
            return miniAppInfoWithoutHost;
        }
        return getMiniAppInfoWithoutHost(mappId, sdkHeaderRequest, versionInfo, miniAppInfoWithoutHost);
    }
}
