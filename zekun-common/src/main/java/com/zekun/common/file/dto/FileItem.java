/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file.dto;

import java.io.ByteArrayOutputStream;

import lombok.Data;

/**
 * File Item
 *
 * @since 2022-4-12
 */

@Data
public class FileItem {
    private String fileName;

    private long fileSize;

    private ByteArrayOutputStream outputStream;
}
