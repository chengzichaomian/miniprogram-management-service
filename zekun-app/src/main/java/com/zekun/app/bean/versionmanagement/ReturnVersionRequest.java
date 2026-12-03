/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import lombok.Data;

/**
 * 版本信息
 *
 * @since Created in 2022/3/22 15:59
 * @Version V1.0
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
