/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.bean.versionmanagement;

import lombok.Data;

/**
 * 删除小程序开发版本请求体
 *
 * @since 2022-3-22
 */
@Data
public class DeleteDevelopVersionRequest {
    private String mappVersionId;
}
