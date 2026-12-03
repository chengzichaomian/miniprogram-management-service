/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.file.FileUploader;
import com.zekun.common.locale.MessageUtils;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.pagedata.PageHelp;
import com.zekun.common.pagedata.Pagination;
import com.zekun.common.pagedata.StringUtil;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.MiniApp;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.hostapp.AssociateHostAppRequest;
import com.zekun.server.bean.hostapp.BundleInfoRequest;
import com.zekun.server.bean.hostapp.CreateHostAppRequest;
import com.zekun.server.bean.hostapp.DeleteHostAppRequest;
import com.zekun.server.bean.hostapp.HostAppAssociationInfo;
import com.zekun.server.bean.hostapp.HostAppBean;
import com.zekun.server.bean.hostapp.HostAppBundleInfo;
import com.zekun.server.bean.hostapp.HostAppInfo;
import com.zekun.server.bean.hostapp.HostAppInfoWithoutBundle;
import com.zekun.server.bean.hostapp.HostAppWithMappId;
import com.zekun.server.bean.hostapp.HostAppWithMappName;
import com.zekun.server.bean.hostapp.QueryHostAppRequest;
import com.zekun.server.bean.hostapp.UpdateBundleInfoRequest;
import com.zekun.server.enums.BundleStatus;
import com.zekun.server.enums.HostAppStatus;
import com.zekun.server.enums.HostAppType;
import com.zekun.server.enums.Platform;
import com.zekun.server.mapper.AppCenterMapper;
import com.zekun.server.mapper.HostAppMapper;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.HostAppManagementService;

import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.utils.FileUtil;
import com.zekun.common.utils.crypto.hmac.HmacSignUtil;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import static com.zekun.common.consts.ZekunConst.SEMICOLON;

/**
 * 宿主应用对应的管理相关业务实现
 *
 * @since 2023-06-08
 */
@Slf4j
@Service
@ProcessLog
public class HostAppManagementServiceImpl implements HostAppManagementService {
    private static final String DUPLICATE_HOSTAPPNANE_VALIDATE = "ZEKUN.VALIDATOR.DUPLICATE_HOSTAPPNANE_VALIDATOR";

    private static final String UPDATE_FORBIDDEN_VALIDATE = "ZEKUN.VALIDATOR.UPDATE_HOSTAPPNANE_FORBIDDEN_VALIDATOR";

    private static final String DUPLICATE_BUNDLEID_VALIDATE = "ZEKUN.VALIDATOR.DUPLICATE_BUNDLEID_VALIDATOR";

    private static final String EXIST_MORE_BUNDLEINFO_VALIDATE
            = "ZEKUN.VALIDATOR.DUPLICATE_BUNDLE_ON_SAME_PLATFORM_VALIDATOR";

    @Autowired
    private HostAppMapper hostAppMapper;

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private AppCenterMapper appCenterMapper;

    @Autowired
    private StorageService storageService;

    @Autowired
    private AppCenterService appCenterService;

    @Value("${zekun.upload.storage.rootPath:/tmp}")
    private String rootPath;

    /**
     * 第三方接入凭证的签名密钥，由部署侧注入。
     */
    @Value("${zekun.thirdPartySign.secret:zekun-default-sign-secret}")
    private String thirdPartySignSecret;

