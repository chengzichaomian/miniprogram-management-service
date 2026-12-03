/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file;

import com.zekun.common.utils.SpringUtils;

import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.core.env.Environment;

/**
 * 文件上传相关的配置读取工具。
 *
 * <p>配置统一来自 Spring 的 {@link Environment}（application.yml / 环境变量 / 启动参数），
 * 未配置时回落到内置默认值，保证开箱即用。
 *
 * @since 2022-03-11
 */
public final class FileConfigUtils {
    private static final String ZEKUN_PKG_MAX_SIZE_KEY = "zekun.pkg.max_size";

    private static final String ZEKUN_SINGLE_PKG_MAX_SIZE_KEY = "zekun.single.pkg.max_size";

    private static final String ZEKUN_TOTAL_PKG_MAX_SIZE_KEY = "zekun.total.pkg.max_size";

    private static final String PKG_MAX_FILE_NUMBER_KEY = "zekun.pkg.file.max_number";

    private static final String ZEKUN_UPLOAD_ZIP_MAX_SIZE = "zekun.upload.zip.max.size";

    private static final String ZEKUN_UPLOAD_FILE_TYPE_CUSTOME = "zekun.upload.file.type.customization";

    /** 整包解压上限 100MB，用于防御 zip 炸弹。 */
    private static final long ZEKUN_PKG_DEFAULT_MAX_SIZE = 104857600L;

    /** 单包上限 2MB。 */
    private static final long ZEKUN_SINGLE_PKG_DEFAULT_MAX_SIZE = 2097152L;

    /** 分包总和上限 20MB。 */
    private static final long ZEKUN_TOTAL_PKG_DEFAULT_MAX_SIZE = 20971520L;

    /** 包内文件数上限。 */
    private static final long PKG_MAX_FILE_DEFAULT_NUMBER = 1024L;

    /** 上传 zip 体积上限 20MB。 */
    private static final long ZEKUN_UPLOAD_ZIP_DEFAULT_MAX_SIZE = 20971520L;

    private FileConfigUtils() {
    }

    private static String getString(String key, String defaultValue) {
        try {
            Environment env = SpringUtils.getBean(Environment.class);
            return env.getProperty(key, defaultValue);
        } catch (Exception e) {
            // 单元测试或非 Spring 环境下直接取系统属性
            return System.getProperty(key, defaultValue);
        }
    }

    /**
     * 整包解压后允许的最大字节数。
     *
     * @return 上限字节数
     */
    public static long getPkgMaxSize() {
        return NumberUtils.toLong(getString(ZEKUN_PKG_MAX_SIZE_KEY, String.valueOf(ZEKUN_PKG_DEFAULT_MAX_SIZE)));
    }

    /**
     * 单个子包允许的最大字节数。
     *
     * @return 上限字节数
     */
    public static long getZekunSinglePkgMaxSize() {
        return NumberUtils.toLong(
                getString(ZEKUN_SINGLE_PKG_MAX_SIZE_KEY, String.valueOf(ZEKUN_SINGLE_PKG_DEFAULT_MAX_SIZE)));
    }

    /**
     * 所有子包合计允许的最大字节数。
     *
     * @return 上限字节数
     */
    public static long getZekunTotalPkgMaxSize() {
        return NumberUtils.toLong(
                getString(ZEKUN_TOTAL_PKG_MAX_SIZE_KEY, String.valueOf(ZEKUN_TOTAL_PKG_DEFAULT_MAX_SIZE)));
    }

    /**
     * 包内允许的最大文件数。
     *
     * @return 文件数上限
     */
    public static long getPkgMaxFileNumber() {
        return NumberUtils.toLong(getString(PKG_MAX_FILE_NUMBER_KEY, String.valueOf(PKG_MAX_FILE_DEFAULT_NUMBER)));
    }

    /**
     * 上传 zip 包允许的最大字节数。
     *
     * @return 上限字节数
     */
    public static long getUploadZipMaxSize() {
        return NumberUtils.toLong(
                getString(ZEKUN_UPLOAD_ZIP_MAX_SIZE, String.valueOf(ZEKUN_UPLOAD_ZIP_DEFAULT_MAX_SIZE)));
    }

    /**
     * 自定义文件头映射，格式 {@code 扩展名:MIME}，多组用分号分隔。
     *
     * @return 映射串，未配置返回空串
     */
    public static String getCustomTypeMapping() {
        return getString(ZEKUN_UPLOAD_FILE_TYPE_CUSTOME, "");
    }
}
