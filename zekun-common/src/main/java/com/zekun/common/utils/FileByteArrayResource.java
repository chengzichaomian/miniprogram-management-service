/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import com.zekun.common.compat.upload.UploadedFile;

import org.springframework.core.io.ByteArrayResource;

import java.io.IOException;

/**
 * 把上传文件包装为 Spring 的 ByteArrayResource，便于在 RestTemplate 中作为 multipart 内容发送。
 *
 * @since 2022-06-07
 */
public class FileByteArrayResource extends ByteArrayResource {
    private final UploadedFile file;

    /**
     * 构造函数。
     *
     * @param file formData 中的文件
     * @throws IllegalArgumentException 读取失败
     */
    public FileByteArrayResource(UploadedFile file) {
        super(readBytes(file));
        this.file = file;
    }

    private static byte[] readBytes(UploadedFile file) {
        try {
            return file.get();
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read uploaded file.", e);
        }
    }

    @Override
    public String getFilename() {
        return file.getFilename();
    }
}