    @Override
    @Transactional(timeout = 10)
    public ZekunResult createHostApp(HttpServletRequest request) {
        // 增加权限检查，站点和登录租户不同租户则无操作权限
        checkSiteWithTenantId();
        if (request == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 文件处理
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);

        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 校验新增的bundle是否已存在
        checkExistedBundle(srcReq);
        StorageInfo storageInfo;
        String hostAppId = MiniAppUtils.getUUID();
        CreateHostAppRequest hostAppBean = new CreateHostAppRequest();
        try {
            storageInfo = uploadLogo(srcReq, hostAppId);
            if (storageInfo == null) {
                log.error("Failed to upload logo file.");
                return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
            }
            hostAppBean.setStorageInfo(storageInfo);
        } catch (IOException ex) {
            log.error("Failed to upload logo file.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
        }
        hostAppBean.setEnterpriseName(srcReq.getParameter("enterpriseName"));
        hostAppBean.setHostAppName(srcReq.getParameter("hostAppName"));
        hostAppBean.setHostAppDesc(srcReq.getParameter("hostAppDesc"));
        hostAppBean.setHostAppType(srcReq.getParameter("hostAppType"));
        hostAppBean.setHostAppId(hostAppId);
        // step2：记录信息
        try {
            createHostApp(hostAppBean);
            // 当前租户和自己创建的宿主应用天生绑定关联
            associateHostApp(hostAppId);
            ZekunResult createBundleResult = createHostAppBundles(srcReq, hostAppId);
            if (createBundleResult.getType() != ZekunResultType.SUCCESS) {
                return createBundleResult;
            }
        } catch (ZekunRuntimeException ma) {
            // 失败删除文件
            List<String> objectKeys = new ArrayList<>();
            objectKeys.add(storageInfo.getMappObjectKey());
            List<String> storageIds = new ArrayList<>();
            storageIds.add(storageInfo.getMappStorageId());
            appCenterService.deleteStorageFiles(objectKeys);
            storageService.deleteById(storageIds);
            hostAppMapper.deleteHostApp(hostAppId);
            return ma.getResult();
        }
        return ZekunResultBuilder.successWithData(hostAppId, ZekunResultType.SUCCESS);
    }

    /**
     * 创建bundle信息
     *
     * @param srcReq UploadRequestAdapter
     * @param hostAppId 宿主应用id
     * @return ZekunResult
     */
    @Transactional(timeout = 10)
    public ZekunResult createHostAppBundles(UploadRequestAdapter srcReq, String hostAppId) {
        String iosBundleId = srcReq.getParameter("iosBundleId");
        if (!StringUtils.isEmpty(iosBundleId)) {
            ZekunResult iosResult = this.createHostAppBundle(iosBundleId, Platform.IOS.toString(), hostAppId);
            if (iosResult.getType() != ZekunResultType.SUCCESS) {
                return iosResult;
            }
        }
        String androidBundleId = srcReq.getParameter("androidBundleId");
        if (!StringUtils.isEmpty(androidBundleId)) {
            ZekunResult androidResult = this.createHostAppBundle(androidBundleId, Platform.Android.toString(),
                    hostAppId);
            if (androidResult.getType() != ZekunResultType.SUCCESS) {
                return androidResult;
            }
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 检查登录租户是否有权限操作宿主应用，登录租户和站点租户相同则有操作权限
     */
    public void checkSiteWithTenantId() {
        String siteId = ZekunContext.getSiteId();
        String siteTenantId = hostAppMapper.querySiteInfo(siteId);
        String tenantId = ZekunContext.getTenantId();
        if (StringUtil.isEmpty(siteTenantId)) {
            log.error("The tenant of the site is empty.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, MessageUtils.message("ZEKUN.AUTH.FAILED")));
        }
        if (!siteTenantId.equals(tenantId)) {
            log.error("The site and the current login account are not the same tenant.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, MessageUtils.message("ZEKUN.AUTH.FAILED")));
        }
    }

    private void checkExistedBundle(UploadRequestAdapter srcReq) {
        String iosBundleId = srcReq.getParameter("iosBundleId");
        String androidBundleId = srcReq.getParameter("androidBundleId");
        if (isExistHostAppBundle(iosBundleId, Platform.IOS.toString(), null)) {
            log.error("ios bundleId already exists!");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    MessageUtils.message(DUPLICATE_BUNDLEID_VALIDATE, Platform.IOS.toString())));
        }
        if (isExistHostAppBundle(androidBundleId, Platform.Android.toString(), null)) {
            log.error("android bundleId already exists!");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    MessageUtils.message(DUPLICATE_BUNDLEID_VALIDATE, Platform.Android.toString())));
        }
    }

    /**
     * 创建宿主的bundle
     *
     * @param bundleId bundleId
     * @param platform 平台类型
     * @param hostAppId 宿主ID
     * @return 成功或失败
     */
    @Transactional(timeout = 10)
    public ZekunResult createHostAppBundle(String bundleId, String platform, String hostAppId) {
        BundleInfoRequest bundleInfoRequest = new BundleInfoRequest();
        bundleInfoRequest.setBundleId(bundleId);
        bundleInfoRequest.setPlatform(platform);
        bundleInfoRequest.setHostAppId(hostAppId);
        ZekunResult result = this.createHostAppBundle(bundleInfoRequest);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private void associateHostApp(String hostAppId) {
        List<String> hostAppIds = new ArrayList<>();
        hostAppIds.add(hostAppId);
        AssociateHostAppRequest associateHostAppRequest = new AssociateHostAppRequest();
        associateHostAppRequest.setHostAppIds(hostAppIds);
        associateHosts(associateHostAppRequest);
    }

    /**
     * 创建宿主应用
     *
     * @param hostAppBean 宿主信息
     * @return 宿主Id
     */
    @Transactional(timeout = 10)
    public String createHostApp(CreateHostAppRequest hostAppBean) {
        // 宿主名称全局唯一
        checkConflictByName(hostAppBean.getHostAppName());
        String hostAppId = hostAppBean.getHostAppId();
        String storageId = hostAppBean.getStorageInfo().getMappStorageId();
        HostAppBean hostAppInfo = new HostAppBean();
        hostAppInfo.setHostAppId(hostAppId);
        hostAppInfo.setEnterpriseName(hostAppBean.getEnterpriseName());
        hostAppInfo.setHostAppDesc(hostAppBean.getHostAppDesc());
        hostAppInfo.setHostAppType(hostAppBean.getHostAppType());
        hostAppInfo.setHostAppStorageId(storageId);
        hostAppInfo.setHostAppName(hostAppBean.getHostAppName());
        hostAppInfo.setTenantId(ZekunContext.getTenantId());
        hostAppInfo.setStatus(HostAppStatus.ACTIVE);
        hostAppInfo.setCreateTime(Instant.now());
        hostAppInfo.setSiteId(ZekunContext.getSiteId());
        // 插入小程序数据
        hostAppMapper.insertHostApp(hostAppInfo);
        // 插入storage表
        List<StorageInfo> storageInfos = new ArrayList<>();
        storageInfos.add(hostAppBean.getStorageInfo());
        storageService.insert(storageInfos);
        return hostAppId;
    }

    /**
     * 上传logo文件
     *
     * @param request UploadRequestAdapter
     * @param hostAppId 宿主应用Id
     * @return StorageInfo
     * @throws IOException IO异常
     */
    private StorageInfo uploadLogo(UploadRequestAdapter request, String hostAppId) throws IOException {
        // 没有图片要上传
        if (request.getMultipartFiles().length == 0) {
            return null;
        }
        UploadedFile file = request.getMultipartFiles()[0];
        FileUploader.of(file, file.getFilename()).checkImg(Arrays.asList("jpg", "png", "jpeg"));
        // 上传图片
        String subDir = hostAppId + ZekunConst.PATH_SEPARATOR + ZekunConst.LOGO_DIR;
        return storageService.upload(FileUtil.multiFileToTmpFile(file, rootPath), subDir);
    }

    private void checkConflictByName(String name) {
        if (hostAppMapper.findByName(name) != null) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, DUPLICATE_HOSTAPPNANE_VALIDATE));
        }
    }

    /**
     * 更新宿主信息
     *
     * @param request the update host app request
     * @return 更新宿主应用信息和bundle信息成功或失败
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult updateHostApp(HttpServletRequest request) {
        checkSiteWithTenantId();
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null) {
            log.error("The request parameter of updateHostApp is null");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        String hostAppId = srcReq.getParameter("hostAppId");
        checkRightForUpdate(hostAppId);
        CreateHostAppRequest bundleRequest = createBundleParam(srcReq, hostAppId);
        // 校验待更新的bundleInfo是否已存在或有脏数据
        checkUpdatedBundles(bundleRequest);
        // step1:上传logo
        StorageInfo storageInfo;
        try {
            storageInfo = uploadLogo(srcReq, hostAppId);
            if (srcReq.getMultipartFiles().length != 0 && storageInfo == null) {
                return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
            }
        } catch (IOException ex) {
            log.error("Failed to upload logo file.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
        }
        HostAppBean existHostApp = setExitHostApp(srcReq);
        String objectKey;
        try {
            // 更新宿主信息
            String hostAppName = request.getParameter("hostAppName");
            objectKey = updateHostApp(existHostApp, storageInfo, hostAppName);
            // 更新bundle信息
            ZekunResult updateHostAppBundleRes = updateHostAppBundles(bundleRequest);
            if (updateHostAppBundleRes.getType() != ZekunResultType.SUCCESS) {
                return updateHostAppBundleRes;
            }
            if (!StringUtils.isEmpty(objectKey)) {
                deleteStorageInfo(objectKey);
                return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
            }
        } catch (ZekunRuntimeException ma) {
            log.error("Failed to update hostapp information.");
            // 异常删除
            if (storageInfo != null) {
                deleteStorageInfo(storageInfo.getMappObjectKey());
            }
            return ma.getResult();
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private HostAppBean setExitHostApp(UploadRequestAdapter srcReq) {
        String hostAppId = srcReq.getParameter("hostAppId");
        List<HostAppBean> hostAppBeanList = hostAppMapper.queryHostAppBySiteId(Arrays.asList(hostAppId),
                ZekunContext.getSiteId());
        if (CollectionUtils.isEmpty(hostAppBeanList)) {
            log.error("The host app is not exist in db.");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.HOST_APP.NOT.EXIST"));
        }
        HostAppBean existHostApp = hostAppBeanList.get(0);
        existHostApp.setEnterpriseName(srcReq.getParameter("enterpriseName"));
        existHostApp.setHostAppId(hostAppId);
        checkHostAppType(srcReq, existHostApp);
        if (StringUtils.isNotEmpty(srcReq.getParameter("hostAppDesc"))) {
            existHostApp.setHostAppDesc(srcReq.getParameter("hostAppDesc"));
        }
        if (StringUtils.isNotEmpty(srcReq.getParameter("status"))) {
            existHostApp.setStatus(HostAppStatus.valueOf(srcReq.getParameter("status")));
        }
        return existHostApp;
    }

    private void checkHostAppType(UploadRequestAdapter srcReq, HostAppBean existHostApp) {
        String hostAppTypeReq = srcReq.getParameter("hostAppType");
        List<String> testVersionIdList = hostAppMapper.queryTestVersionByHost(existHostApp.getHostAppId(), null);
        // 宿主原本为测试类型
        if (existHostApp.getHostAppType().equals(HostAppType.TEST.toString()) && hostAppTypeReq.equals(
                HostAppType.BUSINESS.toString()) && !CollectionUtils.isEmpty(testVersionIdList)) {
            List<MiniAppInfo> miniAppInfos = versionManagementMapper.queryMappByVersionIds(testVersionIdList);
            List<String> mappNameList = new ArrayList<>(miniAppInfos.size());
            if (!CollectionUtils.isEmpty(miniAppInfos)) {
                mappNameList = miniAppInfos.stream().map(MiniApp::getMappName).collect(Collectors.toList());
            }
            log.error("There exists test mini program associated with this host app, mini program name: {}",
                mappNameList);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                MessageUtils.message("ZEKUN.UPDATE.HOST.TYPE.FAIL.BY.TEST", mappNameList.toString())));
        }

        List<String> trialVersionIdList = hostAppMapper.queryTrialVersionByHost(existHostApp.getHostAppId(), null);
        // 宿主原本为商用类型
        if (existHostApp.getHostAppType().equals(HostAppType.BUSINESS.toString()) && hostAppTypeReq.equals(
                HostAppType.TEST.toString()) && !CollectionUtils.isEmpty(trialVersionIdList)) {
            List<MiniAppInfo> miniAppInfos = versionManagementMapper.queryMappByVersionIds(trialVersionIdList);
            List<String> mappNameList = new ArrayList<>(miniAppInfos.size());
            if (!CollectionUtils.isEmpty(miniAppInfos)) {
                mappNameList = miniAppInfos.stream().map(MiniApp::getMappName).collect(Collectors.toList());
            }
            log.error("There exists trial mini program associated with this host app, not allow to update host app type. mini program name: {}",
                    mappNameList);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    MessageUtils.message("ZEKUN.UPDATE.HOST.TYPE.FAIL.BY.TRIAL", mappNameList.toString())));
        }

        existHostApp.setHostAppType(hostAppTypeReq);
    }

    private void checkRightForUpdate(String hostAppId) {
        String tenantId = ZekunContext.getTenantId();
        int appCount = hostAppMapper.getHostAppCount(hostAppId, tenantId);
        if (appCount != 1) {
            throw new ZekunRuntimeException(
                ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, UPDATE_FORBIDDEN_VALIDATE));
        }
    }

    private CreateHostAppRequest createBundleParam(UploadRequestAdapter srcReq, String hostAppId) {
        String iosBundleId = srcReq.getParameter("iosBundleId");
        String androidBundleId = srcReq.getParameter("androidBundleId");
        CreateHostAppRequest createHostAppRequest = new CreateHostAppRequest();
        List<HostAppBundleInfo> iosBundleInfo = hostAppMapper.queryBundleByHostAppIdPlatform(hostAppId,
                Platform.IOS.toString());
        List<HostAppBundleInfo> androidBundleInfo = hostAppMapper.queryBundleByHostAppIdPlatform(hostAppId,
                Platform.Android.toString());
        createHostAppRequest.setAndroidBundleId(androidBundleId);
        createHostAppRequest.setIosBundleId(iosBundleId);
        createHostAppRequest.setAndroidBundleInfo(androidBundleInfo);
        createHostAppRequest.setIosBundleInfo(iosBundleInfo);
        createHostAppRequest.setHostAppId(hostAppId);
        return createHostAppRequest;
    }

    private void deleteStorageInfo(String objectKey) {
        List<String> objectKeys = new ArrayList<>();
        objectKeys.add(objectKey);
        appCenterService.deleteStorageFiles(objectKeys);
    }

    private void checkUpdatedBundles(CreateHostAppRequest request) {
        String hostAppId = request.getHostAppId();
        if (request.getAndroidBundleInfo().size() > 1 || request.getIosBundleInfo().size() > 1) {
            // 数据库有脏数据
            log.error("This host app exit more than 1 bundleInfo on the same platform!");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, EXIST_MORE_BUNDLEINFO_VALIDATE));
        } else {
            // bundleId 平台下全局唯一
            if (isExistHostAppBundle(request.getAndroidBundleId(), Platform.Android.toString(), hostAppId)) {
                log.error("Android bundleId already exists!");
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                        MessageUtils.message(DUPLICATE_BUNDLEID_VALIDATE, Platform.Android.toString())));
            }
            if (isExistHostAppBundle(request.getIosBundleId(), Platform.IOS.toString(), hostAppId)) {
                log.error("IOS bundleId already exists!");
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                        MessageUtils.message(DUPLICATE_BUNDLEID_VALIDATE, Platform.IOS.toString())));
            }
        }
    }

    /**
     * 更新或创建bundle
     *
     * @param request CreateHostAppRequest
     * @return ZekunResult
     */
    @Transactional(timeout = 10)
    public ZekunResult updateHostAppBundles(CreateHostAppRequest request) {
        String iosBundleId = request.getIosBundleId();
        String hostAppId = request.getHostAppId();
        if (!StringUtils.isEmpty(iosBundleId)) {
            ZekunResult iosResult = this.updateHostAppBundle(iosBundleId, Platform.IOS.toString(), hostAppId,
                    request.getIosBundleInfo());
            if (iosResult.getType() != ZekunResultType.SUCCESS) {
                return iosResult;
            }
        }
        String androidBundleId = request.getAndroidBundleId();
        if (!StringUtils.isEmpty(androidBundleId)) {
            ZekunResult androidResult = this.updateHostAppBundle(androidBundleId, Platform.Android.toString(),
                    hostAppId, request.getAndroidBundleInfo());
            if (androidResult.getType() != ZekunResultType.SUCCESS) {
                return androidResult;
            }
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 更新宿主应用的bundle信息
     *
     * @param bundleId bundleId
     * @param platform 平台类型
     * @param hostAppId 宿主应用Id
     * @param existBundleInfo 原有宿主bundle信息
     * @return 更新宿主bundleInfo  成功或失败
     */
    @Transactional(timeout = 10)
    public ZekunResult updateHostAppBundle(String bundleId, String platform, String hostAppId,
            List<HostAppBundleInfo> existBundleInfo) {
        BundleInfoRequest newBundleInfo = new BundleInfoRequest();
        newBundleInfo.setBundleId(bundleId);
        newBundleInfo.setHostAppId(hostAppId);
        newBundleInfo.setPlatform(platform);
        ZekunResult result = this.updateBundleByPlatform(newBundleInfo, existBundleInfo);
        if (result.getType() != ZekunResultType.SUCCESS) {
            return result;
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 更新宿主信息，包含hostapp和storageinfo
     *
     * @param existHostApp 待更新宿主应用信息
     * @param storageInfo 待更新宿主存储信息
     * @param hostAppName 宿主名称
     * @return 返回旧的存储key或空串
     */
    public String updateHostApp(HostAppBean existHostApp, StorageInfo storageInfo, String hostAppName) {
        // 宿主名称唯一
        if (hostAppName != null && !hostAppName.equals(existHostApp.getHostAppName())) {
            checkConflictByName(hostAppName);
            existHostApp.setHostAppName(hostAppName);
        }
        Instant now = Instant.now();
        HostAppBean updateHostAppInfo = new HostAppBean();
        BeanUtils.copyProperties(existHostApp, updateHostAppInfo);
        updateHostAppInfo.setModifyTime(now);
        updateHostAppInfo.setStatusTime(now);
        updateHostAppInfo.setSiteId(ZekunContext.getSiteId());
        hostAppMapper.updateHostApp(updateHostAppInfo);
        if (storageInfo != null && storageInfo.getMappObjectKey() != null) {
            StorageInfo hostAppstorageInfo = storageService.queryById(existHostApp.getHostAppStorageId());
            // 存储新的logo,保留旧的storageId
            storageInfo.setMappStorageId(existHostApp.getHostAppStorageId());
            storageService.update(storageInfo);
            return hostAppstorageInfo.getMappObjectKey();
        }
        return "";
    }

    /**
     * 根据平台更新bundle
     *
     * @param request BundleInfoRequest
     * @param bundleInfosWithPlatform bundle信息列表
     * @return ZekunResult
     */
    @Transactional(timeout = 10)
    public ZekunResult updateBundleByPlatform(BundleInfoRequest request,
        List<HostAppBundleInfo> bundleInfosWithPlatform) {
        // 有对应平台的Bundle信息则更新
        UpdateBundleInfoRequest updateBundleInfoRequest = new UpdateBundleInfoRequest();
        updateBundleInfoRequest.setBundleId(request.getBundleId());
        updateBundleInfoRequest.setHostAppId(request.getHostAppId());
        updateBundleInfoRequest.setPlatform(request.getPlatform());
        // 若创建宿主应用时未创建bundle信息，则新建ID
        if (bundleInfosWithPlatform.size() == 0) {
            updateBundleInfoRequest.setId(MiniAppUtils.getUUID());
            ZekunResult result = this.createHostAppBundle(updateBundleInfoRequest);
            if (result.getType() != ZekunResultType.SUCCESS) {
                return result;
            }
        } else {
            updateBundleInfoRequest.setId(bundleInfosWithPlatform.get(0).getId());
            ZekunResult result = this.updateHostAppBundle(updateBundleInfoRequest);
            if (result.getType() != ZekunResultType.SUCCESS) {
                return result;
            }
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    @Override
    public ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppByName(QueryHostAppRequest request) {
        // 站点下的宿主应用，站点租户和登录租户同租存在操作权限，不同租则无操作权限
        checkSiteWithTenantId();
        return this.getHostAppListByTenant(request, ZekunContext.getTenantId());
    }

    @Override
    public ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppList(QueryHostAppRequest request) {
        return this.getHostAppListByTenant(request, null);
    }

    private ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppListByTenant(QueryHostAppRequest request,
            String tenantId) {
        int page = request.getPage();
        int pageSize = request.getPageSize();
        String siteId = ZekunContext.getSiteId();
        List<HostAppInfo> hostAppInfos = hostAppMapper.findByNameAndTenantId(request.getHostAppName(), tenantId,
                siteId);
        // 处理logo
        hostAppInfos.forEach(item -> {
            if (item.getStorageInfo() != null) {
                String objectUrl = storageService.assemblyAddress(item.getStorageInfo().getMappObjectKey());
                item.setHostAppLogo(objectUrl);
                item.getStorageInfo().setObjectUrl(objectUrl);
            }
        });

        Pagination pagination = new Pagination(page, pageSize, hostAppInfos.size());
        PageHelp pageHelp = new PageHelp();
        List<HostAppInfo> info = pageHelp.interceptPageListData(hostAppInfos, pagination);
        return ZekunResultBuilder.successWithData(new MiniAppResponse<>(info, pagination), ZekunResultType.SUCCESS);
    }

    /**
     * 创建bundleInfo 插入数据库
     *
     * @param bundleInfoRequest bundleInfo
     * @return 成功返回bundleInfo，失败返回错误信息
     */
    @Transactional(timeout = 10)
    public ZekunResult createHostAppBundle(BundleInfoRequest bundleInfoRequest) {
        String bundleId = bundleInfoRequest.getBundleId();
        HostAppBundleInfo bundleInfo = new HostAppBundleInfo();
        String id = MiniAppUtils.getUUID();
        bundleInfo.setId(id);
        bundleInfo.setBundleId(bundleId);
        bundleInfo.setPlatform(bundleInfoRequest.getPlatform());
        bundleInfo.setHostAppId(bundleInfoRequest.getHostAppId());

        // 生成 third-party-id 并拼接 HMAC 签名：
        // thirdPartyId = <uuid>;<hmac-sha256(uuid)>
        // 签名由服务端密钥生成、不下发到端侧，可防止第三方伪造或篡改凭证
        String mappThirdPartyId = MiniAppUtils.getUUID();
        String signature = HmacSignUtil.sign(thirdPartySignSecret, mappThirdPartyId);
        String thirdPartyId = mappThirdPartyId + SEMICOLON + signature;
        bundleInfo.setThirdPartyId(thirdPartyId);

        if (StringUtils.isEmpty(bundleInfoRequest.getStatus())) {
            bundleInfo.setStatus(BundleStatus.ENABLED.toString());
        } else {
            bundleInfo.setStatus(bundleInfoRequest.getStatus());
        }

        Instant instant = Instant.now();
        bundleInfo.setStatusTime(instant);
        bundleInfo.setCreateTime(instant);
        bundleInfo.setModifyTime(instant);

        hostAppMapper.insetHostAppBundle(bundleInfo);

        return ZekunResultBuilder.successWithData(bundleInfo, ZekunResultType.SUCCESS);
    }

    /**
     * 更新bundleInfo
     *
     * @param bundleInfoRequest bundleInfo
     * @return 成功或失败
     */
    @Transactional(timeout = 10)
    public ZekunResult updateHostAppBundle(UpdateBundleInfoRequest bundleInfoRequest) {
        // 更新bundle信息
        HostAppBundleInfo bundleInfo = new HostAppBundleInfo();
        bundleInfo.setId(bundleInfoRequest.getId());
        bundleInfo.setBundleId(bundleInfoRequest.getBundleId());
        bundleInfo.setPlatform(bundleInfoRequest.getPlatform());
        bundleInfo.setHostAppId(bundleInfoRequest.getHostAppId());
        bundleInfo.setStatus(bundleInfoRequest.getStatus());

        Instant instant = Instant.now();
        bundleInfo.setStatusTime(instant);
        bundleInfo.setModifyTime(instant);

        hostAppMapper.updateHostAppBundle(bundleInfo);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private boolean isExistHostAppBundle(String bundleId, String platform, String hostAppId) {
        if (!StringUtil.isEmpty(bundleId)) {
            int existCount = hostAppMapper.queryBundleCount(bundleId, platform, hostAppId);
            return existCount == 1;
        }
        return false;
    }

    @Override
    public ZekunResult associateHosts(AssociateHostAppRequest associateHostAppRequest) {
        List<String> hostAppIdList = associateHostAppRequest.getHostAppIds();

        Instant instant = Instant.now();
        List<HostAppAssociationInfo> associationInfoList = new ArrayList<>(hostAppIdList.size());
        for (String hostAppId : hostAppIdList) {
            HostAppAssociationInfo associationInfo = new HostAppAssociationInfo();
            associationInfo.setId(MiniAppUtils.getUUID());
            associationInfo.setTenantId(ZekunContext.getTenantId());
            associationInfo.setHostAppId(hostAppId);
            associationInfo.setCreateTime(instant);
            associationInfoList.add(associationInfo);
        }
        if (associationInfoList.size() > 0) {
            hostAppMapper.batchInsetHostAppAssociation(associationInfoList);
        }

        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    @Override
    public ZekunResult dissociateHosts(AssociateHostAppRequest associateHostAppRequest) {
        List<String> hostAppIdList = associateHostAppRequest.getHostAppIds();

        if (ZekunContext.getTenantId() == null) {
            return ZekunResultBuilder.successWithoutData(ZekunResultType.FAIL);
        }

        if (hostAppIdList.size() > 0) {
            hostAppMapper.deleteHostAppAssociation(hostAppIdList, ZekunContext.getTenantId());
        }

        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    @Override
    public ZekunResult<MiniAppResponse<HostAppInfo>> queryAssociatedHosts(QueryHostAppRequest request) {
        int page = request.getPage();
        int pageSize = request.getPageSize();
        List<HostAppInfo> hostAppInfos = hostAppMapper.queryAssociatedHosts(request.getHostAppName(),
                ZekunContext.getTenantId());

        Pagination pagination = new Pagination(page, pageSize, hostAppInfos.size());
        List<HostAppInfo> info = PageHelp.interceptPageListData(hostAppInfos, pagination);
        return ZekunResultBuilder.successWithData(new MiniAppResponse<>(info, pagination), ZekunResultType.SUCCESS);
    }

    @Transactional(timeout = 10)
    @Override
    public void deleteHostAppById(DeleteHostAppRequest request) {
        checkSiteWithTenantId();
        String hostAppId = request.getHostAppId();
        HostAppInfoWithoutBundle hostAppInfoWithoutBundle = appCenterMapper.findHostAppByHostAppId(hostAppId,
            ZekunContext.getTenantId());
        if (hostAppInfoWithoutBundle == null) {
            log.error("The host app is not exist in db.");
            throw new ZekunRuntimeException(
                ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.HOST_APP.NOT.EXIST"));
        }
        checkHostAssociatedMapp(hostAppId);
        // 删除存储资源
        appCenterService.deleteStorageFiles(
            Collections.singletonList(hostAppInfoWithoutBundle.getStorageInfo().getMappObjectKey()));
        // 删除logo
        storageService.deleteById(
            Collections.singletonList(hostAppInfoWithoutBundle.getStorageInfo().getMappStorageId()));
        // 删除Association
        hostAppMapper.deleteHostAppAssociation(Collections.singletonList(hostAppId), ZekunContext.getTenantId());
        // 删除宿主和小程序关联表
        hostAppMapper.deleteMiniAppHost(hostAppId);
        // 删除bundle
        hostAppMapper.deleteHostBundle(hostAppId);
        // 删除宿主
        hostAppMapper.deleteHostApp(hostAppId);
    }

    private void checkHostAssociatedMapp(String hostAppId) {
        List<HostAppWithMappId> hostAppWithMappIds = hostAppMapper.queryByHostAppIdAndTenantId(hostAppId,
            ZekunContext.getTenantId());
        if (CollectionUtils.isEmpty(hostAppWithMappIds)) {
            return;
        }
        // 校验是否存在小程序唯一关联该宿主
        List<String> mappIds = hostAppWithMappIds.stream()
            .map(HostAppWithMappId::getMappId)
            .collect(Collectors.toList());
        for (String mappId : mappIds) {
            List<HostAppWithMappName> hostWithMappNames = appCenterMapper.findHostAndMappNameByMappId(mappId);
            if (hostWithMappNames.size() == 1) {
                String mappName = hostWithMappNames.get(0).getMappName();
                log.error("The host app is the only host associated with the mini program {}, not allow to delete",
                    mappName);
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    MessageUtils.message("ZEKUN.HOST_APP.ASSOCIATED_APP.EXIST", mappName)));
            }
        }
    }
}
