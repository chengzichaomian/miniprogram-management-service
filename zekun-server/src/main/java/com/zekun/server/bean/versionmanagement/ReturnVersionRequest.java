/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import lombok.Data;

/**
 * 返回版本信息
 *
 * @ClassName : ReturnVersionRequest
 * @Description :
 * @author Zekun
 * @since 2022/3/22 17:06
 * @Version : V1.0
 */
@Data
public class ReturnVersionRequest {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序版本Id
     */
    private String mappVersionId;
}
