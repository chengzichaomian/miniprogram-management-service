/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.result;

import lombok.Getter;
import lombok.Setter;

/**
 * 结果类
 *
 * @since 2022-02-11
 */
@Getter
@Setter
public class ZekunResult<T> {
    private ZekunResultType type;
    private String message;
    private T data;

    public ZekunResult(ZekunResultType type, String message, T data) {
        this.type = type;
        this.message = message;
        this.data = data;
    }

    // 建议5.4 构造方法如果参数较多，尽量重用
    // 多个构造方法，参数较少的，可以重用参数更多的构造方法

    public ZekunResult() {
        this(null, null, null);
    }
}
