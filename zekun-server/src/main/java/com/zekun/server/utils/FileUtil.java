/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.utils;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunRuntimeException;
import com.zekun.common.file.SystemPathUtil;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.compat.upload.UploadedFile;
import com.zekun.common.compat.file.SafeFileUtils;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.compress.utils.FileNameUtils;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;

/**
 * 文件工具类
 *
 * @since 2022-4-12
 */
@Slf4j
public abstract class FileUtil {
    /**
     * Close quietly *
     *
     * @param closeable closeable
     */
    public static void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException ex) {
                log.error("close fail.");
                PrintStackTrace.printCallList(ex);
            }
        }
    }

    /**
     * 文件格式转换
     *
     * @param file secure multipartFile
     * @param rootPath 临时文件根路径
     * @return File
     * @throws IOException IO异常
     */
    public static File multiFileToTmpFile(UploadedFile file, String rootPath) throws IOException {
        String fileName = file.getFilename();
        String systemUploadPath = SystemPathUtil.getSystemPath(rootPath, "");
        String tmpFileName = MiniAppUtils.getUUID() + "." + FileNameUtils.getExtension(fileName);
        File tmpFile = SafeFileUtils.getFile(systemUploadPath, tmpFileName);
        if (tmpFile == null) {
            throw new ZekunRuntimeException(
                    ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.UPLOAD.FILE.EMPTY"));
        }
        SystemPathUtil.createFile(tmpFile);
        file.copyTo(tmpFile);
        return tmpFile;
    }
}
