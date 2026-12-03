/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import lombok.Data;

/**
 * 发布请求
 *
 * @ClassName : AuditActionRequest
 * @Description :
 * @author Zekun
 * @Version : V1.0
 * @since 2022/3/16 18:31
 */
@Data
public class AuditActionRequest {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序版本Id
     */
    private String mappVersionId;
}
