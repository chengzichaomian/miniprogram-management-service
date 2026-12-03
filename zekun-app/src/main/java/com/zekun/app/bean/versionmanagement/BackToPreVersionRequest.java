/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import lombok.Data;

/**
 * 回退到前一版本
 *
 * @since 2022-3-25
 */
@Data
public class BackToPreVersionRequest {
    /**
     * 小程序Id
     */
    private String mappId;

    /**
     * 小程序版本Id
     */
    private String mappVersionId;

    /**
     * 上一版本ID
     */
    private String lastVersionId;
}
