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
import com.zekun.server.bean.AppMemberInfo;
import com.zekun.server.bean.AuditApplicationInfo;
import com.zekun.server.bean.CreateMiniAppReq;
import com.zekun.server.bean.MappHostRelationInfo;
import com.zekun.server.bean.MiniApp;
import com.zekun.server.bean.MiniAppBean;
import com.zekun.server.bean.MiniAppInfo;
import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.appcenter.AppListRequest;
import com.zekun.server.bean.appcenter.ChangeSuspendStatusRequest;
import com.zekun.server.bean.appcenter.OnlinedAppListRequest;
import com.zekun.server.bean.appcenter.QueryAppDetailRequest;
import com.zekun.server.bean.appcenter.UpdateAppBean;
import com.zekun.server.bean.appcenter.UpdateAppRequest;
import com.zekun.server.bean.hostapp.HostAppBean;
import com.zekun.server.bean.hostapp.HostAppInfoWithoutBundle;
import com.zekun.server.bean.hostapp.HostAppWithMappId;
import com.zekun.server.bean.hostapp.UpdateHostAppRequest;
import com.zekun.server.bean.versionmanagement.OnlineVersion;
import com.zekun.server.bean.versionmanagement.VersionInfo;
import com.zekun.server.enums.HostAppStatus;
import com.zekun.server.enums.AppStatus;
import com.zekun.server.enums.HostAppType;
import com.zekun.server.enums.MappHostRelationStatus;
import com.zekun.server.enums.MemberRole;
import com.zekun.server.enums.MemberStatus;
import com.zekun.server.enums.VersionStatus;
import com.zekun.server.mapper.AccountDao;
import com.zekun.server.mapper.AppCenterMapper;
import com.zekun.server.mapper.AppDao;
import com.zekun.server.mapper.AppManagementMapper;
import com.zekun.server.mapper.AuditDao;
import com.zekun.server.mapper.HostAppMapper;
import com.zekun.server.mapper.PackageDao;
import com.zekun.server.mapper.QrCodeMapper;
import com.zekun.server.mapper.SiteMapper;
import com.zekun.server.mapper.VersionManagementMapper;
import com.zekun.server.service.AppCenterService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.utils.FileUtil;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;

import com.google.common.collect.Maps;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.owasp.esapi.ESAPI;
import org.owasp.esapi.codecs.MySQLCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

/**
 * 应用中心实现类
 *
 * @since 2022-3-3
 */
@Service
@Slf4j
@ProcessLog
public class AppCenterServiceImpl implements AppCenterService {
    private static final String DUPLICATE_MAPPNANE_VALIDATE = "ZEKUN.VALIDATOR.DUPLICATE_MAPPNANE_VALIDATOR";

    private static final String HAS_NO_RIGHT_VALIDATOR = "ZEKUN.VALIDATOR.HAS_NO_RIGHT_VALIDATOR";

    private static final String HOST_APP_ID_REQUIRED_VALIDATOR = "ZEKUN.VALIDATOR.HOSTAPP.ID.REQUIRED";

    private static final String SITE_MAPP_NOT_MATCH = "ZEKUN.VALIDATOR.SITE_MAPP_NOT_MATCH";

    private static final String SITE_HOST_NOT_MATCH = "ZEKUN.VALIDATOR.SITE_HOST_NOT_MATCH";

    private static final String HOST_APP_STATUS_INVALID = "ZEKUN.VALIDATOR.HOST_APP_STATUS_INVALID";

    private static final String HOST_APP_TYPE_VALIDATOR = "ZEKUN.VALIDATOR.HOST_APP_TYPE";

    private static final String HOST_APP_INVALID_NUMBER = "ZEKUN.VALIDATOR.HOST_APP_INVALID_NUMBER";

    @Value("${zekun.upload.storage.rootPath:/tmp}")
    private String rootPath;

    @Autowired
    private AppDao appDao;

    @Autowired
    private AccountDao accountDao;

    @Autowired
    private AppCenterMapper appCenterMapper;

    @Autowired
    private AppManagementMapper appManagementMapper;

    @Autowired
    private PackageDao packageDao;

    @Autowired
    private AuditDao auditDao;

    @Autowired
    private VersionManagementMapper versionManagementMapper;

    @Autowired
    private StorageService storageService;

    @Autowired
    private HostAppMapper hostAppMapper;

    @Autowired
    private SiteMapper siteMapper;

    @Autowired
    private QrCodeMapper qrCodeMapper;

    /**
     * 单个小程序允许绑定的宿主应用数量上限。原由外部授权中心下发，精简工程改为本地配置。
     */
    @Value("${zekun.hostAppLicenseMax:10}")
    private long hostAppLicenseMax;

    /**
     * 查询小程序列表
     *
     * @param appListRequest 请求体
     * @return 小程序分页信息
     * @since 2022-3-3
     */
    @Override
    public MiniAppResponse<MiniAppInfo> queryAppList(AppListRequest appListRequest) {
        String accountId = ZekunContext.getAccountId();
        String tenantId = ZekunContext.getTenantId();
        String siteId = ZekunContext.getSiteId();
        List<String> mappIds = appCenterMapper.queryAppIds(accountId, tenantId);
        // 如果请求中带站点Id，根据站点过滤
        if (!StringUtils.isEmpty(siteId)) {
            mappIds = this.queryMappIdsBySite(siteId)
                    .stream()
                    .map(item -> item.getMappId())
                    .collect(Collectors.toList());
        }
        // 从member表中过滤出有效mappIds
        if (CollectionUtils.isEmpty(mappIds)) {
            return new MiniAppResponse<>(new ArrayList<>(),
                    new Pagination(appListRequest.getPage(), appListRequest.getPageSize(), 0));
        }
        MySQLCodec codec = new MySQLCodec(MySQLCodec.Mode.STANDARD);
        appListRequest.setMappName(ESAPI.encoder().encodeForSQL(codec, appListRequest.getMappName()));
        List<MiniAppInfo> miniAppBeans = this.queryAppListWithGettingUrl(mappIds, appListRequest);
        Pagination pagination = new Pagination(appListRequest.getPage(), appListRequest.getPageSize(),
                miniAppBeans.size());
        PageHelp pageHelp = new PageHelp();
        List<MiniAppInfo> info = pageHelp.interceptPageListData(miniAppBeans, pagination);
        return new MiniAppResponse<>(info, pagination);
    }

