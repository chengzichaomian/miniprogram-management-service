/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.impl;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.file.FileUploader;
import com.zekun.common.file.SecurityUtil;
import com.zekun.common.file.SystemPathUtil;
import com.zekun.common.file.dto.FileItem;
import com.zekun.common.file.dto.MiniPkgProfile;
import com.zekun.common.file.dto.MiniPkgProfileItem;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.ConvertUtils;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.crypto.CryptoException;
import com.zekun.common.utils.crypto.rsa.RsaCryptUtil;
import com.zekun.common.utils.crypto.sha.ShaRawCryptUtil;
import com.zekun.common.utils.crypto.tool.CryptoTool;
import com.zekun.server.bean.MiniAppPackage;
import com.zekun.server.presenter.RecordPkgInfoPresenter;
import com.zekun.server.service.ConfigManagementService;
import com.zekun.server.service.VersionUploadService;
import com.zekun.server.service.storage.StorageInfo;
import com.zekun.server.service.storage.StorageService;
import com.zekun.server.utils.FileUtil;
import com.zekun.server.utils.ZipFileUtil;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.upload.UploadRequestAdapter;
import com.zekun.common.compat.file.SafeFileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * 上传功能
 *
 * @author Zekun
 * @since 2022-03-12
 */
@Service
@Slf4j
@ProcessLog
public class VersionUploadServiceImpl implements VersionUploadService {
    private static final String PACKAGE_CONFIG_FILE = "pkg.json";

    private static final String PACKAGE_DIR = "pkgs";

    @Value("${zekun.upload.checkMode:true}")
    private boolean checkMode;

    @Value("${zekun.upload.subFileTypes}")
    private String subFileTypes;

    @Value("${zekun.upload.storage.rootPath:/tmp}")
    private String rootPath;

    @Autowired
    private StorageService storageService;

    @Autowired
    private RecordPkgInfoPresenter recordPkgInfoPresenter;

    @Autowired
    private ConfigManagementService configManagementService;

    private List<MiniAppPackage> uploadPkg(UploadedFile file, String subDirectory)
            throws Exception {
        log.info("Begin to upload miniapp pkg.");
        String fileName = file.getFilename();
        this.preMiniappPkgCheck(file, fileName);
        File tmpFile = FileUtil.multiFileToTmpFile(file, rootPath);
        // 解压
        String path = tmpFile.getCanonicalPath();
        List<FileItem> fileItemList;
        try {
            fileItemList = ZipFileUtil.parseZipInputStream(path);
        } catch (IllegalArgumentException e) {
            log.error("Zip inputStream exception,support UTF-8 Only: {}.", e.getLocalizedMessage());
            FileUtils.deleteQuietly(tmpFile);
            throw e;
        }
        // fileName和item映射
        HashMap<String, FileItem> fileItemHashMap = new HashMap<>(fileItemList.size());
        for (FileItem item : fileItemList) {
            fileItemHashMap.put(item.getFileName(), item);
        }
        // 分包描述文件
        FileItem configItem = fileItemHashMap.get(PACKAGE_CONFIG_FILE);
        List<MiniAppPackage> miniappPackageList = new ArrayList<>();
        try {
            // 没有pkg.json，迅盟大包模式
            if (configItem == null) {
                log.info("Compatible with the big software package mode.");
                bigPkgUpload(tmpFile, subDirectory, miniappPackageList);
            } else {
                try (ByteArrayOutputStream byteArrayOutputStream = configItem.getOutputStream()) {
                    // pkg.json文件校验
                    MiniPkgProfile miniPkgProfile = FileUploader.convertPkgConfObj(byteArrayOutputStream);
                    // 包结构异常,直接抛异常
                    FileUploader.validator(miniPkgProfile);
                    // 分包场景，校验总包大小
                    FileUploader.validatorPkgSize(fileItemList);
                    miniappPackageList = subScenarioUpload(fileItemHashMap, miniPkgProfile, subDirectory);
                }
            }
        } catch (ZekunRuntimeException exception) {
            FileUtils.deleteQuietly(tmpFile);
            throw exception;
        }
        // 删除临时文件
        FileUtils.deleteQuietly(tmpFile);
        return miniappPackageList;
    }

    private void bigPkgUpload(File tmpFile, String subDirectory, List<MiniAppPackage> miniappPackageList) throws IOException {
        MiniPkgProfileItem miniPkgProfileItem = new MiniPkgProfileItem();
        miniPkgProfileItem.setPkgType(ZekunConst.FILE_TYPE_PRIMARY);
        miniPkgProfileItem.setRoot(ZekunConst.ROOT_NAME_PRIMARY);
        MiniAppPackage miniAppPackage = uploadSinglePkg(tmpFile, subDirectory, miniPkgProfileItem);
        if (miniAppPackage == null) {
            log.error("upload file failed.");
        }
        miniappPackageList.add(miniAppPackage);
    }

