/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.exception;

import com.zekun.common.result.ZekunResult;

/**
 * 异常类
 *
 * @since 2022-03-05
 */
public class ZekunException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * ZekunResult
     */
    protected transient ZekunResult result;

    /**
     * ZekunException
     */
    public ZekunException() {
        super();
    }

    /**
     * Resource manager exception
     *
     * @param result ZekunResult
     */
    public ZekunException(ZekunResult result) {
        super(result != null ? result.getMessage() : "");
        this.result = result;
    }

    /**
     * Resource manager exception
     *
     * @param message message
     */
    public ZekunException(String message) {
        super(message);
    }

    /**
     * Resource manager exception
     *
     * @param message message
     * @param cause   cause
     */
    public ZekunException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * ZekunException
     *
     * @param cause Throwable
     */
    public ZekunException(Throwable cause) {
        super(cause);
    }

    /**
     * Result exception
     *
     * @param result result
     * @param resultMessage result message
     */
    public ZekunException(ZekunResult result, String resultMessage) {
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
