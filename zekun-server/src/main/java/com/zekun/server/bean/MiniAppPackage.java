/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import com.zekun.common.utils.InstantDeserializer;
import com.zekun.common.utils.InstantSerializer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import com.zekun.server.service.storage.StorageInfo;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.Instant;

/**
 * 小程序包
 *
 * @since 2022-3-16
 */
@Data
@Accessors(chain = true)
public class MiniAppPackage {
    /**
     * 文件ID
     */
    private String mappFileId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 小程序版本ID
     */
    private String mappVersionId;

    /**
     * 小程序ID
     */
    private String mappId;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 从存储表中查询到的文件路径
     */
    private String filePath;

    /**
     * 文件存储信息
     */
    private StorageInfo storageInfo;

    /**
     * 文件类型: 0 主包 1子包
     */
    private Integer fileType;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 分包根路径
     */
    private String root;

    /**
     * 摘要
     */
    private String digest;

    /**
     * 公钥信息
     */
    @ToString.Exclude
    private String publicKey;

    /**
     * 创建人ID
     */
    private String createAccountId;

    /**
     * 创建日期
     */
    @JsonSerialize(using = InstantSerializer.class)
    @JsonDeserialize(using = InstantDeserializer.class)
    private Instant createTime;
}