    private List<MiniAppPackage> subScenarioUpload(HashMap<String, FileItem> fileItemHashMap, MiniPkgProfile miniPkgProfile, String subDirectory) throws IOException {
        List<MiniPkgProfileItem> profileItems = FileUploader.getProfileList(miniPkgProfile);
        List<MiniAppPackage> miniAppPackages = new ArrayList<>();
        if (CollectionUtils.isEmpty(profileItems)) {
            return miniAppPackages;
        }
        for (MiniPkgProfileItem profileItem : profileItems) {
            FileItem fileItem = fileItemHashMap.get(profileItem.getPackageName());
            if (fileItem == null) {
                throw new ZekunRuntimeException(
                        ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.PACKAGE.NOT.EXIST"));
            }
            String tmpFileName = MiniAppUtils.getUUID() + "." + FileNameUtils.getExtension(
                    profileItem.getPackageName());
            File tmpFile = SafeFileUtils.getFile(rootPath, tmpFileName);
            SystemPathUtil.createFile(tmpFile);
            // 将outputStream写入到tmpFile里
            FileUtils.copyInputStreamToFile(new ByteArrayInputStream(fileItem.getOutputStream().toByteArray()),
                    tmpFile);
            MiniAppPackage miniAppPackage = uploadSinglePkg(tmpFile, subDirectory, profileItem);
            if (miniAppPackage == null) {
                log.error("upload single pkg failed.");
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                        "ZEKUN.UPLOAD.ERROR"));
            }
            miniAppPackages.add(miniAppPackage);
        }
        return miniAppPackages;
    }

    /**
     * 上传单个小程序包文件
     *
     * @param file         文件
     * @param subDirectory 文件子目录
     * @param profileItem  MiniPkgProfileItem
     * @return 包信息
     * @throws IOException IO异常
     */
    private MiniAppPackage uploadSinglePkg(File file, String subDirectory, MiniPkgProfileItem profileItem) throws IOException {
        MiniAppPackage miniAppPackage = new MiniAppPackage();
        if (ZekunConfigContext.get().getUploadSignature()) {
            log.info("Signing MiniApp Package.");
            try {
                // 计算文件hash值
                String hash = ShaRawCryptUtil.fileSha256RetRaw(file);
                // 获取私钥信息并解密
                String privateKey = CryptoTool.decrypt(configManagementService.getConfigInfoByName(ZekunConst.PRIVATE_KEY).getConfigValue());
                // 获取公钥
                String publicKey = configManagementService.getConfigInfoByName(ZekunConst.PUBLIC_KEY).getConfigValue();
                miniAppPackage.setPublicKey(publicKey);
                // 签名
                String digest = RsaCryptUtil.signRSAWithPSS(hash, privateKey);
                miniAppPackage.setDigest(digest);
            } catch (GeneralSecurityException | CryptoException ge) {
                return null;
            }
        }
        miniAppPackage.setFileName(file.getName());
        miniAppPackage.setFileSize(file.length());
        miniAppPackage.setFileType(profileItem.getPkgType());
        miniAppPackage.setRoot(profileItem.getRoot());
        StorageInfo result = storageService.upload(file, subDirectory);
        if (result == null) {
            return null;
        }
        miniAppPackage.setStorageInfo(result);
        return miniAppPackage;
    }

    private void preMiniappPkgCheck(UploadedFile file, String fileName) throws IOException {
        List<String> supportTypes = Arrays.asList("zip");
        FileUploader fileUploader = FileUploader.of(file, fileName).checkPkg(supportTypes);
        fileUploader.checkUncompress(checkMode, subFileTypes.split(","));
    }

    /**
     * 上传小程序包实现
     *
     * @param srcReq UploadRequestAdapter
     * @return ZekunResult
     */
    private ZekunResult uploadMiniAppPkg(UploadRequestAdapter srcReq) {
        String mappId = srcReq.getParameter("mappId");
        UploadedFile file = srcReq.getMultipartFiles()[0];
        List<MiniAppPackage> pkgFile;
        try {
            // 上传小程序包
            StringBuilder subDir = new StringBuilder();
            subDir.append(mappId);
            subDir.append(ZekunConst.PATH_SEPARATOR);
            subDir.append(PACKAGE_DIR);
            pkgFile = uploadPkg(file, subDir.toString());
        } catch (ZekunRuntimeException zekunRuntimeException) {
            return zekunRuntimeException.getResult();
        } catch (Exception ex) {
            log.error("Upload package fail.");
            PrintStackTrace.printCallList(ex);
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR");
        }

        return ZekunResultBuilder.successWithData(pkgFile, ZekunResultType.SUCCESS);
    }

    /**
     * 上传版本包
     *
     * @param request HttpServletRequest
     * @param resp    HttpServletResponse
     * @return ZekunResult
     */
    @Override
    public ZekunResult uploadVersion(HttpServletRequest request, HttpServletResponse resp) {
        if (request == null) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        // 文件处理
        UploadRequestAdapter srcReq = UploadRequestAdapter.wrap(request);
        if (srcReq == null || srcReq.getMultipartFiles() == null || srcReq.getMultipartFiles().length == 0) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.FILE.EMPTY");
        }
        SecurityUtil.setSecurityResponseHeader(resp);
        // step1:上传包
        ZekunResult uploadResult = uploadMiniAppPkg(srcReq);
        if (uploadResult.getType() != ZekunResultType.SUCCESS) {
            log.error("upload packages error.");
            return uploadResult;
        }
        // step2：记录包信息
        List<MiniAppPackage> miniAppPackages = ConvertUtils.objectToList(uploadResult.getData(), MiniAppPackage.class);
        ZekunResult result = recordPkgInfoPresenter.recordPkgInfo(miniAppPackages, srcReq.getParameter("mappId"),
                srcReq.getParameter("version"), srcReq.getParameter("versionDesc"));
        if (result.getType() != ZekunResultType.SUCCESS) {
            List<String> objectKeys = new ArrayList<>(miniAppPackages.size());
            for (MiniAppPackage packageInfo : miniAppPackages) {
                objectKeys.add(packageInfo.getStorageInfo().getMappObjectKey());
            }
            storageService.deleteFilesByKeys(objectKeys, 0);
            log.error("record packages info error.");
            return result;
        }
        return ZekunResultBuilder.successWithData(result.getData(), ZekunResultType.SUCCESS);
    }
}
