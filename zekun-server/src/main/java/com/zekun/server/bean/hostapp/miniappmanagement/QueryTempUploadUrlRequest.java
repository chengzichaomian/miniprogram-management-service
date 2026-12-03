/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.hostapp.miniappmanagement;

import lombok.Data;

/**
 * 查询临时上传 URL 请求体
 *
 * @since 2022-11-11
 */
@Data
public class QueryTempUploadUrlRequest {
    /**
     * 需要上传的文件名
     */
    private String fileName;
}
