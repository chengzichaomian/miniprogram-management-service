/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.exception;

import com.zekun.common.result.ZekunResult;

import java.util.Locale;

/**
 * 功能描述
 *
 * @since 2022-03-11
 */
public class ZekunReturn {
    /**
     * Response *
     *
     * @param res ZekunResult
     */
    public static void response(ZekunResult res) {
        throw new ZekunRuntimeException(res);
    }

    /**
     * Response *
     *
     * @param res ZekunResult
     * @param msg msg
     */
    public static void response(ZekunResult res, String msg) {
        throw new ZekunRuntimeException(res, msg);
    }

    /**
     * Response with params *
     *
     * @param res ZekunResult
     * @param lst lst
     */
    public static void responseWithParams(ZekunResult res, Object... lst) {
        ZekunRuntimeException exp = null;
        try {
            String msg = String.format(Locale.ROOT, res.getMessage(), lst);
            exp = new ZekunRuntimeException(res, msg);
        } catch (Exception ex) {
            exp = new ZekunRuntimeException(res);
        }

        throw exp;
    }
}