    /**
     * 查询自研或第三方小程序列表
     *
     * @param isSelf 是自研
     * @return 自研或第三方小程序列表
     * @since 2023-8-14
     */
    @Override
    public List<MiniAppInfo> querySelfOrThirdAppList(boolean isSelf) {
        String siteId = ZekunContext.getSiteId();
        // 根据站点过滤小程序信息列表
        List<MiniAppInfo> miniAppInfos = this.queryMappIdsBySite(siteId);
        // 添加宿主APP信息
        this.addHostAppInfoForMiniApps(miniAppInfos);
        // 添加线上版本号信息
        miniAppInfos = this.addOnlineVersion(miniAppInfos);

        // 添加logo信息
        for (MiniAppInfo miniAppInfo : miniAppInfos) {
            String objectUrl = storageService.assemblyAddress(miniAppInfo.getStorageInfo().getMappObjectKey());
            miniAppInfo.setMappLogo(objectUrl);
            miniAppInfo.getStorageInfo().setObjectUrl(objectUrl);
        }

        // 过滤出是或不是当前租户下创建的小程序
        List<MiniAppInfo> miniAppRes = new ArrayList<>();
        for (MiniAppInfo miniAppInfo : miniAppInfos) {
            // 查看是否为自研
            boolean checkSelfDev = miniAppInfo.getTenantId().equals(ZekunContext.getTenantId());
            if (checkSelfDev == isSelf) {
                miniAppRes.add(miniAppInfo);
            }
        }
        return miniAppRes;
    }

    private List<MiniAppInfo> addOnlineVersion(List<MiniAppInfo> miniAppInfos) {
        List<String> mappIds = miniAppInfos.stream().map(MiniApp::getMappId).collect(Collectors.toList());
        List<OnlineVersion> versionList = versionManagementMapper.queryOnlineVersionByMappIdList(mappIds);
        Map<String, String> map = Maps.newHashMapWithExpectedSize(versionList.size());
        for (OnlineVersion onlineVersion : versionList) {
            map.put(onlineVersion.getMappId(), onlineVersion.getVersion());
        }
        for (MiniAppInfo miniAppInfo : miniAppInfos) {
            miniAppInfo.setVersion(map.getOrDefault(miniAppInfo.getMappId(), null));
        }
        return miniAppInfos;
    }

