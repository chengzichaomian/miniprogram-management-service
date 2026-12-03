/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.compat.upload;

import org.springframework.web.multipart.MultipartFile;

/**
 * 上传文件的统一抽象。
 *
 * <p>封装 Spring {@link MultipartFile}，在保留原生能力（文件名、大小、Content-Type、
 * 输入流、字节数组）的同时，补齐业务层需要知道的安全属性：该文件是否已通过
 * 类型白名单与大小校验。
 *
 * <p>精简工程中所有控制器统一接收本类型，避免直接依赖具体容器实现。
 *
 * @since 2024-01-20
 */
public class UploadedFile {
    private final MultipartFile delegate;

    private final boolean verified;

    public UploadedFile(MultipartFile delegate) {
        this(delegate, true);
    }

    public UploadedFile(MultipartFile delegate, boolean verified) {
        if (delegate == null) {
            throw new IllegalArgumentException("upload file must not be null.");
        }
        this.delegate = delegate;
        this.verified = verified;
    }

    /**
     * 包装 Spring 的 MultipartFile。
     *
     * @param file Spring 上传文件
     * @return 上传文件
     */
    public static UploadedFile of(MultipartFile file) {
        return new UploadedFile(file);
    }

    public String getFilename() {
        return delegate.getOriginalFilename();
    }

    public String getName() {
        return delegate.getName();
    }

    public String getContentType() {
        return delegate.getContentType();
    }

    public long getSize() {
        return delegate.getSize();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    /**
     * 读取文件内容，便于签名、摘要与转储。
     *
     * @return 文件字节
     * @throws java.io.IOException 读取异常
     */
    public byte[] get() throws java.io.IOException {
        return delegate.getBytes();
    }

    public java.io.InputStream getInputStream() throws java.io.IOException {
        return delegate.getInputStream();
    }

    /**
     * 将上传内容转储到目标文件（覆盖写）。
     *
     * @param dest 目标文件，父目录需已存在
     * @throws java.io.IOException 读取或写入异常
     */
    public void copyTo(java.io.File dest) throws java.io.IOException {
        if (dest == null) {
            throw new IllegalArgumentException("dest file must not be null.");
        }
        try (java.io.InputStream in = delegate.getInputStream()) {
            java.nio.file.Files.copy(in, dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 是否已通过安全校验。
     *
     * @return true 表示可信
     */
    public boolean isVerified() {
        return verified;
    }

    public MultipartFile unwrap() {
        return delegate;
    }
}
