/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file;

import com.zekun.common.compat.file.SafeFileUtils;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.Locale;

/**
 * 功能描述
 *
 * @since 2022-03-12
 */
@Slf4j
public class SystemPathUtil {
    /**
     * 获取系统数据文件目录
     *
     * @param rootPath String
     * @param fileName 文件名
     * @return 系统数据文件目录
     */
    public static String getSystemPath(String rootPath, String fileName) {
        if (StringUtils.isEmpty(rootPath)) {
            rootPath = System.getProperty("user.dir");
        }
        String userDirTemp = rootPath;
        if (userDirTemp.toLowerCase(Locale.ENGLISH).endsWith("bin")) {
            File file = SafeFileUtils.getFile(rootPath);
            rootPath = file.getParent();
        }

        String filePath = rootPath;
        if (null != filePath) {
            try {
                filePath = URLDecoder.decode(filePath, "utf-8");
                // Windows系统处理文件路径
                if (isWinSys()) {
                    File file = SafeFileUtils.getFile(filePath);
                    filePath = file.getCanonicalPath();
                    filePath += File.separator + fileName;
                    return filePath;
                }
                if (!StringUtils.isEmpty(filePath) && filePath.endsWith(File.separator)) {
                    filePath += fileName;
                } else {
                    filePath += File.separator + fileName;
                }

                File file = SafeFileUtils.getFile(filePath);
                filePath = file.getPath();
            } catch (IOException e) {
                filePath = "";
            }
        }

        return filePath;
    }

    /**
     * 安全创建文件
     *
     * @param targetFile 目标文件
     * @throws IOException IO 异常
     */
    public static void createFile(File targetFile) throws IOException {
        if (null != targetFile.getParent()) {
            if (!targetFile.exists()) {
                File dir = SafeFileUtils.getFile(targetFile.getParent());
                if (dir.mkdirs()) {
                    log.info("uploadFile mkdirs success");
                }
                if (targetFile.createNewFile()) {
                    log.info("uploadFile createNewFile success");
                }
            }
        } else {
            log.error("get parentFile is empty, uploadFile fail");
        }
    }

    /**
     * 操作系统判断
     *
     * @return boolean
     */
    public static boolean isWinSys() {
        return System.getProperty("os.name").toLowerCase(Locale.ENGLISH).contains("window");
    }
}