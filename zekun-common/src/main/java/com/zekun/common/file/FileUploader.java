/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.file.dto.FileItem;
import com.zekun.common.file.dto.MiniPkgProfile;
import com.zekun.common.file.dto.MiniPkgProfileItem;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.json.JsonUtil;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.file.SafeFileUtils;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 文件上传工具类
 *
 * @author Zekun
 * @since 2022-03-11
 */
@Slf4j
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FileUploader {
    /**
     * 支持的上传文件类型
     */
    private static final List<String> IMG_FILE_TYPES = Collections.unmodifiableList(
            Arrays.asList("image/png", "image/jpg", "image/jpeg"));

    private static final List<String> PKG_FILE_TYPES = Collections.unmodifiableList(
            Arrays.asList("application/zip",  // --
                    "application/gzip",  // --
                    "application/x-gzip",  // --
                    "application/x-tar", // --
                    "application/x-compressed-tar",  // --
                    "application/x-zip-compressed"));

    private final UploadedFile uploadFile;

    private final String fileName;

    private final String extName;

    /**
     * 生成Uploader对象
     *
     * @param uploadFile 上传的文件
     * @param fileName 文件名
     * @return FileUploader file uploader
     */
    public static FileUploader of(UploadedFile uploadFile, String fileName) {
        return new FileUploader(uploadFile, fileName, FileNameUtils.getExtension(fileName));
    }

    /**
     * 基本检查
     *
     * @param supportExtTypes 支持类型
     * @return FileUploader file uploader
     */
    public FileUploader checkImg(List<String> supportExtTypes) {
        checkSize(ZekunConfigContext.get().getImageMaxSize());
        checkContentType(IMG_FILE_TYPES);
        checkExtType(supportExtTypes);
        return this;
    }

    /**
     * 基本检查
     *
     * @param supportExtTypes 支持类型
     * @return FileUploader file uploader
     */
    public FileUploader checkPkg(List<String> supportExtTypes) {
        long maxSize = FileConfigUtils.getUploadZipMaxSize();
        checkSize(maxSize);
        checkContentType(PKG_FILE_TYPES);
        checkExtType(supportExtTypes);
        return this;
    }

    /**
     * check size
     *
     * @param maxSize 大小上限
     */
    public void checkSize(long maxSize) {
        if (uploadFile.getSize() > maxSize) {
            log.error("File size is wrong, must be less then " + maxSize);
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.SIZE.NUMBER.ERROR"));
        }
    }

    private void checkContentType(List<String> supportContTypes) {
        if (StringUtils.isEmpty(uploadFile.getContentType())) {
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.TYPE.EMPTY"));
        }

        if (!supportContTypes.contains(StringUtils.lowerCase(uploadFile.getContentType()))) {
            log.error("Parameter [contentType] format error, only support " + supportContTypes
                    + " file.But upload file's content type is " + uploadFile.getContentType());
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.TYPE.UNSUPPORT"));
        }
    }

    private void checkExtType(List<String> supportExtTypes) {
        if (!supportExtTypes.contains(StringUtils.lowerCase(extName))) {
            log.error("Parameter [filename] format error, only support " + supportExtTypes + " file.");
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.TYPE.UNSUPPORT"));
        }
    }

    /**
     * Check uncompress file uploader.
     *
     * @param checkSubFileByWhiteList the check sub file by white list
     * @param subFileTypes the sub file types
     * @return the file uploader
     * @throws IOException the io exception
     */
    public FileUploader checkUncompress(boolean checkSubFileByWhiteList, String[] subFileTypes) throws IOException {
        boolean isNeedDecompression = this.isCompressedFile(fileName);
        // 大小，类型，压缩等检查
        if (!isNeedDecompression) {
            return this;
        }
        setCustomTypeMapping();
        try (InputStream inputStream = uploadFile.getInputStream()) {
            String checkRet = SafeFileUtils.checkInputStream(inputStream, fileName, extName,
                    FileConfigUtils.getPkgMaxSize(), null, checkSubFileByWhiteList, subFileTypes);
            if (!"0".equals(checkRet)) {
                throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL,
                        FileSystemUtil.getUsFileCheckResult(checkRet,
                                StringUtils.join(subFileTypes, ZekunConst.COMMA))));
            }
        }
        return this;
    }

    private void setCustomTypeMapping() {
        String customTypeMapping = FileConfigUtils.getCustomTypeMapping();
        if (StringUtils.isEmpty(customTypeMapping)) {
            log.info("Using default fileTypeMap.");
            return;
        }
        String[] customTypeMappingList = customTypeMapping.split(";");
        for (String fileHeader : customTypeMappingList) {
            if (StringUtils.isEmpty(fileHeader)) {
                log.error("customTypeMapping config error: " + fileHeader);
                continue;
            }
            String[] fileType = fileHeader.split(":");
            if (fileType.length == 0) {
                log.error("fileType config error.");
                continue;
            }
            SafeFileUtils.setFileHeader(fileType[0], fileType[1]);
        }
    }

    private boolean isCompressedFile(String fileName) {
        if (StringUtils.isEmpty(fileName)) {
            return false;
        }
        String str = StringUtils.lowerCase(fileName);
        if (str.endsWith(".tar.gz") || str.endsWith(".tgz") || str.endsWith(".tar")) {
            return true;
        }
        return str.endsWith(".zip");
    }

    /**
     * 分包场景校验，
     * 总包不超过20MB，单包不超过2M
     * 文件数目不允许超过1024
     *
     * @param fileItemList fileItemList
     */
    public static void validatorPkgSize(List<FileItem> fileItemList) {
        long maxFileNumber = FileConfigUtils.getPkgMaxFileNumber();
        if (fileItemList.size() > (maxFileNumber + 1)) {
            log.error("Total sub packages is wrong, must be less then " + maxFileNumber);
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.SIZE.NUMBER.ERROR"));
        }
        long totalSize = 0L;
        for (FileItem item : fileItemList) {
            validatorSinglePkgSize(item.getFileSize());
            totalSize += item.getFileSize();
            long totalMaxSize = FileConfigUtils.getZekunTotalPkgMaxSize();
            if (totalSize > totalMaxSize) {
                log.error("TotalSize is wrong, must be less then " + totalMaxSize);
                throw new ZekunRuntimeException(
                        ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.SIZE.NUMBER.ERROR"));
            }
        }
    }

    /**
     * 校验单包大小
     *
     * @param fileSize 文件大小
     */
    private static void validatorSinglePkgSize(long fileSize) {
        long maxSize = FileConfigUtils.getZekunSinglePkgMaxSize();
        if (fileSize > maxSize) {
            log.error("File size is wrong, must be less then " + maxSize);
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.SIZE.NUMBER.ERROR"));
        }
    }

    /**
     * 配置文件流转换
     *
     * @param stream 文件流
     * @return 配置文件信息
     * @since 2022-4-12
     */
    public static MiniPkgProfile convertPkgConfObj(ByteArrayOutputStream stream) {
        MiniPkgProfile miniPkgProfile = null;
        try {
            String str = stream.toString(StandardCharsets.UTF_8.name());
            miniPkgProfile = JsonUtil.json2obj(str, MiniPkgProfile.class);
        } catch (IOException e) {
            log.error("Upload package error.");
            PrintStackTrace.printCallList(e);
            throw new ZekunRuntimeException(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.ERROR"));
        }
        return miniPkgProfile;
    }

    /**
     * 配置文件校验 pkg.json校验
     *
     * @param pkgProfile 配置文件信息
     * @since 2022-4-12
     */
    public static void validator(MiniPkgProfile pkgProfile) {
        // 1. 主包不允许为空
        MiniPkgProfileItem mainPkg = pkgProfile.getMainPackage();
        if (mainPkg == null || StringUtils.isBlank(mainPkg.getPackageName())) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.MAIN.CONF.ERROR"));
        }
        if (pkgProfile.getSubPackages() == null) {
            log.info("No sub packages.");
            return;
        }
        // 2. 子包如果存在，则root 和 packageName 不允许为空
        for (MiniPkgProfileItem item : pkgProfile.getSubPackages()) {
            if (StringUtils.isBlank(item.getPackageName()) || StringUtils.isBlank(item.getRoot())) {
                throw new ZekunRuntimeException(
                        ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.SUB.CONF.ERROR"));
            }
        }
    }

    /**
     * 获取配置信息
     *
     * @param pkgProfile pkgProfile
     * @return pkgProfileItems
     * @since 2022-4-12
     */
    public static List<MiniPkgProfileItem> getProfileList(MiniPkgProfile pkgProfile) {
        List<MiniPkgProfileItem> pkgProfileItems = new ArrayList<>();
        MiniPkgProfileItem mainPackage = pkgProfile.getMainPackage();
        if (mainPackage != null) {
            mainPackage.setPkgType(ZekunConst.FILE_TYPE_PRIMARY);
            mainPackage.setRoot(ZekunConst.ROOT_NAME_PRIMARY);
            pkgProfileItems.add(mainPackage);
        }
        List<MiniPkgProfileItem> subPackages = pkgProfile.getSubPackages();
        if (!CollectionUtils.isEmpty(subPackages)) {
            for (MiniPkgProfileItem item : subPackages) {
                item.setPkgType(ZekunConst.FILE_TYPE_SUB);
                pkgProfileItems.add(item);
            }
        }
        return pkgProfileItems;
    }
}
