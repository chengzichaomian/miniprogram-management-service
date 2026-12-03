/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.utils;

import com.zekun.common.file.dto.FileItem;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.compat.file.SafeFileUtils;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * zip文件工具类
 *
 * @since 2022-4-12
 */
@Slf4j
@ProcessLog
public class ZipFileUtil {
    private static final int BUFFER_SIZE = 1024;

    private static final int STOP_READ_SIGN = -1;

    private ZipFileUtil() {}

    /**
     * 解压文件
     *
     * @param srcPath 目标路径
     * @return 解压后的文件
     * @throws IOException 异常处理
     * @since 2022-4-12
     */
    public static List<FileItem> parseZipInputStream(String srcPath) throws IOException {
        File srcFile = SafeFileUtils.getFile(srcPath);
        if (!srcFile.exists()) {
            log.error("file is not exist");
            throw new IOException("file is not exist");
        }
        List<FileItem> fileItemList = new ArrayList<>();
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(srcFile);
            Enumeration entries = zipFile.entries();
            ZipEntry entry;
            while (entries.hasMoreElements()) {
                entry = (ZipEntry) entries.nextElement();
                if (!entry.isDirectory()) {
                    fileItemList.add(generateFileItem(entry, zipFile));
                }
            }
            return fileItemList;
        } catch (IOException e) {
            log.error("zipFile is empty");
            PrintStackTrace.printCallList(e);
        } finally {
            FileUtil.closeQuietly(zipFile);
        }
        return fileItemList;
    }

    /**
     * 组装fileitem
     *
     * @param entry entry
     * @param zipFile zipFile
     * @return FileItem
     * @since 2022-4-12
     */
    private static FileItem generateFileItem(ZipEntry entry, ZipFile zipFile) {
        FileItem item = new FileItem();
        item.setFileName(entry.getName());
        item.setFileSize(entry.getSize());
        try (InputStream inputStream = zipFile.getInputStream(entry);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(byteArrayOutputStream, BUFFER_SIZE)) {
            byte[] byteTemp = new byte[BUFFER_SIZE];
            int len;
            while ((len = inputStream.read(byteTemp, 0, BUFFER_SIZE)) != STOP_READ_SIGN) {
                bufferedOutputStream.write(byteTemp, 0, len);
            }
            bufferedOutputStream.flush();
            item.setOutputStream(byteArrayOutputStream);
            FileUtil.closeQuietly(inputStream);
        } catch (IOException e) {
            log.error("file is not exist.");
            PrintStackTrace.printCallList(e);
        }
        return item;
    }
}
