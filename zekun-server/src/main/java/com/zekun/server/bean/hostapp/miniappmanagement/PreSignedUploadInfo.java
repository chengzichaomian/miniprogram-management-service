/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import com.zekun.server.enums.StorageType;

import org.springframework.http.HttpMethod;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 用于临时上传的预签名信息
 *
 * @since 2022-11-14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PreSignedUploadInfo {
    /**
     * 存储数据库类型
     */
    private StorageType type;

    /**
     * HTTP方法
     */
    private HttpMethod method;

    /**
     * 用于临时上传的URL
     */
    private String url;

    /**
     * 用于临时上传的请求头
     */
    private Map<String, String> headers;

    /**
     * 用于临时上传的formData
     */
    private Map<String, String> formData;
}
