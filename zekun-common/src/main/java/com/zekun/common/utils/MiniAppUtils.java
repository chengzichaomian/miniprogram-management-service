/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import java.util.UUID;

/**
 * 生成UUID
 *
 * @ClassName : MiniAppUtils
 * @Description :
 * @author Zekun
 * @since : Created in 2022/3/4 9:26
 * @Version : V1.0
 */
public class MiniAppUtils {
    /**
     * UUID
     *
     * @return String
     */
    public static String getUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
