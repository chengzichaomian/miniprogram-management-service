/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import lombok.Data;

/**
 * 版本公共信息
 *
 * @since 2022-3-10
 */

@Data
public class Version {
    private String mappVersionId;

    private String mappId;

    private String version;

    private String accountName;

    private String uploadAccountId;

    private String versionDesc;
}
