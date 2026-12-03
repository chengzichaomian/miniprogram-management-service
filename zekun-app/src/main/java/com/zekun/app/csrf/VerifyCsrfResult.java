/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.csrf;

import lombok.Data;

/**
 * csrf校验结果
 *
 * @since 2022-07-23
 */
@Data
public class VerifyCsrfResult {
    private String resCode;
    private String resMsg;
    private String result;
}
