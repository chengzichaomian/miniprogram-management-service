/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.exception;

import com.zekun.common.result.ZekunResult;

/**
 * 运行时异常
 *
 * @since 2022-03-11
 */
public class ZekunRuntimeException extends RuntimeException {
    /**
     * ZekunResult
     */
    protected transient ZekunResult result;

    /**
     * Result exception
     *
     * @param result result
     */
    public ZekunRuntimeException(ZekunResult result) {
        super(result != null ? result.getMessage() : "");
        this.result = result;
    }

    /**
     * Result exception
     *
     * @param result result
     * @param resultMessage result message
     */
    public ZekunRuntimeException(ZekunResult result, String resultMessage) {
        super(resultMessage);
        this.result = result;
    }

    /**
     * Gets result *
     *
     * @return the result
     */
    public ZekunResult getResult() {
        return result;
    }
}