    /**
     * 创建小程序
     *
     * @param appParam app参数
     * @param hostAppIds 宿主Ids
     * @return String
     * @throws ZekunRuntimeException 异常
     */
    @Transactional(timeout = 10)
    public String createMiniApp(@RequestBody CreateMiniAppReq appParam, List<String> hostAppIds)
            throws ZekunRuntimeException {
        // 小程序创建不再检查记录数，控制点后移至管理员审核
        // 小程序名称全局唯一
        if (miniAppNameIsExist(appParam.getMappName(), hostAppIds)) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, DUPLICATE_MAPPNANE_VALIDATE));
        }
        String mappId = appParam.getMappId();
        String storageId = appParam.getStorageInfo().getMappStorageId();
        // 插入小程序数据
        insertMiniAppData(appParam.getMappName(), appParam.getMappDesc(), mappId, storageId, appParam.getEndPoint());
        // 插入storage表
        List<StorageInfo> storageInfos = new ArrayList<>();
        storageInfos.add(appParam.getStorageInfo());
        storageService.insert(storageInfos);
        // 添加owner角色，添加租户下的其他用户为该小程序的DEV角色
        addMember(mappId);
        // 添加小程序和宿主的关联记录
        insertMiniAppHost(mappId, hostAppIds);

        return mappId;
    }

    /**
     * 开发者创建应用
     *
     * @param request HttpServletRequest
     * @return ZekunResult
     * @since 2022-3-4
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult createMiniApp(HttpServletRequest request) {
        if (request == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 文件处理
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);

        if (srcReq == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }

        String hostAppId = srcReq.getParameter("hostAppId");
        List<String> hostAppIds = Arrays.asList(hostAppId.split(ZekunConst.COMMA));
        checkHostAppRepeated(hostAppIds);
        List<HostAppBean> existHostAppBySite = checkHostAppExist(hostAppIds);
        // 增加状态过滤判断,存在已禁用宿主报错
        checkHostAppStatus(existHostAppBySite);
        // 增加控制点判断，超过最大允许关联宿主数量报错
        checkHostAppLicense(hostAppIds);

        // step1:上传logo
        StorageInfo storageInfo;
        String mappId = MiniAppUtils.getUUID();
        CreateMiniAppReq appParam = new CreateMiniAppReq();
        try {
            storageInfo = uploadLogo(srcReq, mappId);
            if (storageInfo == null) {
                return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
            }
            appParam.setStorageInfo(storageInfo);
        } catch (IOException ex) {
            log.error("Failed to upload logo file.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
        }
        appParam.setMappId(mappId);
        fillAppParam(appParam, srcReq);

        // step2：记录信息
        String appId;
        try {
            appId = createMiniApp(appParam, hostAppIds);
        } catch (ZekunRuntimeException ma) {
            // 失败删除文件
            List<String> objectKeys = new ArrayList<>();
            objectKeys.add(storageInfo.getMappObjectKey());
            deleteStorageFiles(objectKeys);
            return ma.getResult();
        }
        return ZekunResultBuilder.successWithData(appId, ZekunResultType.SUCCESS);
    }

    private void fillAppParam(CreateMiniAppReq appParam, UploadRequestAdapter srcReq) {
        appParam.setMappName(srcReq.getParameter("mappName"));
        appParam.setMappDesc(srcReq.getParameter("mappDesc"));
        appParam.setEndPoint(srcReq.getParameter("endPoint") == null ? "0" : srcReq.getParameter("endPoint"));
    }

    /**
     * 检查宿主是否重复
     *
     * @param hostAppIds 宿主Ids
     * @throws ZekunRuntimeException 异常
     */
    public void checkHostAppRepeated(List<String> hostAppIds) throws ZekunRuntimeException {
        Set<String> hostAppIdSet = new HashSet<>(hostAppIds);
        if (hostAppIds.size() != hostAppIdSet.size()) {
            log.error("Duplicate host IDs exist.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HOST_APP_ID.REPEAT"));
        }
    }

    /**
     * 校验宿主是否存在
     *
     * @param hostAppIds 宿主Ids
     * @return 宿主列表
     * @throws ZekunRuntimeException 异常
     */
    public List<HostAppBean> checkHostAppExist(List<String> hostAppIds) throws ZekunRuntimeException {
        List<HostAppBean> existHostAppBySite = hostAppMapper.queryHostAppBySiteId(hostAppIds, ZekunContext.getSiteId());
        boolean isHostAppExistBySite = CollectionUtils.isNotEmpty(existHostAppBySite)
                && existHostAppBySite.size() == hostAppIds.size();
        if (!isHostAppExistBySite) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.VALIDATOR.HOST_APP.NOT.EXIST"));
        }
        return existHostAppBySite;
    }

    /**
     * 检查宿主是否存在已禁用状态
     *
     * @param hostAppList 宿主列表
     * @throws ZekunRuntimeException 异常
     */
    @Override
    public void checkHostAppStatus(List<HostAppBean> hostAppList) throws ZekunRuntimeException {
        List<HostAppBean> hostAppBeans = hostAppList.stream()
                .filter(item -> StringUtils.equals(HostAppStatus.INACTIVE.toString(), item.getStatus().toString()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(hostAppBeans)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HOST_APP_STATUS_INVALID));
        }
    }

    /**
     * 检查宿主是否都是商用类型
     *
     * @param hostAppIds 宿主Id列表列表
     * @throws ZekunRuntimeException 异常
     */
    @Override
    public void checkHostAppType(List<String> hostAppIds) throws ZekunRuntimeException {
        List<HostAppBean> hostAppBeanList = hostAppMapper.queryHostAppBySiteId(hostAppIds, null);
        List<HostAppBean> businessHostAppBeans = hostAppBeanList.stream()
                .filter(item -> StringUtils.equals(HostAppType.BUSINESS.toString(), item.getHostAppType()))
                .collect(Collectors.toList());
        if (businessHostAppBeans.size() != hostAppBeanList.size()) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HOST_APP_TYPE_VALIDATOR));
        }
    }

    /**
     * 检查小程序绑定的宿主应用是否已超允许绑定的最大值
     *
     * @param hostAppIds 宿主应用Id
     * @throws ZekunRuntimeException 异常
     */
    public void checkHostAppLicense(List<String> hostAppIds) throws ZekunRuntimeException {
        if (hostAppIds.size() > hostAppLicenseMax) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HOST_APP_INVALID_NUMBER));
        }
    }

    /**
     * 上传logo文件
     *
     * @param request UploadRequestAdapter
     * @param mappId 小程序ID
     * @return StorageInfo
     * @throws IOException IO异常
     */
    private StorageInfo uploadLogo(UploadRequestAdapter request, String mappId) throws IOException {
        // 没有图片要上传
        if (request == null || request.getMultipartFiles().length == 0) {
            return null;
        }
        UploadedFile file = request.getMultipartFiles()[0];
        FileUploader.of(file, file.getFilename()).checkImg(Arrays.asList("jpg", "png", "jpeg"));
        // 上传图片
        String subDir = mappId + ZekunConst.PATH_SEPARATOR + ZekunConst.LOGO_DIR;
        return storageService.upload(FileUtil.multiFileToTmpFile(file, rootPath), subDir);
    }

    /**
     * 删除logo文件
     *
     * @param objectKeys 文件对象
     */
    @Override
    public void deleteStorageFiles(List<String> objectKeys) {
        if (objectKeys == null) {
            return;
        }
        storageService.deleteFilesByKeys(objectKeys, 0);
    }

    private void addMember(String mappId) {
        List<String> accountList = accountDao.queryAccountByTenantId(ZekunContext.getTenantId());
        List<AppMemberInfo> appMemberInfoList = new ArrayList<>();
        // 生成owner信息
        AppMemberInfo ownerInfo = initMiniAppOwner(mappId);
        appMemberInfoList.add(ownerInfo);
        // 生成其他dev信息
        for (String accountId : accountList) {
            if (accountId.equals(ZekunContext.getAccountId())) {
                continue;
            }
            Instant instant = Instant.now();
            AppMemberInfo memberInfo = new AppMemberInfo();
            memberInfo.setMappId(mappId);
            memberInfo.setTenantId(ZekunContext.getTenantId());
            memberInfo.setMappMemberId(MiniAppUtils.getUUID());
            memberInfo.setMemberAccountId(accountId);
            memberInfo.setMemberRole(MemberRole.DEV);
            memberInfo.setStatus(MemberStatus.NORMAL);
            memberInfo.setCreateTime(instant);
            appMemberInfoList.add(memberInfo);
        }
        appDao.batchInsertAppMember(appMemberInfoList);
    }

    /**
     * 查询某个小程序的详情（带租户查询）
     *
     * @param queryAppDetailRequest 请求体
     * @return 小程序详情
     * @since 2022-03-12
     */
    @Override
    public ZekunResult<MiniAppInfo> queryAppDetail(QueryAppDetailRequest queryAppDetailRequest) {
        String mappId = queryAppDetailRequest.getMappId();

        // 检查是否有权限查询
        if (!hasRightForQuery(mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, HAS_NO_RIGHT_VALIDATOR);
        }
        checkMappUnderSite(mappId);
        // 查询小程序详情
        MiniAppInfo appInfo = this.queryAppDetailWithGettingUrl(mappId, ZekunContext.getTenantId());
        // 没有查询到小程序信息
        if (appInfo == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.FAIL");
        }
        return ZekunResultBuilder.successWithData(appInfo, ZekunResultType.SUCCESS);
    }

    /**
     * 更新指定的小程序信息
     *
     * @param updateAppRequest 请求参数
     * @return 更新处理结果
     * @throws ZekunRuntimeException 异常
     * @since 2022-03-08
     */
    @Transactional(timeout = 10)
    public String updateApp(UpdateAppRequest updateAppRequest) throws ZekunRuntimeException {
        // 检查重名，注意更新时检测重名与新建不一样，区分名称未修改时进行的更新
        if (miniAppNameIsExistForUpdate(updateAppRequest.getMappName(), updateAppRequest.getMappId())) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, DUPLICATE_MAPPNANE_VALIDATE));
        }

        UpdateAppBean updateAppBean = new UpdateAppBean();
        updateAppBean.setMappId(updateAppRequest.getMappId());
        updateAppBean.setMappName(updateAppRequest.getMappName());
        updateAppBean.setMappDesc(updateAppRequest.getMappDesc());
        // 更新小程序表信息
        appDao.updateAppData(updateAppBean, Instant.now());
        // 有图片资源要更新
        if (updateAppRequest.getStorageInfo() != null && updateAppRequest.getStorageInfo().getMappObjectKey() != null) {
            MiniAppInfo miniAppBean = appDao.queryAppDetail(updateAppRequest.getMappId(), ZekunContext.getTenantId());
            // 记录老的图片信息
            String oldKey = miniAppBean.getStorageInfo().getMappObjectKey();

            miniAppBean.getStorageInfo().setMappObjectKey(updateAppRequest.getStorageInfo().getMappObjectKey());
            miniAppBean.getStorageInfo().setBucketName(updateAppRequest.getStorageInfo().getBucketName());
            miniAppBean.getStorageInfo().setObjectUrl(updateAppRequest.getStorageInfo().getObjectUrl());
            miniAppBean.getStorageInfo().setCreateTime(Instant.now());
            storageService.update(miniAppBean.getStorageInfo());
            return oldKey;
        }
        return "";
    }

    /**
     * 更新指定的小程序信息
     *
     * @param httpServletRequest 请求参数
     * @return 更新处理结果
     * @since 2022-11-12
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult updateApp(HttpServletRequest httpServletRequest) {
        if (httpServletRequest == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }

        // 先检查更新操作权限
        String mappId = httpServletRequest.getParameter("mappId");
        if (!hasRightForUpdate(mappId)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HAS_NO_RIGHT_VALIDATOR));
        }
        checkMappUnderSite(mappId);
        // 检查小程序状态
        checkMiniAppStatus(mappId);
        // 文件处理
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(httpServletRequest);
        String mappName = httpServletRequest.getParameter("mappName");
        if (mappName != null && mappName.length() == 0) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.MAPPNAME.VALIDATE_ERROR_NULL"));
        }
        String mappDesc = httpServletRequest.getParameter("mappDesc");
        // step1:上传logo
        StorageInfo storageInfo;
        try {
            storageInfo = uploadLogo(srcReq, mappId);
            if (srcReq != null && srcReq.getMultipartFiles().length != 0 && storageInfo == null) {
                return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
            }
        } catch (IOException ex) {
            log.error("Failed to upload logo file.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
        }
        UpdateAppRequest updateAppRequest = buildUpdateAppRequest(mappId, mappName, mappDesc, storageInfo);
        // step2：更新信息
        String objectKey;
        try {
            objectKey = updateApp(updateAppRequest);
            if (!StringUtils.isEmpty(objectKey)) {
                List<String> oldKeys = new ArrayList<>();
                oldKeys.add(objectKey);
                deleteStorageFiles(oldKeys);
                ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
            }
        } catch (ZekunRuntimeException ma) {
            log.error("Failed to update app information.");
            if (storageInfo != null) {
                // 异常删除
                List<String> objectKeys = new ArrayList<>();
                objectKeys.add(storageInfo.getMappObjectKey());
                deleteStorageFiles(objectKeys);
            }
            return ma.getResult();
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    private boolean miniAppNameIsExist(String mappName, List<String> hostAppId) {
        // 小程序名称按宿主APP粒度进行唯一性校验
        List<MiniAppInfo> checkMappIIdList = appDao.findByName(mappName, hostAppId)
                .stream()
                .distinct()
                .collect(Collectors.toList());
        return checkMappIIdList.size() > 0;
    }

    private UpdateAppRequest buildUpdateAppRequest(String mappId, String mappName, String mappDesc,
            StorageInfo storageInfo) {
        UpdateAppRequest updateAppRequest = new UpdateAppRequest();
        updateAppRequest.setMappId(mappId);
        updateAppRequest.setMappName(mappName);
        updateAppRequest.setMappDesc(mappDesc);
        updateAppRequest.setStorageInfo(storageInfo);
        return updateAppRequest;
    }

    private void insertMiniAppData(String appName, String appDesc, String mappId, String storageId,
            String endPointType) {
        Instant instant = Instant.now();
        MiniAppBean app = new MiniAppBean();
        app.setMappId(mappId);
        app.setTenantId(ZekunContext.getTenantId());
        app.setOwnerAccountId(ZekunContext.getAccountId());
        app.setMappName(appName);
        app.setMappDesc(appDesc);
        app.setMappStorageId(storageId);
        app.setStatus(AppStatus.ACTIVE);
        app.setCreateTime(instant);
        app.setReleaseStatus(0);
        app.setSuspendService(0);
        app.setSuspendServiceDate(instant);
        if (!StringUtils.isEmpty(endPointType)) {
            app.setEndPoint(Integer.valueOf(endPointType));
        }
        appDao.insertApp(app);
    }

    private boolean miniAppNameIsExistForUpdate(String mappName, String requestAppId) {
        List<String> hostAppIds = appDao.findHostAppIdByMappId(requestAppId);
        List<MiniAppInfo> checkMappIIdList = appDao.findByName(mappName, hostAppIds)
                .stream()
                .distinct()
                .collect(Collectors.toList());
        if (checkMappIIdList.size() > 1) {
            return true;
        } else if (checkMappIIdList.size() == 1) {
            String existNameAppId = checkMappIIdList.get(0).getMappId();
            return !existNameAppId.equals(requestAppId);
        } else {
            return false;
        }
    }

    private boolean hasRightForQuery(String mappId) {
        String accountId = ZekunContext.getAccountId();
        String tenantId = ZekunContext.getTenantId();
        int memberCount = appDao.getMemberCount(mappId, accountId, tenantId);
        return memberCount == 1;
    }

    private boolean hasRightForUpdate(String mappId) {
        String accountId = ZekunContext.getAccountId();
        String tenantId = ZekunContext.getTenantId();
        int appCount = appDao.getAppCount(mappId, accountId, tenantId);
        return appCount == 1;
    }

    private AppMemberInfo initMiniAppOwner(String mappId) {
        Instant instant = Instant.now();
        AppMemberInfo member = new AppMemberInfo();
        member.setMappId(mappId);
        member.setMappMemberId(MiniAppUtils.getUUID());
        member.setMemberAccountId(ZekunContext.getAccountId());
        member.setTenantId(ZekunContext.getTenantId());
        member.setMemberRole(MemberRole.OWNER);
        member.setStatus(MemberStatus.NORMAL);
        member.setCreateTime(instant);
        return member;
    }

    private void insertMiniAppHost(String mappId, List<String> hostAppIds) {
        List<MappHostRelationInfo> appHosts = new ArrayList<>(hostAppIds.size());
        for (String hostAppId : hostAppIds) {
            Instant instant = Instant.now();
            MappHostRelationInfo appHost = new MappHostRelationInfo();
            appHost.setAppHostId(MiniAppUtils.getUUID());
            appHost.setTenantId(ZekunContext.getTenantId());
            appHost.setMappId(mappId);
            appHost.setHostAppId(hostAppId);
            appHost.setStatus(MappHostRelationStatus.ACTIVE);
            appHost.setStatusTime(instant);
            appHost.setCreateTime(instant);
            appHost.setModifyTime(instant);
            appHosts.add(appHost);
        }

        appDao.insertAppHost(appHosts);
    }

    /**
     * 开发者删除小程序
     *
     * @param request 请求体
     * @return 删除成功或失败
     * @since 2022-3-26
     */
    @Transactional(timeout = 10)
    @Override
    public ZekunResult deleteApp(QueryAppDetailRequest request) {
        String tenantId = ZekunContext.getTenantId();
        String appId = request.getMappId();
        MiniAppInfo appInfo = appDao.queryAppDetail(appId, null);
        if (appInfo == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NOT.EXIST");
        }
        String accountId = ZekunContext.getAccountId();
        if (!appInfo.getOwnerAccountId().equals(accountId)) {
            log.error("Only app's owner can delete.");
            return ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED");
        }
        checkMappUnderSite(appId);
        List<VersionInfo> versionList = versionManagementMapper.queryVersions(tenantId, appId);
        List<String> mappVersionIds = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(versionList)) {
            ZekunResult result = appInUse(versionList);
            if (result.getType() != ZekunResultType.SUCCESS) {
                return result;
            }
            mappVersionIds = versionList.stream().map(item -> item.getMappVersionId()).collect(Collectors.toList());
        }
        // 删除小程序白名单
        appCenterMapper.deleteAppWhiteList(appId);
        // 删除二维码
        qrCodeMapper.deleteQrCodeByMappId(appId);
        // 删除小程序信息
        appCenterMapper.deleteApp(appId, tenantId);
        // 删除成员信息
        appCenterMapper.deleteAppMembers(appId, tenantId);
        // 删除小程序与宿主APP的关联记录
        appCenterMapper.deleteAppHost(appId, tenantId);
        // 小程序包信息
        List<MiniAppPackage> miniAppPackages = packageDao.queryPkgByAppIdAndTenantId(tenantId, appId);
        // 记录删除的文件资源信息
        List<String> storageIds = new ArrayList<>(miniAppPackages.size() + 1);
        List<String> objectKeys = new ArrayList<>(miniAppPackages.size() + 1);
        for (MiniAppPackage miniAppPackage : miniAppPackages) {
            storageIds.add(miniAppPackage.getStorageInfo().getMappStorageId());
            objectKeys.add(miniAppPackage.getStorageInfo().getMappObjectKey());
        }
        // 记录logo资源信息
        storageIds.add(appInfo.getStorageInfo().getMappStorageId());
        objectKeys.add(appInfo.getStorageInfo().getMappObjectKey());

        // 删除包信息
        appCenterMapper.deleteAppPackages(appId, tenantId);
        // 删除版本信息
        appCenterMapper.deleteAppVersions(appId, tenantId);
        if (CollectionUtils.isNotEmpty(mappVersionIds)) {
            // 删除小程序审核资源表
            appCenterMapper.deleteAuditResource(mappVersionIds, tenantId);
        }
        storageService.deleteById(storageIds);
        return ZekunResultBuilder.successWithData(objectKeys, ZekunResultType.SUCCESS);
    }

    /**
     * 开发者暂停/恢复小程序服务
     *
     * @param request 请求体
     * @return 处理结果
     * @since 2022-3-28
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult changeSuspendStatus(ChangeSuspendStatusRequest request) {
        String mappId = request.getMappId();
        // 检查更新操作权限
        if (!hasRightForUpdate(mappId)) {
            return ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, HAS_NO_RIGHT_VALIDATOR);
        }
        checkMappUnderSite(mappId);
        // 暂停/恢复小程序服务，暂停提供暂停时间，恢复重置暂停时间为空
        if (request.getSuspendService() == 0) {
            appDao.changeSuspendStatus(request, null);
        } else {
            appDao.changeSuspendStatus(request, Instant.now());
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * 销户删除小程序
     *
     * @param tenantId 租户id
     * @param mappIds 待删除的app Ids
     * @param forceDelete 是否强制删除
     * @return 删除结果
     */
    @Override
    public ZekunResult deleteApp(String tenantId, List<String> mappIds, int forceDelete) {
        List<VersionInfo> versionList = versionManagementMapper.queryVersionsBatch(tenantId, mappIds);
        // 账号下只有无版本无评分的小程序
        if (CollectionUtils.isEmpty(versionList)) {
            deleteSingleApp(tenantId, mappIds);
            return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
        }
        // 非强制删除要判断小程序是否在使用
        if (forceDelete == 0) {
            ZekunResult res = appInUse(versionList);
            if (res.getType() != ZekunResultType.SUCCESS) {
                log.error("App in use.");
                return res;
            }
        }
        // 记录文件信息并删除
        List<StorageInfo> storageInfos = new ArrayList<>();
        for (String appId : mappIds) {
            deleteActions(tenantId, appId, storageInfos);
        }

        List<String> mappVersionIds = versionList.stream()
                .map(item -> item.getMappVersionId())
                .collect(Collectors.toList());
        List<AuditApplicationInfo> auditApplicationInfoList = versionManagementMapper.queryAuditApplicationList(
                mappVersionIds, tenantId);

        if (CollectionUtils.isNotEmpty(auditApplicationInfoList)) {
            List<String> applicationIds = auditApplicationInfoList.stream()
                    .map(item -> item.getMappApplicationId())
                    .collect(Collectors.toList());
            // 删除审核申请记录
            if (CollectionUtils.isNotEmpty(applicationIds)) {
                // 查询并删除审核资源的存储信息
                recordAuditResInfo(applicationIds, storageInfos);
                List<String> storageIds = new ArrayList<>(storageInfos.size());
                for (StorageInfo storageInfo : storageInfos) {
                    storageIds.add(storageInfo.getMappStorageId());
                }
                storageService.deleteById(storageIds);

                // 删除审核申请信息
                versionManagementMapper.deleteAuditApplicationByAppIds(applicationIds);
            }
        }

        // 删除审核资源信息
        if (mappVersionIds.size() > 0) {
            appCenterMapper.deleteAuditResource(mappVersionIds, tenantId);
        }
        return ZekunResultBuilder.successWithData(storageInfos, ZekunResultType.SUCCESS);
    }

    private void recordAuditResInfo(List<String> applicationIds, List<StorageInfo> storageInfos) {
        List<StorageInfo> storageInfoList = auditDao.queryResourceByAppIds(applicationIds);
        if (storageInfoList != null && storageInfoList.size() > 0) {
            storageInfos.addAll(storageInfoList);
        }
    }

    /**
     * 获取小程序列表，获取图片资源拼接 url
     *
     * @param mappIds 小程序id列表
     * @param appListRequest 请求
     * @return 小程序列表
     */
    @Override
    public List<MiniAppInfo> queryAppListWithGettingUrl(List<String> mappIds, AppListRequest appListRequest) {
        List<MiniAppInfo> miniAppBeans = appCenterMapper.queryAppList(mappIds, appListRequest);
        if (miniAppBeans == null) {
            return Collections.emptyList();
        }
        // 根据endPoint筛选
        List<MiniAppInfo> miniAppInfoList = filterByEndPoint(miniAppBeans, appListRequest);
        for (MiniAppInfo appInfo : miniAppInfoList) {
            String objectUrl = storageService.assemblyAddress(appInfo.getStorageInfo().getMappObjectKey());
            appInfo.setMappLogo(objectUrl);

            // 非可用状态的小程序不填充下载地址
            if (appInfo.getStatus() == AppStatus.ACTIVE) {
                appInfo.getStorageInfo().setObjectUrl(objectUrl);
            }
        }
        // 添加宿主APP信息
        this.addHostAppInfoForMiniApps(miniAppInfoList);

        return miniAppInfoList;
    }

    /**
     * 获取小程序列表，获取图片资源拼接 url
     *
     * @param mappIds 小程序id列表
     * @return 小程序列表
     */
    @Override
    public List<MiniAppInfo> queryAppListByMappIdList(List<String> mappIds) {
        if (CollectionUtils.isEmpty(mappIds)) {
            return Collections.emptyList();
        }
        List<MiniAppInfo> miniAppInfoList = getMiniAppInfos(mappIds);
        // 添加宿主APP信息
        this.addHostAppInfoForMiniApps(miniAppInfoList);

        return miniAppInfoList;
    }

    @Override
    public List<MiniAppInfo> getMiniAppInfos(List<String> mappIds) {
        List<MiniAppInfo> miniAppInfoList = appCenterMapper.queryAppListByMappIds(mappIds);
        if (CollectionUtils.isEmpty(miniAppInfoList)) {
            return Collections.emptyList();
        }
        for (MiniAppInfo appInfo : miniAppInfoList) {
            String objectUrl = storageService.assemblyAddress(appInfo.getStorageInfo().getMappObjectKey());
            appInfo.setMappLogo(objectUrl);
            appInfo.getStorageInfo().setObjectUrl(objectUrl);
        }
        return miniAppInfoList;
    }

    /**
     * 查询小程序的白名单列表
     *
     * @param appId 小程序id
     * @return 小程序白名单
     */
    @Override
    public String queryAppWhiteList(String appId) {
        return appCenterMapper.queryAppWhiteList(appId);
    }

    /**
     * 新增小程序的白名单列表
     *
     * @param appId 小程序id
     * @param whiteList 小程序白名单列表
     */
    @Override
    public void insertAppWhiteList(String appId, String whiteList) {
        checkMappUnderSite(appId);
        // 先检查新增操作权限
        if (!hasRightForUpdate(appId)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HAS_NO_RIGHT_VALIDATOR));
        }
        String appWhiteList = appCenterMapper.queryAppWhiteList(appId);
        if (appWhiteList != null) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.ALREADY.WHITELIST"));
        }
        appCenterMapper.insertAppWhiteList(appId, whiteList);
    }

    /**
     * 更新小程序的白名单列表
     *
     * @param appId 小程序id
     * @param whiteList 小程序白名单列表
     */
    @Override
    public void updateAppWhiteList(String appId, String whiteList) {
        checkMappUnderSite(appId);
        // 先检查更新操作权限
        if (!hasRightForUpdate(appId)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HAS_NO_RIGHT_VALIDATOR));
        }
        String appWhiteList = appCenterMapper.queryAppWhiteList(appId);
        if (appWhiteList == null) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NO.WHITELIST"));
        }
        appCenterMapper.updateAppWhiteList(appId, whiteList);
    }

    /**
     * 查看站点是否包含该小程序
     *
     * @param mappId 小程序id
     * @throws ZekunRuntimeException 异常
     */
    @Override
    public void checkMappUnderSite(String mappId) throws ZekunRuntimeException {
        String siteId = ZekunContext.getSiteId();
        List<String> mappIds = appManagementMapper.queryMappIdsOnAllHostApps(null, siteId);
        if (mappIds != null && !StringUtils.isEmpty(mappId) && !mappIds.contains(mappId)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, SITE_MAPP_NOT_MATCH));
        }
    }

    /**
     * 查看站点是否包含宿主应用
     *
     * @param hostAppIds 宿主应用id列表
     * @return 宿主信息
     * @throws ZekunRuntimeException 异常
     */
    @Override
    public List<HostAppBean> checkHostUnderSite(List<String> hostAppIds) throws ZekunRuntimeException {
        String siteId = ZekunContext.getSiteId();
        List<HostAppBean> hostAppBeans = hostAppMapper.queryHostAppBySiteId(hostAppIds, siteId);
        if (hostAppBeans != null && hostAppBeans.size() != hostAppIds.size()) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, SITE_HOST_NOT_MATCH));
        }
        return hostAppBeans;
    }

    private List<MiniAppInfo> filterByEndPoint(List<MiniAppInfo> miniAppBeans, AppListRequest appListRequest) {
        // 没有过滤条件
        if (appListRequest == null || appListRequest.getEndPoint() == null || appListRequest.getEndPoint() == 0) {
            return miniAppBeans;
        }
        List<MiniAppInfo> result = new ArrayList<>();
        for (MiniAppInfo miniInfo : miniAppBeans) {
            int endPoint = miniInfo.getEndPoint();
            // 通用类型必然返回
            if (endPoint == 0) {
                result.add(miniInfo);
                continue;
            }
            if (appListRequest.getEndPoint() == endPoint) {
                result.add(miniInfo);
            }
        }
        return result;
    }

    /**
     * 获取小程序详情，获取图片资源拼接 url
     *
     * @param mappId 小程序id
     * @param tenantId 租户id
     * @return 小程序详情
     */
    public MiniAppInfo queryAppDetailWithGettingUrl(String mappId, String tenantId) {
        MiniAppInfo appInfo = appDao.queryAppDetail(mappId, tenantId);
        // 存储对象拼接出永久 url
        if (appInfo != null) {
            String objectUrl = storageService.assemblyAddress(appInfo.getStorageInfo().getMappObjectKey());
            appInfo.setMappLogo(objectUrl);
            appInfo.getStorageInfo().setObjectUrl(objectUrl);
        }
        // 添加宿主APP信息
        List<MiniAppInfo> appInfoList = new ArrayList<>();
        appInfoList.add(appInfo);
        this.addHostAppInfoForMiniApps(appInfoList);

        return appInfo;
    }

    private ZekunResult appInUse(List<VersionInfo> versionList) {
        for (VersionInfo versionInfo : versionList) {
            VersionStatus versionStatus = VersionStatus.valueOf(versionInfo.getVersionStatus());
            switch (versionStatus) {
                case RELEASE:
                    return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.RELEASE.VERSION");
                case TRIAL:
                    return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.TRIAL.VERSION");
                case AUDIT:
                    return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.AUDIT.VERSION");
                case OFFLINE:
                    return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.OFFLINE.VERSION");
                case TEST:
                    return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.EXIST.TEST.VERSION");
                default:
                    break;
            }
        }
        return ZekunResultBuilder.successWithData(versionList, ZekunResultType.SUCCESS);
    }

    private void deleteActions(String tenantId, String appId, List<StorageInfo> storageInfos) {
        // 查询logo图片存储信息
        MiniAppInfo miniAppBean = appDao.queryAppDetail(appId, tenantId);
        storageInfos.add(miniAppBean.getStorageInfo());
        // 删除二维码
        qrCodeMapper.deleteQrCodeByMappId(appId);
        // 删除小程序信息
        appCenterMapper.deleteApp(appId, tenantId);
        // 删除成员信息
        appCenterMapper.deleteAppMembers(appId, tenantId);
        // 查询包存储信息
        List<MiniAppPackage> miniAppPackages = packageDao.queryPkgByAppIdAndTenantId(tenantId, appId);
        for (MiniAppPackage miniAppPackage : miniAppPackages) {
            storageInfos.add(miniAppPackage.getStorageInfo());
        }
        // 删除包信息
        appCenterMapper.deleteAppPackages(appId, tenantId);
        // 删除版本信息
        appCenterMapper.deleteAppVersions(appId, tenantId);
        // 删除宿主应用和小程序绑定记录
        appCenterMapper.deleteAppHost(appId, tenantId);
        // 删除logo和包的storage信息
        List<String> storageIds = new ArrayList<>(storageInfos.size());
        for (StorageInfo storageInfo : storageInfos) {
            storageIds.add(storageInfo.getMappStorageId());
        }
        storageService.deleteById(storageIds);
    }

    private void deleteSingleApp(String tenantId, List<String> mappIds) {
        // 删除logo图片存储信息
        List<MiniAppInfo> miniAppBeans = appDao.queryAppDetailByMappIds(mappIds, tenantId);
        List<String> storageIds = miniAppBeans.stream()
                .map(item -> item.getStorageInfo().getMappStorageId())
                .collect(Collectors.toList());
        storageService.deleteById(storageIds);
        // 删除小程序信息
        appCenterMapper.deleteAppByMappIds(mappIds, tenantId);
        // 删除成员信息
        appCenterMapper.deleteAppMembersByMappIds(mappIds, tenantId);
        // 删除宿主应用和小程序绑定记录
        appCenterMapper.deleteAppHostByMappIds(mappIds, tenantId);
    }

    /**
     * 小程序信息中添加宿主信息
     *
     * @param appInfoList 小程序列表
     */
    @Override
    public void addHostAppInfoForMiniApps(List<? extends MiniAppInfo> appInfoList) {
        if (CollectionUtils.isEmpty(appInfoList)) {
            return;
        }
        List<String> appIdList = appInfoList.stream()
                .filter(Objects::nonNull)
                .map(MiniAppInfo::getMappId)
                .collect(Collectors.toList());
        List<HostAppInfoWithoutBundle> hostAppInfoList = appCenterMapper.findHostAppByMappIdList(appIdList);
        // 支持小程序绑定多宿主
        Map<String, List<HostAppInfoWithoutBundle>> hostAppMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(hostAppInfoList)) {
            for (HostAppInfoWithoutBundle hostAppInfoWithoutBundle : hostAppInfoList) {
                if (hostAppMap.size() > 0 && CollectionUtils.isNotEmpty(
                        hostAppMap.get(hostAppInfoWithoutBundle.getMappId()))) {
                    hostAppMap.get(hostAppInfoWithoutBundle.getMappId()).add(hostAppInfoWithoutBundle);
                    continue;
                }
                List<HostAppInfoWithoutBundle> hostInfo = new ArrayList<>();
                hostInfo.add(hostAppInfoWithoutBundle);
                hostAppMap.put(hostAppInfoWithoutBundle.getMappId(), hostInfo);
            }
        }

        for (MiniAppInfo appInfo : appInfoList) {
            if (appInfo == null) {
                continue;
            }
            List<HostAppInfoWithoutBundle> hostAppInfo = hostAppMap.get(appInfo.getMappId());
            handleHostAppStorageInfo(hostAppInfo);
            appInfo.setHostAppInfo(hostAppMap.get(appInfo.getMappId()));
        }
    }

    private void handleHostAppStorageInfo(List<HostAppInfoWithoutBundle> hostInfo) {
        if (hostInfo == null) {
            return;
        }
        hostInfo.forEach(item -> {
            // 处理logo
            if (item.getStorageInfo() != null) {
                String objectUrl = storageService.assemblyAddress(item.getStorageInfo().getMappObjectKey());
                item.setHostAppLogo(objectUrl);
                item.getStorageInfo().setObjectUrl(objectUrl);
            }
        });
    }

    /**
     * 根据站点查询小程序Id列表
     *
     * @param siteId 站点Id
     * @return 小程序信息列表
     */
    @Override
    public List<MiniAppInfo> queryMappIdsBySite(String siteId) {
        String siteTenantId = appCenterMapper.querySiteInfoBySiteId(siteId).getTenantId();
        // 基于站点租户和站点过滤出宿主应用列表
        List<HostAppBean> hostAppBeanList = hostAppMapper.queryHostAppListBySiteId(siteId, siteTenantId);
        if (hostAppBeanList.size() == 0) {
            log.info("There is no hostApp under this site.");
            return Collections.emptyList();
        }
        List<String> hostAppIdList = hostAppBeanList.stream()
                .map(item -> item.getHostAppId())
                .collect(Collectors.toList());
        // 基于宿主应用列表找到所有小程序
        List<MiniAppInfo> miniAppInfoList = appCenterMapper.queryMiniAppListByHostAppList(hostAppIdList);
        if (miniAppInfoList.size() == 0) {
            log.info("There is no miniapp.");
            return Collections.emptyList();
        }
        return miniAppInfoList;
    }

    @Override
    public List<MiniAppInfo> queryOnlinedAppList(OnlinedAppListRequest request) {
        // 基于宿主应用列表查找上线或者曾上线的小程序
        List<String> mappIds = queryMappByHostAppIds(request.getHostAppIds());
        // 查询宿主下的小程序
        List<MiniAppInfo> miniAppInfos = queryAppListByMappIdList(mappIds);
        // 补充线上版本
        return this.addOnlineVersion(miniAppInfos);
    }

    private List<String> queryMappByHostAppIds(List<String> hostAppIds) {
        String siteId = ZekunContext.getSiteId();
        checkHostAppIds(hostAppIds, siteId);
        List<MiniAppInfo> miniAppInfos = appCenterMapper.queryMappsByHostAppIdsAndStatus(hostAppIds);
        if (miniAppInfos.size() == 0) {
            log.info("There is no miniapp.");
            return Collections.emptyList();
        }

        String tenantId = ZekunContext.getTenantId();
        int joinCount = siteMapper.getSiteJoinCount(siteId, tenantId);
        if (joinCount > 0) {
            // 站点加盟者只能查询自己在加盟站点创建的小程序
            return miniAppInfos.stream()
                    .filter(miniAppInfo -> StringUtils.equals(miniAppInfo.getTenantId(), tenantId))
                    .map(MiniApp::getMappId)
                    .collect(Collectors.toList());
        }

        return miniAppInfos.stream().map(MiniApp::getMappId).collect(Collectors.toList());
    }

    private void checkHostAppIds(List<String> hostAppIds, String siteId) {
        String siteTenantId = appCenterMapper.querySiteInfoBySiteId(siteId).getTenantId();
        // 基于站点租户和站点过滤出宿主应用列表
        List<HostAppBean> hostApps = hostAppMapper.queryHostAppListBySiteId(siteId, siteTenantId);
        if (CollectionUtils.isEmpty(hostApps)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                    MessageUtils.message("ZEKUN.HOST_APP.ID.INVALID", hostAppIds.toString())));
        }

        hostAppIds.forEach(hostAppId -> {
            if (hostApps.stream().noneMatch(hostApp -> hostAppId.equals(hostApp.getHostAppId()))) {
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                        MessageUtils.message("ZEKUN.HOST_APP.ID.INVALID", hostAppId)));
            }
        });
    }

    @Override
    public void checkMiniAppStatus(String mappId) {
        // 判断小程序是否为Active
        MiniAppInfo appInfo = appDao.queryAppDetailByMappId(mappId);
        // ide接口直接调用可能为null
        if (appInfo == null) {
            log.error("The mappId {} does not exist!", mappId);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NOT.EXIST"));
        }

        if (appInfo.getStatus() != AppStatus.ACTIVE) {
            log.error("The mini program is not active!");
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NOT_ACTIVE"));
        }
    }

    private void checkInactiveHostApp(List<String> inactiveHostNames) {
        if (CollectionUtils.isNotEmpty(inactiveHostNames)) {
            log.error("There exists inactive host apps: {}", inactiveHostNames);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.HOST_APP.INACTIVE"));
        }
    }

    @Override
    public void checkHostAppStatus(String mappId) {
        List<HostAppWithMappId> hostApps = appCenterMapper.queryHostAppByMappIdListAndTenantId(
                Collections.singletonList(mappId), ZekunContext.getTenantId());
        List<String> inactiveHostNames = hostApps.stream()
                .filter(hostApp -> StringUtils.equals(hostApp.getStatus().toString(),
                        HostAppStatus.INACTIVE.toString()))
                .map(HostAppWithMappId::getHostAppName)
                .collect(Collectors.toList());
        checkInactiveHostApp(inactiveHostNames);
    }

    @Override
    public ZekunResult updateHostAppofMiniApp(UpdateHostAppRequest request) {
        // 先检查更新操作权限
        String mappId = request.getMappId();
        if (!hasRightForUpdate(mappId)) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, HAS_NO_RIGHT_VALIDATOR));
        }
        checkMappUnderSite(mappId);
        checkMiniAppStatus(mappId);
        String hostAppId = request.getHostAppIds();
        if (StringUtil.isEmpty(hostAppId)) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, HOST_APP_ID_REQUIRED_VALIDATOR));
        }
        List<String> hostAppIds = Arrays.asList(hostAppId.split(ZekunConst.COMMA));
        // 校验是否存在重复的宿主id
        checkHostAppRepeated(hostAppIds);
        // 校验该站点下宿主是否存在
        List<HostAppBean> existHostAppBySite = checkHostAppExist(hostAppIds);
        // 校验宿主是否存在已禁用状态
        checkHostAppStatus(existHostAppBySite);
        // 校验是否超过最大允许关联宿主数量
        checkHostAppLicense(hostAppIds);
        // 先查出测试版关联的宿主
        VersionInfo testVersion = versionManagementMapper.queryTestVersion(mappId, ZekunContext.getTenantId());
        String testVersionId = "";
        List<String> testHostAppIds = null;
        if (testVersion != null) {
            testVersionId = testVersion.getMappVersionId();
            testHostAppIds = appDao.queryHostAppIdByTestVersionId(testVersionId);
        }
        // 查出体验版关联宿主
        VersionInfo trialVersion = versionManagementMapper.queryTrialVersion(mappId, ZekunContext.getTenantId());
        String trialVersionId = "";
        List<String> trialBindHostAppIds = null;
        if (trialVersion != null) {
            trialVersionId = trialVersion.getMappVersionId();
            trialBindHostAppIds = appDao.queryHostAppIdByTrialVersionId(trialVersionId);
        }
        // 删除已有关联数据
        appDao.deleteMiniAppHostByMappId(mappId);
        // 添加小程序和宿主的关联记录
        insertMiniAppHost(mappId, hostAppIds);
        // 处理测试版本小程序和体验版本小程序关联的宿主应用
        if (CollectionUtils.isNotEmpty(testHostAppIds)) {
            handleTestVersionHostApp(mappId, testHostAppIds, existHostAppBySite, testVersionId);
        }
        if (CollectionUtils.isNotEmpty(trialBindHostAppIds)) {
            handleTrialVersionHostApp(mappId, trialBindHostAppIds, existHostAppBySite, trialVersionId);
        }
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    @Override
    public String queryMappNameById(String mappId) {
        String mappName = appCenterMapper.findMappNameByMappId(mappId);
        if (StringUtils.isEmpty(mappName)) {
            log.error("The mappId {} does not exist!", mappId);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.APP.NOT.EXIST"));
        }

        return mappName;
    }

    /**
     * 处理测试版本小程序关联的宿主应用
     *
     * @param mappId 小程序Id
     * @param testHostAppIds 测试版小程序关联的宿主Id
     * @param hostAppBeans 小程序最终需要绑定的宿主信息
     * @param testVersionId 测试版本Id
     */
    void handleTestVersionHostApp(String mappId, List<String> testHostAppIds, List<HostAppBean> hostAppBeans,
            String testVersionId) {
        // 筛选出小程序仍关联的测试类型宿主
        List<String> newTestHostAppIds = hostAppBeans.stream()
                .filter(item -> StringUtils.equals(HostAppType.TEST.toString(), item.getHostAppType()))
                .map(HostAppBean::getHostAppId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(newTestHostAppIds)) {
            appDao.deleteTestVersionOnAppHost(testVersionId);
            return;
        }
        List<String> hostAppId = testHostAppIds.stream()
                .filter(newTestHostAppIds::contains)
                .collect(Collectors.toList());
        appDao.deleteTestVersionOnAppHost(testVersionId);
        appDao.updateAppHostWithTestVersion(mappId, testVersionId, hostAppId);
    }

    /**
     * 处理体验版本小程序关联的宿主应用
     *
     * @param mappId 小程序Id
     * @param trialBindHostAppIds 体验版小程序原先关联的宿主Id
     * @param hostAppBeans 小程序最终需要绑定的宿主信息
     * @param trialVersionId 体验版本Id
     */
    void handleTrialVersionHostApp(String mappId, List<String> trialBindHostAppIds, List<HostAppBean> hostAppBeans,
            String trialVersionId) {
        // 筛选出小程序仍关联的商用类型宿主
        List<String> newHostAppIds = hostAppBeans.stream()
                .filter(item -> StringUtils.equals(HostAppType.BUSINESS.toString(), item.getHostAppType()))
                .map(HostAppBean::getHostAppId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(newHostAppIds)) {
            appDao.deleteTrialVersionOnAppHost(trialVersionId);
            return;
        }
        List<String> hostAppId = trialBindHostAppIds.stream()
                .filter(newHostAppIds::contains)
                .collect(Collectors.toList());
        appDao.deleteTrialVersionOnAppHost(trialVersionId);
        appDao.updateAppHostWithTrialVersion(mappId, trialVersionId, hostAppId);
    }
}
