/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.csrf;

import lombok.Data;

/**
 * 获取csrf结果
 *
 * @since 2022-07-23
 */
@Data
public class FetchCsrfResult {
    private String resCode;
    private String resMsg;
    private String result;
}
