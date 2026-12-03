/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean.versionmanagement;

import lombok.Data;

/**
 * @ClassName : BackToPreVersionRequest
 * @Description :
 * @author Zekun
 * @Date : Created in 2022/3/25 16:44
 * @Version : V1.0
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
